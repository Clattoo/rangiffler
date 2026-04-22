package guru.qa.rangiffler.utils;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.util.Arrays;
import java.util.List;

@ParametersAreNonnullByDefault
public final class FileUtils {

    private FileUtils() {
    }

    @Nonnull
    public static List<File> nonEmptyFilesFrom(String directory) {
        final File resultsDirectory = new File(directory);
        final File[] files = resultsDirectory.listFiles(file -> file.isFile() && file.length() > 0);
        return files == null
                ? List.of()
                : Arrays.stream(files).toList();
    }
}
