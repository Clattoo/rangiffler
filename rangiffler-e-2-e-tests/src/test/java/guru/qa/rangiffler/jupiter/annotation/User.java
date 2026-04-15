package guru.qa.rangiffler.jupiter.annotation;


import guru.qa.rangiffler.jupiter.extension.UserExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(UserExtension.class)
public @interface User {

    String username() default "";

    String password() default "";

    String firstname() default "Test Name";

    String surname() default "Test Surname";

    String countryCode() default "ru";

    String avatar() default "img/avatar_example.png";

    Photo[] photos() default {};

    Partner[] partners() default {};

    int incomeInvitations() default 0;

    int outcomeInvitations() default 0;

    int friends() default 0;


}
