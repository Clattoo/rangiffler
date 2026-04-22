package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.FriendshipEntity;
import guru.qa.rangiffler.data.FriendshipId;
import guru.qa.rangiffler.data.FriendshipStatus;
import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.data.repository.FriendshipRepository;
import guru.qa.rangiffler.data.repository.UserRepository;
import guru.qa.rangiffler.grpc.FriendStatus;
import guru.qa.rangiffler.grpc.FriendshipAction;
import guru.qa.rangiffler.model.UserJson;
import jakarta.persistence.EntityNotFoundException;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserdataServiceTest {

    private static final String EXISTING_USERNAME = "existingUser";
    private static final String NEW_USERNAME = "newUser";
    private static final String MISSING_USERNAME = "missingUser";
    private static final String TEST_USERNAME = "testUser";
    private static final String CURRENT_USERNAME = "currentUser";
    private static final String TARGET_USERNAME = "targetUser";

    private static final String DEFAULT_COUNTRY_CODE = "ru";
    private static final String EXISTING_COUNTRY_CODE = "gb";

    private static final String OLD_FIRSTNAME = "Old";
    private static final String OLD_SURNAME = "Name";
    private static final String NEW_SURNAME = "NewSurname";
    private static final String AVATAR = "avatar";

    private static final String USERS_TOPIC = "users";
    private static final int PARTITION = 0;
    private static final long OFFSET = 0L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FriendshipRepository friendshipRepository;

    @InjectMocks
    private UserdataService userdataService;

    @Test
    void createUserShouldReturnExistingUserWhenPresent() {
        UserEntity existingUser = user(UUID.randomUUID(), EXISTING_USERNAME);
        existingUser.setCountryCode(EXISTING_COUNTRY_CODE);

        when(userRepository.findByUsername(EXISTING_USERNAME)).thenReturn(Optional.of(existingUser));

        UserEntity result = userdataService.createUser(EXISTING_USERNAME);

        assertEquals(existingUser, result);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void createUserShouldSaveNewUserWithDefaultCountryWhenAbsent() {
        when(userRepository.findByUsername(NEW_USERNAME)).thenReturn(Optional.empty());
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setId(UUID.randomUUID());
            return entity;
        });

        UserEntity result = userdataService.createUser(NEW_USERNAME);

        assertEquals(NEW_USERNAME, result.getUsername());
        assertEquals(DEFAULT_COUNTRY_CODE, result.getCountryCode());

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        assertEquals(NEW_USERNAME, captor.getValue().getUsername());
        assertEquals(DEFAULT_COUNTRY_CODE, captor.getValue().getCountryCode());
    }

    @Test
    void listenerShouldSkipUserCreationWhenUserAlreadyExists() {
        UserJson payload = new UserJson(EXISTING_USERNAME);
        ConsumerRecord<String, UserJson> record = userRecord(payload);

        when(userRepository.findByUsername(EXISTING_USERNAME)).thenReturn(Optional.of(new UserEntity()));

        userdataService.listener(payload, record);

        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void listenerShouldCreateUserWhenUserDoesNotExist() {
        UserJson payload = new UserJson(NEW_USERNAME);
        ConsumerRecord<String, UserJson> record = userRecord(payload);

        when(userRepository.findByUsername(NEW_USERNAME)).thenReturn(Optional.empty());
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setId(UUID.randomUUID());
            return entity;
        });

        userdataService.listener(payload, record);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        assertEquals(NEW_USERNAME, captor.getValue().getUsername());
        assertEquals(DEFAULT_COUNTRY_CODE, captor.getValue().getCountryCode());
    }

    @Test
    void currentUserShouldThrowWhenUserNotFound() {
        when(userRepository.findByUsername(MISSING_USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userdataService.currentUser(MISSING_USERNAME));
    }

    @Test
    void updateUserShouldConvertBlankFieldsToNull() {
        UserEntity user = user(UUID.randomUUID(), TEST_USERNAME);
        user.setFirstname(OLD_FIRSTNAME);
        user.setSurname(OLD_SURNAME);
        user.setAvatar(AVATAR);
        user.setCountryCode(EXISTING_COUNTRY_CODE);

        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity result = userdataService.updateUser(TEST_USERNAME, "  ", NEW_SURNAME, "", null);

        assertNull(result.getFirstname());
        assertEquals(NEW_SURNAME, result.getSurname());
        assertNull(result.getAvatar());
        assertNull(result.getCountryCode());
    }

    @Test
    void friendshipActionShouldCreatePendingFriendshipOnAdd() {
        UUID currentUserId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        UserEntity currentUser = user(currentUserId, CURRENT_USERNAME);
        UserEntity targetUser = user(targetUserId, TARGET_USERNAME);

        when(userRepository.findByUsername(CURRENT_USERNAME)).thenReturn(Optional.of(currentUser));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(targetUser));
        when(friendshipRepository.findBetween(currentUserId, targetUserId)).thenReturn(List.of());

        UserEntity result = userdataService.friendshipAction(CURRENT_USERNAME, targetUserId, FriendshipAction.ADD);

        assertEquals(targetUser, result);

        ArgumentCaptor<FriendshipEntity> captor = ArgumentCaptor.forClass(FriendshipEntity.class);
        verify(friendshipRepository).save(captor.capture());

        FriendshipEntity friendship = captor.getValue();
        assertEquals(new FriendshipId(currentUserId, targetUserId), friendship.getId());
        assertEquals(FriendshipStatus.PENDING, friendship.getStatus());
    }

    @Test
    void friendshipActionShouldDeleteAllRelationsOnDelete() {
        UUID currentUserId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        UserEntity currentUser = user(currentUserId, CURRENT_USERNAME);
        UserEntity targetUser = user(targetUserId, TARGET_USERNAME);

        FriendshipEntity relation = new FriendshipEntity();
        relation.setId(new FriendshipId(currentUserId, targetUserId));
        relation.setStatus(FriendshipStatus.FRIEND);

        when(userRepository.findByUsername(CURRENT_USERNAME)).thenReturn(Optional.of(currentUser));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(targetUser));
        when(friendshipRepository.findBetween(currentUserId, targetUserId)).thenReturn(List.of(relation));

        UserEntity result = userdataService.friendshipAction(CURRENT_USERNAME, targetUserId, FriendshipAction.DELETE);

        assertEquals(targetUser, result);
        verify(friendshipRepository).deleteAll(List.of(relation));
    }

    @Test
    void friendStatusShouldReturnInvitationReceivedForIncomingPendingRelation() {
        UUID currentUserId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        FriendshipEntity relation = new FriendshipEntity();
        relation.setId(new FriendshipId(targetUserId, currentUserId));
        relation.setStatus(FriendshipStatus.PENDING);

        when(friendshipRepository.findBetween(currentUserId, targetUserId)).thenReturn(List.of(relation));

        FriendStatus result = userdataService.friendStatus(currentUserId, targetUserId);

        assertEquals(FriendStatus.INVITATION_RECEIVED, result);
    }

    private UserEntity user(UUID id, String username) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private ConsumerRecord<String, UserJson> userRecord(UserJson payload) {
        return new ConsumerRecord<>(USERS_TOPIC, PARTITION, OFFSET, null, payload);
    }
}