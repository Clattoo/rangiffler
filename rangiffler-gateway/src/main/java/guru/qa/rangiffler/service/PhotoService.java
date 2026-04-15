package guru.qa.rangiffler.service;

import guru.qa.rangiffler.controller.*;
import guru.qa.rangiffler.grpc.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class PhotoService {

    @GrpcClient("photoClient")
    private RangifflerPhotoServiceGrpc.RangifflerPhotoServiceBlockingStub photoStub;

    private final CountryService countryService;
    private final UserService userService;

    public PhotoService(CountryService countryService, UserService userService) {
        this.countryService = countryService;
        this.userService = userService;
    }

    public Slice<PhotoGql> feedPhotos(String currentUsername, boolean withFriends, int page, int size) {
        PhotosPage response = photoStub.getFeedPhotos(feedRequest(currentUsername, withFriends, page, size, null));
        List<PhotoGql> photos = response.getPhotosList().stream()
                .map(this::fromGrpc)
                .toList();
        return new SliceImpl<>(photos, org.springframework.data.domain.PageRequest.of(page, size), response.getHasNext());
    }

    public List<StatGql> feedStats(String currentUsername, boolean withFriends) {
        StatsResponse response = photoStub.getFeedStats(feedRequest(currentUsername, withFriends, 0, 1, null));
        return response.getStatsList().stream()
                .map(this::fromGrpc)
                .toList();
    }

    public PhotoGql upsert(String currentUsername, PhotoInput input) {
        SavePhotoRequest request = SavePhotoRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setCurrentUserId(currentUserId(currentUsername))
                .setId(input.id() == null ? "" : input.id().toString())
                .setSrc(emptyToBlank(input.src()))
                .setCountryCode(input.country() == null ? "" : emptyToBlank(input.country().code()))
                .setDescription(input.description() == null ? "" : input.description())
                .build();
        PhotoMutationResponse response = photoStub.savePhoto(request);
        return fromGrpc(response.getPhoto());
    }

    public PhotoGql like(String currentUsername, UUID photoId) {
        LikePhotoRequest request = LikePhotoRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setCurrentUserId(currentUserId(currentUsername))
                .setPhotoId(photoId.toString())
                .build();
        PhotoMutationResponse response = photoStub.likePhoto(request);
        return fromGrpc(response.getPhoto());
    }

    public boolean delete(String currentUsername, UUID photoId) {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setCurrentUserId(currentUserId(currentUsername))
                .setPhotoId(photoId.toString())
                .build();
        return photoStub.deletePhoto(request).getSuccess();
    }

    private FeedRequest feedRequest(String currentUsername,
                                    boolean withFriends,
                                    int page,
                                    int size,
                                    String searchQuery) {
        FeedRequest.Builder builder = FeedRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setWithFriends(withFriends)
                .setPage(PhotoPageRequest.newBuilder()
                        .setPage(page)
                        .setSize(size)
                        .setSearchQuery(searchQuery == null ? "" : searchQuery)
                        .build());

        if (withFriends) {
            userService.friendUsernames(currentUsername).forEach(builder::addFriendIds);
        }
        return builder.build();
    }

    private PhotoGql fromGrpc(Photo photo) {
        CountryGql country = photo.getCountryCode() == null || photo.getCountryCode().isBlank()
                ? null
                : countryService.countryByCode(photo.getCountryCode());

        List<LikeGql> likes = photo.getLikes().getLikesList().stream()
                .map(like -> new LikeGql(
                        like.getUser() == null || like.getUser().isBlank() ? null : UUID.fromString(like.getUser()),
                        blankToNull(like.getUsername()),
                        DateMapper.fromIso(like.getCreationDate())
                ))
                .toList();

        Date creationDate = DateMapper.fromIso(photo.getCreationDate());
        return new PhotoGql(
                UUID.fromString(photo.getId()),
                photo.getSrc(),
                country,
                photo.getDescription() == null ? "" : photo.getDescription(),
                creationDate,
                new LikesGql(photo.getLikes().getTotal(), likes),
                photo.getIsOwner()
        );
    }

    private StatGql fromGrpc(Stat stat) {
        return new StatGql(
                stat.getCount(),
                countryService.countryByCode(stat.getCountryCode())
        );
    }

    private String currentUserId(String currentUsername) {
        return userService.currentUser(currentUsername).id().toString();
    }

    private String emptyToBlank(String value) {
        return value == null ? "" : value;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
