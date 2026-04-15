package guru.qa.rangiffler.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

public class RandomDataUtils {

    private static final Faker faker = new Faker(new Locale("en"));

    public static String randomUsername() {
        return faker.name().username();
    }

    public static String password() {
        return faker.internet().password(3, 12);
    }

    public static String shortPassword() {
        return faker.internet().password(1, 2);
    }

    public static String longPassword() {
        return faker.internet().password(13, 15);
    }

    public static String firstName() {
        return faker.name().firstName();
    }

    public static String surname() {
        return faker.name().lastName();
    }

    public static String description() {
        return  faker.book().title();
    }
}
