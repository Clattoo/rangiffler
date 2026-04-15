package guru.qa.rangiffler.util;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.nio.charset.StandardCharsets;

@ParametersAreNonnullByDefault
public record ByteAsString(byte[] content) {

    public @Nonnull String string() {
        return content == null ? "" : new String(content, StandardCharsets.UTF_8);
    }
}
