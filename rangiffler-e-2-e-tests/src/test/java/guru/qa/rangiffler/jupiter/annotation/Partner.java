package guru.qa.rangiffler.jupiter.annotation;



import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.ANNOTATION_TYPE})
public @interface Partner {

    String username() default "";

    String password() default "";

    String firstname() default "";

    String surname() default "";

    String countryCode() default "ru";

    String avatar() default "";

    Photo[] photos() default {};

    FriendshipStatus status() default FriendshipStatus.FRIEND;
}
