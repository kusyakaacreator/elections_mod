package dev.kusyaka.elections_mod;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class NationTabFlagsIntegrationTest {
    @Test
    void nationPickerAndCharacterCreatorDoNotRenderFlags() throws Exception {
        Path picker = Path.of("src/main/java/dev/kusyaka/elections_mod/client/NationSelectionScreen.java");
        Path creator = Path.of("src/main/java/dev/kusyaka/elections_mod/client/CharacterCreatorScreen.java");
        assertTrue(Files.isRegularFile(picker));
        assertTrue(Files.isRegularFile(creator));
        assertFalse(Files.readString(picker).contains("NationFlags"));
        assertFalse(Files.readString(creator).contains("NationFlags"));
    }

    @Test
    void oldPixelatedNationFlagFontAtlasIsRemoved() {
        Path assets = Path.of("src/main/resources/assets/elections_mod");
        assertFalse(Files.exists(assets.resolve("font/nation_flags.json")));
        assertFalse(Files.exists(assets.resolve("font/nation_flags.png")));
        assertFalse(Files.exists(assets.resolve("textures/font/nation_flags.png")));
    }
}
