package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.grpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@GrpcService
public class GrpcUserdataService extends RangifflerUserdataServiceGrpc.RangifflerUserdataServiceImplBase {

    private final UserdataService userdataService;

    @Autowired
    public GrpcUserdataService(UserdataService userdataService) {
        this.userdataService = userdataService;
    }

    @Override
    @Transactional
    public void createUser(CreateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        UserEntity user = userdataService.createUser(request.getUsername());
        responseObserver.onNext(UserResponse.newBuilder()
                .setUser(toGrpcUser(user, user.getId()))
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void getCurrentUser(GetCurrentUserRequest request, StreamObserver<UserResponse> responseObserver) {
        UserEntity user = userdataService.currentUser(request.getCurrentUsername());
        responseObserver.onNext(UserResponse.newBuilder()
                .setUser(toGrpcUser(user, user.getId()))
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void searchUsers(SearchUsersRequest request, StreamObserver<UsersPage> responseObserver) {
        Slice<UserEntity> page = userdataService.searchUsers(
                request.getCurrentUsername(),
                PageRequest.of(request.getPage().getPage(), request.getPage().getSize()),
                request.getPage().getSearchQuery()
        );
        UUID currentUserId = userdataService.currentUser(request.getCurrentUsername()).getId();

        responseObserver.onNext(UsersPage.newBuilder()
                .addAllUsers(page.getContent().stream()
                        .map(user -> toGrpcUser(user, currentUserId))
                        .toList())
                .setHasNext(page.hasNext())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void getUserConnections(UserConnectionsRequest request, StreamObserver<UsersPage> responseObserver) {
        Slice<UserEntity> page = userdataService.userConnections(
                request.getCurrentUsername(),
                request.getType(),
                PageRequest.of(request.getPage().getPage(), request.getPage().getSize()),
                request.getPage().getSearchQuery()
        );
        UUID currentUserId = userdataService.currentUser(request.getCurrentUsername()).getId();

        responseObserver.onNext(UsersPage.newBuilder()
                .addAllUsers(page.getContent().stream()
                        .map(user -> toGrpcUser(user, currentUserId))
                        .toList())
                .setHasNext(page.hasNext())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional
    public void updateUser(UpdateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        UserEntity user = userdataService.updateUser(
                request.getCurrentUsername(),
                request.getFirstname(),
                request.getSurname(),
                request.getAvatar(),
                request.getCountryCode()
        );
        responseObserver.onNext(UserResponse.newBuilder()
                .setUser(toGrpcUser(user, user.getId()))
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional
    public void friendshipAction(FriendshipActionRequest request, StreamObserver<UserResponse> responseObserver) {
        UserEntity user = userdataService.friendshipAction(
                request.getCurrentUsername(),
                UUID.fromString(request.getUserId()),
                request.getAction()
        );
        UUID currentUserId = userdataService.currentUser(request.getCurrentUsername()).getId();
        responseObserver.onNext(UserResponse.newBuilder()
                .setUser(toGrpcUser(user, currentUserId))
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void getFriendIds(FriendIdsRequest request, StreamObserver<FriendIdsResponse> responseObserver) {
        List<String> ids = userdataService.friendIds(request.getCurrentUsername()).stream()
                .map(UUID::toString)
                .toList();
        responseObserver.onNext(FriendIdsResponse.newBuilder()
                .addAllIds(ids)
                .build());
        responseObserver.onCompleted();
    }

    private guru.qa.rangiffler.grpc.User toGrpcUser(UserEntity user, UUID currentUserId) {
        return guru.qa.rangiffler.grpc.User.newBuilder()
                .setId(user.getId().toString())
                .setUsername(user.getUsername())
                .setFirstname(user.getFirstname() == null ? "" : user.getFirstname())
                .setSurname(user.getSurname() == null ? "" : user.getSurname())
                .setAvatar(user.getAvatar() == null ? "" : user.getAvatar())
                .setCountryCode(user.getCountryCode() == null ? "" : user.getCountryCode())
                .setFriendStatus(currentUserId.equals(user.getId())
                        ? guru.qa.rangiffler.grpc.FriendStatus.NOT_FRIEND
                        : userdataService.friendStatus(currentUserId, user.getId()))
                .build();
    }
}