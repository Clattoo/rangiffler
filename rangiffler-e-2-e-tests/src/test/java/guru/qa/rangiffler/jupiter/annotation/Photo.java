package guru.qa.rangiffler.jupiter.annotation;

import guru.qa.rangiffler.data.Country;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;

@Retention(RetentionPolicy.RUNTIME)
@Target(ANNOTATION_TYPE)
public @interface Photo {

    Country country() default Country.RUSSIA;

    String imageClasspath() default "img/stock_1.jpg";

    String description() default "Test Card";

    PhotoLike[] likes() default {};
}

