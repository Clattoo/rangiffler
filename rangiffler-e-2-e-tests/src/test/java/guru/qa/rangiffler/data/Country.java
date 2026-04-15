package guru.qa.rangiffler.data;

public enum Country {
    RUSSIA("ru"),
    INDIA("in"),
    CANADA("ca"),
    AUSTRALIA("au"),
    NETHERLANDS("nl"),
    CZECH_REPUBLIC("cz"),
    FRANCE("fr"),
    GERMANY("de");

    private final String code;

    Country(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
