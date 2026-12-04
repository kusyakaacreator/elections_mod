package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeparatistNameDataTest {
    @Test
    void tatarstanHasTenMaleNamesAndSurnames() {
        assertEquals(10, SeparatistNameData.tatarMaleNames().size());
        assertEquals(10, SeparatistNameData.tatarMaleSurnames().size());
        assertTrue(SeparatistNameData.tatarMaleNames().stream().allMatch(name -> name.matches("[А-Яа-яӘӨҮҖҢҺәөүҗңһ]+")));
    }
}
