package guru.qa.rangiffler.controller;

public record UserInput(
        String firstname,
        String surname,
        String avatar,
        CountryInput location
) {
}
