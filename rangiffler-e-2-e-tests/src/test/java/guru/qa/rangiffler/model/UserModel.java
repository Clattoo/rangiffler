package guru.qa.rangiffler.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.data.entity.userdata.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserModel {
    @JsonProperty("id")
    UUID id;
    @JsonProperty("username")
    String username;
    @JsonProperty("firstname")
    String firstname;
    @JsonProperty("surname")
    String surname;
    @JsonProperty("avatar")
    String avatar;
    @JsonProperty("country_code")
    String countryCode;
    @JsonProperty("friendshipStatus")
    FriendshipStatus friendshipStatus;
    @JsonIgnore
    TestData testData;

    public static UserModel fromEntity(UserEntity entity, FriendshipStatus friendshipStatus) {
        return new UserModel(
                entity.getId(),
                entity.getUsername(),
                entity.getFirstname(),
                entity.getSurname(),
                entity.getAvatar() != null && entity.getAvatar().length > 0 ? new String(entity.getAvatar(), StandardCharsets.UTF_8) : null,
                entity.getCountryCode(),
                friendshipStatus,
                null
        );
    }

    public UserModel addTestData(TestData testData) {
        return new UserModel(
                id,
                username,
                firstname,
                surname,
                avatar,
                countryCode,
                friendshipStatus,
                testData
        );
    }
}
