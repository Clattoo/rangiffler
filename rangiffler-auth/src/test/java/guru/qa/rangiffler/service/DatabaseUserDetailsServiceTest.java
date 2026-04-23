package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.Authority;
import guru.qa.rangiffler.data.AuthorityEntity;
import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.data.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseUserDetailsServiceTest {

    private static final String USERNAME = "testUser";
    private static final String UNKNOWN_USERNAME = "unknown";
    private static final String ENCODED_PASSWORD = "encodedSecret";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DatabaseUserDetailsService databaseUserDetailsService;

    @Test
    @DisplayName("loadUserByUsername: корректно мапит все account flags")
    void loadUserByUsernameShouldMapAllSecurityFlags() {
        UserEntity user = new UserEntity();
        user.setUsername(USERNAME);
        user.setPassword(ENCODED_PASSWORD);
        user.setEnabled(false);
        user.setAccountNonExpired(false);
        user.setAccountNonLocked(false);
        user.setCredentialsNonExpired(false);

        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        UserDetails result = databaseUserDetailsService.loadUserByUsername(USERNAME);

        assertEquals(USERNAME, result.getUsername());
        assertEquals(ENCODED_PASSWORD, result.getPassword());
        assertFalse(result.isEnabled());
        assertFalse(result.isAccountNonExpired());
        assertFalse(result.isAccountNonLocked());
        assertFalse(result.isCredentialsNonExpired());
    }

    @Test
    @DisplayName("loadUserByUsername: корректно мапит несколько authorities")
    void loadUserByUsernameShouldMapAuthorities() {
        UserEntity user = new UserEntity();
        user.setUsername(USERNAME);
        user.setPassword(ENCODED_PASSWORD);
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);

        AuthorityEntity read = new AuthorityEntity();
        read.setAuthority(Authority.read);

        AuthorityEntity write = new AuthorityEntity();
        write.setAuthority(Authority.write);

        user.addAuthorities(read, write);

        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        UserDetails result = databaseUserDetailsService.loadUserByUsername(USERNAME);

        Set<Authority> authorities = result.getAuthorities().stream()
                .map(a -> Authority.valueOf(a.getAuthority()))
                .collect(Collectors.toSet());

        assertEquals(Set.of(Authority.write, Authority.read), authorities);
    }

    @Test
    @DisplayName("loadUserByUsername: корректно работает с пустым списком authorities")
    void loadUserByUsernameShouldHandleEmptyAuthorities() {
        UserEntity user = new UserEntity();
        user.setUsername(USERNAME);
        user.setPassword(ENCODED_PASSWORD);
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);

        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        UserDetails result = databaseUserDetailsService.loadUserByUsername(USERNAME);

        assertNotNull(result);
        assertTrue(result.getAuthorities().isEmpty());
    }

    @Test
    @DisplayName("loadUserByUsername: бросает UsernameNotFoundException с ожидаемым текстом")
    void loadUserByUsernameShouldThrowExpectedException() {
        when(userRepository.findByUsername(UNKNOWN_USERNAME)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> databaseUserDetailsService.loadUserByUsername(UNKNOWN_USERNAME)
        );

        assertEquals("Username: `" + UNKNOWN_USERNAME + "` not found", ex.getMessage());
    }
}