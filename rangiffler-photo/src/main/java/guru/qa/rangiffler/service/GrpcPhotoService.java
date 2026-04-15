package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.repository.PhotoRepository;
import guru.qa.rangiffler.grpc.*;
import guru.qa.rangiffler.model.PhotoLikeModel;
import guru.qa.rangiffler.model.PhotoModel;
import guru.qa.rangiffler.util.ByteAsString;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@GrpcService
public class GrpcPhotoService extends RangifflerPhotoServiceGrpc.RangifflerPhotoServiceImplBase {

    private final PhotoService photoService;

    public GrpcPhotoService(PhotoService photoService) {
        this.photoService = photoService;
    }

    @Override
    @Transactional(readOnly = true)
    public void getFeedPhotos(FeedRequest request, StreamObserver<PhotosPage> responseObserver) {
        List<String> usernames = usernamesForFeed(request);
        Pageable pageable = pageRequest(request);

        if (usernames.isEmpty()) {
            responseObserver.onNext(PhotosPage.newBuilder().setHasNext(false).build());
            responseObserver.onCompleted();
            return;
        }

        Slice<PhotoRepository.FeedPhotoView> feed = photoService.feed(usernames, request.getCurrentUsername(), pageable);
        List<Photo> photos = feed.getContent().stream()
                .map(view -> photoService.photo(view.getId(), request.getCurrentUsername()))
                .map(this::photoFromModel)
                .toList();

        responseObserver.onNext(PhotosPage.newBuilder()
                .addAllPhotos(photos)
                .setHasNext(feed.hasNext())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void getFeedStats(FeedRequest request, StreamObserver<StatsResponse> responseObserver) {
        List<String> usernames = usernamesForFeed(request);
        List<PhotoRepository.StatView> stats = usernames.isEmpty() ? List.of() : photoService.stats(usernames);

        responseObserver.onNext(StatsResponse.newBuilder()
                .addAllStats(stats.stream()
                        .map(stat -> Stat.newBuilder()
                                .setCount(Math.toIntExact(stat.getCount()))
                                .setCountryCode(stat.getCountryCode() == null ? "" : stat.getCountryCode())
                                .build())
                        .toList())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    @Transactional
    public void savePhoto(SavePhotoRequest request, StreamObserver<PhotoMutationResponse> responseObserver) {
        try {
            UUID currentUserId = requiredUuid(request.getCurrentUserId(), "current_user_id");
            PhotoModel photo = photoService.savePhoto(
                    request.getCurrentUsername(),
                    currentUserId,
                    request.getId(),
                    request.getSrc(),
                    request.getCountryCode(),
                    request.getDescription()
            );
            responseObserver.onNext(PhotoMutationResponse.newBuilder()
                    .setPhoto(photoFromModel(photo))
                    .setSuccess(true)
                    .build());
            responseObserver.onCompleted();
        } catch (RuntimeException ex) {
            responseObserver.onError(toStatus(ex));
        }
    }

    @Override
    @Transactional
    public void likePhoto(LikePhotoRequest request, StreamObserver<PhotoMutationResponse> responseObserver) {
        try {
            UUID photoId = requiredUuid(request.getPhotoId(), "photo_id");
            UUID currentUserId = requiredUuid(request.getCurrentUserId(), "current_user_id");
            PhotoModel photo = photoService.likePhoto(photoId, currentUserId, request.getCurrentUsername());
            responseObserver.onNext(PhotoMutationResponse.newBuilder()
                    .setPhoto(photoFromModel(photo))
                    .setSuccess(true)
                    .build());
            responseObserver.onCompleted();
        } catch (RuntimeException ex) {
            responseObserver.onError(toStatus(ex));
        }
    }

    @Override
    @Transactional
    public void deletePhoto(DeletePhotoRequest request, StreamObserver<PhotoMutationResponse> responseObserver) {
        try {
            UUID photoId = requiredUuid(request.getPhotoId(), "photo_id");
            photoService.deletePhoto(photoId, request.getCurrentUsername());
            responseObserver.onNext(PhotoMutationResponse.newBuilder()
                    .setSuccess(true)
                    .build());
            responseObserver.onCompleted();
        } catch (RuntimeException ex) {
            responseObserver.onError(toStatus(ex));
        }
    }

    private Pageable pageRequest(FeedRequest request) {
        int page = request.hasPage() ? request.getPage().getPage() : 0;
        int size = request.hasPage() ? request.getPage().getSize() : 10;
        return PageRequest.of(Math.max(page, 0), Math.max(size, 1));
    }

    private List<String> usernamesForFeed(FeedRequest request) {
        LinkedHashSet<String> usernames = new LinkedHashSet<>();
        if (request.getCurrentUsername() != null && !request.getCurrentUsername().isBlank()) {
            usernames.add(request.getCurrentUsername());
        }
        if (request.getWithFriends()) {
            request.getFriendIdsList().stream()
                    .filter(value -> value != null && !value.isBlank())
                    .forEach(usernames::add);
        }
        return new ArrayList<>(usernames);
    }

    private Photo photoFromModel(PhotoModel model) {
        return Photo.newBuilder()
                .setId(model.id().toString())
                .setSrc(new ByteAsString(model.src()).string())
                .setCountryCode(model.countryCode() == null ? "" : model.countryCode())
                .setDescription(model.description() == null ? "" : model.description())
                .setCreationDate(toIso(model.createdDate()))
                .setLikes(likesFromModel(model.likes()))
                .setIsOwner(model.isOwner())
                .setOwnerUsername(model.username() == null ? "" : model.username())
                .build();
    }

    private Likes likesFromModel(List<PhotoLikeModel> likes) {
        return Likes.newBuilder()
                .setTotal(likes.size())
                .addAllLikes(likes.stream().map(this::likeFromModel).toList())
                .build();
    }

    private Like likeFromModel(PhotoLikeModel like) {
        return Like.newBuilder()
                .setUser(like.userId() == null ? "" : like.userId().toString())
                .setUsername(like.username() == null ? "" : like.username())
                .setCreationDate(toIso(like.createdDate()))
                .build();
    }

    private String toIso(Instant instant) {
        return instant == null ? "" : instant.toString();
    }

    private UUID requiredUuid(String value, String field) {
        if (value == null || value.isBlank()) {
            throw Status.INVALID_ARGUMENT.withDescription(field + " is required").asRuntimeException();
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw Status.INVALID_ARGUMENT.withDescription(field + " must be a valid UUID").asRuntimeException();
        }
    }

    private RuntimeException toStatus(RuntimeException ex) {
        if (ex instanceof io.grpc.StatusRuntimeException statusRuntimeException) {
            return statusRuntimeException;
        }
        return Status.INTERNAL.withDescription(ex.getMessage()).withCause(ex).asRuntimeException();
    }
}
