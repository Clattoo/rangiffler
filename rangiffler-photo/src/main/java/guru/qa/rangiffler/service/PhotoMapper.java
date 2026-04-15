package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.LikeEntity;
import guru.qa.rangiffler.data.PhotoEntity;
import guru.qa.rangiffler.model.PhotoLikeModel;
import guru.qa.rangiffler.model.PhotoModel;

import java.util.List;

public class PhotoMapper {

    public PhotoModel toModel(PhotoEntity entity, String currentUsername) {
        List<PhotoLikeModel> likes = entity.getLikes()
                .stream()
                .map(this::toLikeModel)
                .toList();

        return new PhotoModel(
                entity.getId(),
                entity.getUserId(),
                entity.getUsername(),
                entity.getCountryCode(),
                entity.getSrc(),
                entity.getDescription(),
                entity.getCreatedDate(),
                entity.getUsername().equals(currentUsername),
                likes
        );
    }

    public PhotoLikeModel toLikeModel(LikeEntity entity) {
        return new PhotoLikeModel(
                entity.getUserId(),
                entity.getUsername(),
                entity.getCreatedDate()
        );
    }
}
