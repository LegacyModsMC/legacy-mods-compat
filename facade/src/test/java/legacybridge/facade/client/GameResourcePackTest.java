package legacybridge.facade.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class GameResourcePackTest {
    @Test void langFileFoundWhateverItsCase(@TempDir Path dir) throws Exception {
        Path jar = dir.resolve("m.jar");
        try (var out = new ZipOutputStream(java.nio.file.Files.newOutputStream(jar))) {
            out.putNextEntry(new ZipEntry("assets/buildcraft/lang/en_US.lang"));
            out.write("a=b".getBytes());
            out.closeEntry();
        }
        try (var z = new ZipFile(jar.toFile())) {
            assertNotNull(GameResourcePack.entryIgnoreCase(z, "assets/buildcraft/lang/en_us.lang"));
            assertNull(GameResourcePack.entryIgnoreCase(z, "assets/buildcraft/lang/fr_fr.lang"));
        }
    }
}
