package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.Authority;
import guru.qa.rangiffler.data.AuthorityEntity;
import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.data.repository.UserRepository;
import guru.qa.rangiffler.model.UserJson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String USERNAME = "testUser";
    private static final String PASSWORD = "secret";
    private static final String ENCODED_PASSWORD = "encodedSecret";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private KafkaTemplate kafkaTemplate;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<UserEntity> userCaptor;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
    }

    @Test
    @DisplayName("registerUser: сохраняет пользователя с нужными флагами и authority")
    void registerUserShouldSaveUserWithExpectedFlagsAndAuthorities() {
        UserEntity savedUser = new UserEntity();
        savedUser.setUsername(USERNAME);

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        String result = userService.registerUser(USERNAME, PASSWORD);

        assertEquals(USERNAME, result);

        verify(userRepository).save(userCaptor.capture());
        UserEntity captured = userCaptor.getValue();

        assertEquals(USERNAME, captured.getUsername());
        assertEquals(ENCODED_PASSWORD, captured.getPassword());
        assertTrue(captured.getEnabled());
        assertTrue(captured.getAccountNonExpired());
        assertTrue(captured.getAccountNonLocked());
        assertTrue(captured.getCredentialsNonExpired());

        assertEquals(2, captured.getAuthorities().size());

        List<Authority> authorities = captured.getAuthorities().stream()
                .map(a -> ((AuthorityEntity) a).getAuthority())
                .toList();

        assertTrue(authorities.contains(Authority.read));
        assertTrue(authorities.contains(Authority.write));

        verify(kafkaTemplate).send(eq("users"), eq(new UserJson(USERNAME)));
    }

    @Test
    @DisplayName("registerUser: проставляет обратную ссылку user в каждой authority")
    void registerUserShouldLinkAuthoritiesToSavedUser() {
        UserEntity savedUser = new UserEntity();
        savedUser.setUsername(USERNAME);

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        userService.registerUser(USERNAME, PASSWORD);

        verify(userRepository).save(userCaptor.capture());
        UserEntity captured = userCaptor.getValue();

        assertEquals(2, captured.getAuthorities().size());

        captured.getAuthorities().forEach(authority ->
                assertSame(captured, ((AuthorityEntity) authority).getUser())
        );
    }

    @Test
    @DisplayName("registerUser: использует encoded password, а не raw password")
    void registerUserShouldUseEncodedPassword() {
        UserEntity savedUser = new UserEntity();
        savedUser.setUsername(USERNAME);

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        userService.registerUser(USERNAME, PASSWORD);

        verify(passwordEncoder).encode(PASSWORD);
        verify(userRepository).save(userCaptor.capture());

        UserEntity captured = userCaptor.getValue();
        assertNotEquals(PASSWORD, captured.getPassword());
        assertEquals(ENCODED_PASSWORD, captured.getPassword());
    }

    @Test
    @DisplayName("registerUser: не отправляет Kafka-сообщение, если save завершился ошибкой")
    void registerUserShouldNotSendKafkaWhenSaveFails() {
        when(userRepository.save(any(UserEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate username"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> userService.registerUser(USERNAME, PASSWORD)
        );

        verify(kafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    @DisplayName("registerUser: пробрасывает исключение, если Kafka send завершился ошибкой")
    void registerUserShouldPropagateKafkaException() {
        UserEntity savedUser = new UserEntity();
        savedUser.setUsername(USERNAME);

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);
        when(kafkaTemplate.send(eq("users"), eq(new UserJson(USERNAME))))
                .thenThrow(new RuntimeException("kafka unavailable"));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.registerUser(USERNAME, PASSWORD)
        );

        assertEquals("kafka unavailable", ex.getMessage());
        verify(userRepository).save(any(UserEntity.class));
        verify(kafkaTemplate).send(eq("users"), eq(new UserJson(USERNAME)));
    }

    @Test
    @DisplayName("registerUser: возвращает username из сохраненной сущности")
    void registerUserShouldReturnSavedUsername() {
        UserEntity savedUser = new UserEntity();
        savedUser.setUsername("savedUsername");

        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        String result = userService.registerUser(USERNAME, PASSWORD);

        assertEquals("savedUsername", result);
    }
}