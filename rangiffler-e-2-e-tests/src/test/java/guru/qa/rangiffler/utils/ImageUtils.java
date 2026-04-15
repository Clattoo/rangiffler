package guru.qa.rangiffler.utils;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static byte[] classpathBytes(String resourcePath) {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            return IOUtils.toByteArray(is);
        } catch (IOException ex) {
            throw new RuntimeException("Can not read resource: " + resourcePath, ex);
        }
    }

    public static String pngDataUrl(String resourcePath) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(classpathBytes(resourcePath));
    }

    public static byte[] utf8(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    public static String maybeClasspathToDataUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (value.startsWith("data:")) {
            return value;
        }
        return pngDataUrl(value);
    }
}
