package guru.qa.rangiffler.service;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.data.TestPhoto;
import guru.qa.rangiffler.data.TestPhotoLike;
import guru.qa.rangiffler.data.TestUser;
import guru.qa.rangiffler.data.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.data.entity.auth.Authority;
import guru.qa.rangiffler.data.entity.auth.AuthorityEntity;
import guru.qa.rangiffler.data.entity.photo.PhotoEntity;
import guru.qa.rangiffler.data.entity.photo.PhotoLikeEntity;
import guru.qa.rangiffler.data.entity.userdata.UserEntity;
import guru.qa.rangiffler.data.repository.AuthUserRepository;
import guru.qa.rangiffler.data.repository.PhotoRepository;
import guru.qa.rangiffler.data.repository.UserdataRepository;
import guru.qa.rangiffler.data.tpl.XaTransactionTemplate;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.utils.ImageUtils;
import io.qameta.allure.Step;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static guru.qa.rangiffler.utils.RandomDataUtils.randomUsername;

public final class UserDbClient implements UserClient {
    private static final String DEFAULT_PASSWORD = "12345";

    private static final Config CFG = Config.getInstance();
    private static final PasswordEncoder pe = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    private final AuthUserRepository authUserRepository = AuthUserRepository.getInstance();
    private final UserdataRepository userdataRepository = UserdataRepository.getInstance();
    private final PhotoRepository photoRepository = PhotoRepository.getInstance();

    private final XaTransactionTemplate xaTransactionTemplate = new XaTransactionTemplate(
            CFG.authJdbcUrl(),
            CFG.userdataJdbcUrl(),
            CFG.photoJdbcUrl()
    );

    @Override
    @Step("Создать пользователя: {username}")
    public UserModel createUser(String username, String password, String firstname, String surname, String countryCode, String avatar) {
        return xaTransactionTemplate.execute(() -> {
                    AuthUserEntity authUser = authUserEntity(username, password);
                    authUserRepository.create(authUser);
                    return UserModel.fromEntity(
                            userdataRepository.create(userEntity(username, firstname, surname, countryCode, avatar)),
                            null
                    );
                }
        );
    }

    @Override
    @Step("Создать партнера для пользователя {targetUser.username}")
    public UserModel createPartner(UserModel targetUser, Partner partner) {
        final String partnerUsername = partner.username().isBlank() ? randomUsername() : partner.username();
        final String partnerPassword = partner.password().isBlank() ? DEFAULT_PASSWORD : partner.password();
        return xaTransactionTemplate.execute(() -> {
            AuthUserEntity authUser = authUserEntity(partnerUsername, partnerPassword);
            authUserRepository.create(authUser);

            UserEntity partnerEntity = userdataRepository.create(
                    userEntity(partnerUsername, partner.firstname(), partner.surname(), partner.countryCode(), partner.avatar())
            );

            UserEntity targetEntity = userdataRepository.findById(targetUser.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Target user not found: " + targetUser.getUsername()
                    ));

            switch (partner.status()) {
                case FRIEND -> userdataRepository.addFriend(targetEntity, partnerEntity);
                case INVITATION_SENT -> userdataRepository.sendInvitation(targetEntity, partnerEntity);
                case INVITATION_RECEIVED -> userdataRepository.sendInvitation(partnerEntity, targetEntity);
                case NOT_FRIEND -> {
                }
            }

            Arrays.stream(partner.photos())
                    .map(photoAnno -> TestPhoto.from(photoAnno, partnerEntity.getId(), partnerEntity.getUsername()))
                    .forEach(this::createPhotoInCurrentTransaction);

            return UserModel.fromEntity(partnerEntity, null);
        });
    }

    @Override
    public TestPhoto createPhoto(TestPhoto photo) {
        return xaTransactionTemplate.execute(() -> createPhotoInCurrentTransaction(photo));
    }

    private TestPhoto createPhotoInCurrentTransaction(TestPhoto photo) {
        PhotoEntity entity = photoEntity(photo);
        photoRepository.create(entity);

        List<TestPhotoLike> createdLikes = photo.likes().stream()
                .map(like -> createPhotoLike(entity.getId(), like))
                .toList();

        return photo.withId(entity.getId()).withLikes(createdLikes);
    }

    private TestPhotoLike createPhotoLike(UUID photoId, TestPhotoLike like) {
        UserEntity liker = userdataRepository.findByUsername(like.username())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Can not create photo like. User not found: " + like.username()
                ));

        PhotoLikeEntity entity = new PhotoLikeEntity();
        entity.setPhotoId(photoId);
        entity.setUserId(liker.getId());
        entity.setUsername(liker.getUsername());
        entity.setCreatedDate(new Date());

        photoRepository.createLike(entity);

        return like.materialize(entity.getId(), photoId, liker.getId());
    }

    @Override
    @Step("Удалить пользователя: {user.username}")
    public void deleteUser(TestUser user) {
        deleteIfExists(user);
    }

    private void deleteIfExists(TestUser user) {
        userdataRepository.findByUsername(user.username()).ifPresent(profile -> {
            userdataRepository.delete(profile);
        });
        authUserRepository.findByUsername(user.username()).ifPresent(authUserRepository::delete);
    }

    private AuthUserEntity authUserEntity(String username, String password) {
        AuthUserEntity authUser = new AuthUserEntity();
        authUser.setUsername(username);
        authUser.setPassword(pe.encode(password));
        authUser.setEnabled(true);
        authUser.setAccountNonExpired(true);
        authUser.setAccountNonLocked(true);
        authUser.setCredentialsNonExpired(true);
        authUser.setAuthorities(
                Arrays.stream(Authority.values()).map(
                        e -> {
                            AuthorityEntity ae = new AuthorityEntity();
                            ae.setUser(authUser);
                            ae.setAuthority(e);
                            return ae;
                        }
                ).toList()
        );
        return authUser;
    }

    private UserEntity userEntity(String username, String firstname, String surname, String countryCode, String avatar) {
        UserEntity ue = new UserEntity();
        ue.setUsername(username);
        ue.setFirstname(firstname == null || firstname.isBlank() ? null : firstname);
        ue.setSurname(surname == null || surname.isBlank() ? null : surname);
        ue.setCountryCode(countryCode == null || countryCode.isBlank() ? "ru" : countryCode);

        if (avatar != null && !avatar.isBlank()) {
            ue.setAvatar(ImageUtils.utf8(ImageUtils.maybeClasspathToDataUrl(avatar)));
        }

        return ue;
    }

    private PhotoEntity photoEntity(TestPhoto photo) {
        PhotoEntity pe = new PhotoEntity();
        pe.setUserId(photo.userId());
        pe.setUsername(photo.username());
        pe.setCountryCode(photo.countryCode() == null || photo.countryCode().isBlank() ? "ru" : photo.countryCode());
        pe.setDescription(photo.description());
        pe.setCreatedDate(new Date());
        pe.setSrc(ImageUtils.maybeClasspathToDataUrl(photo.imageClasspath()));
        return pe;
    }
}
