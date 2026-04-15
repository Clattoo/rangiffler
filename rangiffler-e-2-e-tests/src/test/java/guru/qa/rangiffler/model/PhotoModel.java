package guru.qa.rangiffler.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import guru.qa.rangiffler.data.entity.photo.PhotoEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
public class PhotoModel {

    @JsonProperty("id")
    UUID id;
    @JsonProperty("userId")
    UUID userId;
    @JsonProperty("username")
    String username;
    @JsonProperty("country_code")
    String countryCode;
    @JsonProperty("src")
    String src;
    @JsonProperty("description")
    String description;
    @JsonProperty("created_date")
    Date createdDate;

    public static PhotoModel fromEntity(PhotoEntity entity) {
        PhotoModel ph = new PhotoModel();
        ph.setId(entity.getId());
        ph.setUserId(entity.getUserId());
        ph.setUsername(entity.getUsername());
        ph.setCountryCode(entity.getCountryCode());
        ph.setSrc(entity.getSrc());
        ph.setDescription(entity.getDescription());
        ph.setCreatedDate(entity.getCreatedDate());
        return ph;
    }
}
