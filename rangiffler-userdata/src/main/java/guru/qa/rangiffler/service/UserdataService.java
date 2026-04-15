package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.FriendshipEntity;
import guru.qa.rangiffler.data.FriendshipId;
import guru.qa.rangiffler.data.FriendshipStatus;
import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.data.repository.FriendshipRepository;
import guru.qa.rangiffler.data.repository.UserRepository;
import guru.qa.rangiffler.grpc.ConnectionType;
import guru.qa.rangiffler.grpc.FriendStatus;
import guru.qa.rangiffler.grpc.FriendshipAction;
import guru.qa.rangiffler.model.UserJson;
import jakarta.persistence.EntityNotFoundException;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class UserdataService {

    private static final Logger log = LoggerFactory.getLogger(UserdataService.class);
    private static final String DEFAULT_COUNTRY_CODE = "ru";

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    @Autowired
    public UserdataService(UserRepository userRepository,
                           FriendshipRepository friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @Transactional
    public UserEntity createUser(String username) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    UserEntity user = new UserEntity();
                    user.setUsername(username);
                    user.setCountryCode(DEFAULT_COUNTRY_CODE);
                    return userRepository.save(user);
                });
    }

    @Transactional
    @KafkaListener(topics = "users", groupId = "userdata")
    public void listener(@Payload UserJson user, ConsumerRecord<String, UserJson> consumerRecord) {
        userRepository.findByUsername(user.username())
                .ifPresentOrElse(
                        existingUser -> log.info(
                                "### User already exists in DB, kafka event will be skipped: {}",
                                consumerRecord
                        ),
                        () -> {
                            log.info("### Kafka consumer record: {}", consumerRecord);

                            UserEntity createdUser = createUser(user.username());

                            log.info(
                                    "### User '{}' successfully saved to database with id: {}",
                                    user.username(),
                                    createdUser.getId()
                            );
                        }
                );
    }

    @Transactional(readOnly = true)
    public UserEntity currentUser(String currentUsername) {
        return userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found by username: " + currentUsername));
    }

    @Transactional(readOnly = true)
    public Slice<UserEntity> searchUsers(String currentUsername, Pageable pageable, String searchQuery) {
        UserEntity currentUser = currentUser(currentUsername);
        Set<UUID> excludedIds = new LinkedHashSet<>();
        excludedIds.add(currentUser.getId());
        excludedIds.addAll(friendshipRepository.findAddresseeIdsByRequesterAndStatus(currentUser.getId(), FriendshipStatus.PENDING));
        return userRepository.searchVisibleUsers(currentUsername, normalizedSearch(searchQuery), excludedIds, pageable);
    }

    @Transactional(readOnly = true)
    public Slice<UserEntity> userConnections(String currentUsername, ConnectionType type, Pageable pageable, String searchQuery) {
        UserEntity currentUser = currentUser(currentUsername);
        List<UUID> targetIds = switch (type) {
            case FRIENDS -> friendIds(currentUser.getId());
            case INCOME -> friendshipRepository.findRequesterIdsByAddresseeAndStatus(currentUser.getId(), FriendshipStatus.PENDING);
            case OUTCOME -> friendshipRepository.findAddresseeIdsByRequesterAndStatus(currentUser.getId(), FriendshipStatus.PENDING);
            case UNRECOGNIZED -> List.of();
        };

        if (targetIds.isEmpty()) {
            return new org.springframework.data.domain.SliceImpl<>(List.of(), pageable, false);
        }
        return userRepository.findAllByIds(targetIds, normalizedSearch(searchQuery), pageable);
    }

    @Transactional
    public UserEntity updateUser(String currentUsername, String firstname, String surname, String avatar, String countryCode) {
        UserEntity user = currentUser(currentUsername);
        user.setFirstname(blankToNull(firstname));
        user.setSurname(blankToNull(surname));
        user.setAvatar(blankToNull(avatar));
        user.setCountryCode(blankToNull(countryCode));
        return userRepository.save(user);
    }

    @Transactional
    public UserEntity friendshipAction(String currentUsername, UUID targetUserId, FriendshipAction action) {
        UserEntity currentUser = currentUser(currentUsername);
        UserEntity targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("Target user not found by id: " + targetUserId));

        if (currentUser.getId().equals(targetUser.getId())) {
            throw new IllegalArgumentException("Friendship action for the same user is not allowed");
        }

        switch (action) {
            case ADD -> addFriend(currentUser.getId(), targetUser.getId());
            case ACCEPT -> acceptInvitation(currentUser.getId(), targetUser.getId());
            case REJECT -> rejectInvitation(currentUser.getId(), targetUser.getId());
            case DELETE -> deleteFriendship(currentUser.getId(), targetUser.getId());
            case UNRECOGNIZED -> throw new IllegalArgumentException("Unsupported friendship action");
        }

        return targetUser;
    }

    @Transactional(readOnly = true)
    public List<UUID> friendIds(String currentUsername) {
        return friendIds(currentUser(currentUsername).getId());
    }

    @Transactional(readOnly = true)
    public FriendStatus friendStatus(UUID currentUserId, UUID targetUserId) {
        List<FriendshipEntity> relations = friendshipRepository.findBetween(currentUserId, targetUserId);
        for (FriendshipEntity relation : relations) {
            if (relation.getStatus() == FriendshipStatus.FRIEND) {
                return FriendStatus.FRIEND;
            }
        }
        for (FriendshipEntity relation : relations) {
            if (relation.getStatus() == FriendshipStatus.PENDING) {
                return relation.getId().getRequesterId().equals(currentUserId)
                        ? FriendStatus.INVITATION_SENT
                        : FriendStatus.INVITATION_RECEIVED;
            }
        }
        return FriendStatus.NOT_FRIEND;
    }

    private void addFriend(UUID currentUserId, UUID targetUserId) {
        List<FriendshipEntity> relations = friendshipRepository.findBetween(currentUserId, targetUserId);
        if (!relations.isEmpty()) {
            throw new IllegalStateException("Friendship relation already exists between users");
        }

        FriendshipEntity entity = new FriendshipEntity();
        entity.setId(new FriendshipId(currentUserId, targetUserId));
        entity.setStatus(FriendshipStatus.PENDING);
        entity.setCreatedDate(Instant.now());
        friendshipRepository.save(entity);
    }

    private void acceptInvitation(UUID currentUserId, UUID targetUserId) {
        FriendshipEntity invitation = friendshipRepository.findByIdRequesterIdAndIdAddresseeId(targetUserId, currentUserId)
                .orElseThrow(() -> new IllegalStateException("Incoming invitation not found"));
        invitation.setStatus(FriendshipStatus.FRIEND);
        friendshipRepository.save(invitation);
    }

    private void rejectInvitation(UUID currentUserId, UUID targetUserId) {
        FriendshipEntity invitation = friendshipRepository.findByIdRequesterIdAndIdAddresseeId(targetUserId, currentUserId)
                .orElseThrow(() -> new IllegalStateException("Incoming invitation not found"));
        friendshipRepository.delete(invitation);
    }

    private void deleteFriendship(UUID currentUserId, UUID targetUserId) {
        List<FriendshipEntity> relations = friendshipRepository.findBetween(currentUserId, targetUserId);
        if (relations.isEmpty()) {
            throw new IllegalStateException("Friendship relation not found");
        }
        friendshipRepository.deleteAll(relations);
    }

    private List<UUID> friendIds(UUID currentUserId) {
        Set<UUID> ids = new LinkedHashSet<>();
        ids.addAll(friendshipRepository.findAddresseeIdsByRequesterAndStatus(currentUserId, FriendshipStatus.FRIEND));
        ids.addAll(friendshipRepository.findRequesterIdsByAddresseeAndStatus(currentUserId, FriendshipStatus.FRIEND));
        return new ArrayList<>(ids);
    }

    private String normalizedSearch(String searchQuery) {
        return searchQuery == null ? "" : searchQuery.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}