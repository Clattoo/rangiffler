package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.Authority;
import guru.qa.rangiffler.data.AuthorityEntity;
import guru.qa.rangiffler.data.UserEntity;
import guru.qa.rangiffler.data.repository.UserRepository;
import guru.qa.rangiffler.grpc.CreateUserRequest;
import guru.qa.rangiffler.grpc.RangifflerUserdataServiceGrpc;
import jakarta.annotation.Nonnull;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @GrpcClient("userdataClient")
  private RangifflerUserdataServiceGrpc.RangifflerUserdataServiceBlockingStub userdataStub;

  @Autowired
  public UserService(UserRepository userRepository,
                     PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public @Nonnull String registerUser(@Nonnull String username, @Nonnull String password) {
    UserEntity userEntity = new UserEntity();
    userEntity.setEnabled(true);
    userEntity.setAccountNonExpired(true);
    userEntity.setCredentialsNonExpired(true);
    userEntity.setAccountNonLocked(true);
    userEntity.setUsername(username);
    userEntity.setPassword(passwordEncoder.encode(password));

    AuthorityEntity readAuthorityEntity = new AuthorityEntity();
    readAuthorityEntity.setAuthority(Authority.read);
    AuthorityEntity writeAuthorityEntity = new AuthorityEntity();
    writeAuthorityEntity.setAuthority(Authority.write);

    userEntity.addAuthorities(readAuthorityEntity, writeAuthorityEntity);

    String registeredUsername = userRepository.save(userEntity).getUsername();

    userdataStub.createUser(CreateUserRequest.newBuilder()
            .setUsername(registeredUsername)
            .build());

    return registeredUsername;
  }
}