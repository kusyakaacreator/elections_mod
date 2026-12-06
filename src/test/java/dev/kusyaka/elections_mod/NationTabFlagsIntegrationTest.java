package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.client.NationFlags;
import dev.kusyaka.elections_mod.data.PoliticalData;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NationTabFlagsIntegrationTest {
    @Test
    void everyNationUsesItsOwnStandaloneFlagPng() throws Exception {
        Set<String> texturePaths = new HashSet<>();
        Path assets = Path.of("src/main/resources/assets/elections_mod");
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            String expectedFile = nation.name().toLowerCase(java.util.Locale.ROOT) + ".png";
            Path texture = assets.resolve(NationFlags.location(nation).getPath());
            assertEquals("textures/gui/flags/" + expectedFile, NationFlags.location(nation).getPath(),
                    "Each nation must resolve directly to its own PNG: " + nation);
            assertTrue(texturePaths.add(texture.toString()), "Two countries unexpectedly share a flag texture: " + nation);
            assertTrue(Files.isRegularFile(texture), "Missing standalone flag texture for " + nation + ": " + texture);
            var image = ImageIO.read(texture.toFile());
            assertNotNull(image, "Unreadable PNG for " + nation);
            assertEquals(96, image.getWidth(), "Unexpected flag width for " + nation);
            assertEquals(64, image.getHeight(), "Unexpected flag height for " + nation);
        }
        assertEquals(PoliticalData.Nation.values().length, texturePaths.size());
    }

    @Test
    void oldPixelatedNationFlagFontAtlasIsRemoved() {
        Path assets = Path.of("src/main/resources/assets/elections_mod");
        assertFalse(Files.exists(assets.resolve("font/nation_flags.json")));
        assertFalse(Files.exists(assets.resolve("font/nation_flags.png")));
        assertFalse(Files.exists(assets.resolve("textures/font/nation_flags.png")));
    }
}
