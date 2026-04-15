package guru.qa.rangiffler.model;

import guru.qa.rangiffler.data.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.data.entity.auth.Authority;
import guru.qa.rangiffler.data.entity.auth.AuthorityEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AuthorityModel {

    private UUID id;
    private AuthUserEntity userId;
    private Authority authority;

    public static AuthorityModel fromEntity(AuthorityEntity entity) {
        AuthorityModel au = new AuthorityModel();
        au.setId(entity.getId());
        au.setUserId(entity.getUser());
        au.setAuthority(entity.getAuthority());
        return au;
    }
}
