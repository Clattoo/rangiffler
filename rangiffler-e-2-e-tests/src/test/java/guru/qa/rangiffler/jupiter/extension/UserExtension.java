package guru.qa.rangiffler.jupiter.extension;

import guru.qa.rangiffler.data.TestPhoto;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.model.TestData;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.service.UserClient;
import guru.qa.rangiffler.service.UserDbClient;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static guru.qa.rangiffler.jupiter.extension.TestMethodContextExtension.context;
import static guru.qa.rangiffler.utils.RandomDataUtils.randomUsername;

public class UserExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UserExtension.class);
    public static final String DEFAULT_PASSWORD = "12345";

    private final UserClient userClient = new UserDbClient();

    @Override
    public void beforeEach(ExtensionContext context) {
        AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), User.class)
                .ifPresent(userAnno -> {
                    final String username = "".equals(userAnno.username()) ? randomUsername() : userAnno.username();
                    final String password = "".equals(userAnno.password()) ? DEFAULT_PASSWORD : userAnno.password();
                    final UserModel user = userClient.createUser(username, password, userAnno.firstname(), userAnno.surname(), userAnno.countryCode(), userAnno.avatar());
                    final List<UserModel> friends = new ArrayList<>();
                    final List<UserModel> incomeInvitations = new ArrayList<>();
                    final List<UserModel> outcomeInvitations = new ArrayList<>();


                    Arrays.stream(userAnno.partners()).forEach(partnerAnno -> {
                        UserModel createdPartner = userClient.createPartner(user, partnerAnno);
                        switch (partnerAnno.status()) {
                            case FRIEND -> friends.add(createdPartner);
                            case INVITATION_RECEIVED -> incomeInvitations.add(createdPartner);
                            case INVITATION_SENT -> outcomeInvitations.add(createdPartner);
                            case NOT_FRIEND -> {
                            }
                        }
                    });

                    final List<TestPhoto> photos = Arrays.stream(userAnno.photos()).map(photoAnno -> userClient.createPhoto(TestPhoto.from(photoAnno, user.getId(), user.getUsername()))).toList();
                    final TestData testData = new TestData(DEFAULT_PASSWORD, incomeInvitations, outcomeInvitations, friends, photos);
                    setUser(user.addTestData(testData));
                });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws
            ParameterResolutionException {
        return parameterContext.getParameter().getType().isAssignableFrom(UserModel.class);
    }

    @Override
    public UserModel resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws
            ParameterResolutionException {
        return createdUser().orElseThrow();
    }

    public static void setUser(UserModel testUser) {
        ExtensionContext extensionContext = context();
        extensionContext.getStore(NAMESPACE).put(extensionContext.getUniqueId(), testUser);
    }

    public static Optional<UserModel> createdUser() {
        final ExtensionContext methodContext = context();
        return Optional.ofNullable(methodContext.getStore(NAMESPACE)
                .get(methodContext.getUniqueId(), UserModel.class));
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {

    }
}
