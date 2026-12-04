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
    void everyNationHasAUniquePrivateUseGlyphAndAFlagTexture() {
        Set<Character> glyphs = new HashSet<>();
        Path assets = Path.of("src/main/resources/assets/elections_mod");
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            char glyph = NationFlags.tabGlyph(nation);
            assertTrue(glyph >= '\uE000' && glyph <= '\uF8FF', "Glyph must be in the private-use area: " + nation);
            assertTrue(glyphs.add(glyph), "Duplicate tab glyph: " + nation);
            Path texture = assets.resolve(NationFlags.location(nation).getPath());
            assertTrue(Files.isRegularFile(texture), "Missing flag texture for " + nation + ": " + texture);
        }
        assertEquals(PoliticalData.Nation.values().length, glyphs.size());
    }

    @Test
    void flagFontAtlasMatchesTheBitmapProviderGrid() throws Exception {
        Path atlasPath = Path.of("src/main/resources/assets/elections_mod/textures/font/nation_flags.png");
        assertTrue(Files.isRegularFile(atlasPath));
        var atlas = ImageIO.read(atlasPath.toFile());
        assertNotNull(atlas);
        assertEquals(108, atlas.getWidth());
        assertEquals(72, atlas.getHeight());
        String fontJson = Files.readString(Path.of("src/main/resources/assets/elections_mod/font/nation_flags.json"));
        assertTrue(fontJson.contains("elections_mod:font/nation_flags.png"));
        assertTrue(Files.isRegularFile(Path.of("src/main/resources/assets/elections_mod/textures/font/nation_flags.png")));
    }
}
