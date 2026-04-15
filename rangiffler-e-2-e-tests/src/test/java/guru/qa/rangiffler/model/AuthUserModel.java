package guru.qa.rangiffler.model;

import guru.qa.rangiffler.data.entity.auth.AuthUserEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AuthUserModel {

    private UUID id;
    private String username;
    private String password;
    private boolean enabled;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;

    public static AuthUserModel fromEntity(AuthUserEntity entity) {
        AuthUserModel au = new AuthUserModel();
        au.setId(entity.getId());
        au.setUsername(entity.getUsername());
        au.setPassword(entity.getPassword());
        au.setEnabled(entity.getEnabled());
        au.setAccountNonExpired(entity.getAccountNonExpired());
        au.setAccountNonLocked(entity.getAccountNonLocked());
        au.setCredentialsNonExpired(entity.getCredentialsNonExpired());
        return au;
    }
}
