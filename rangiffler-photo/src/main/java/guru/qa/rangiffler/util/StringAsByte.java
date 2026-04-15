package guru.qa.rangiffler.util;

import javax.annotation.ParametersAreNonnullByDefault;
import java.nio.charset.StandardCharsets;

@ParametersAreNonnullByDefault
public record StringAsByte(String content) {

    public byte[] bytes() {
        return content == null ? new byte[0] : content.getBytes(StandardCharsets.UTF_8);
    }
}
