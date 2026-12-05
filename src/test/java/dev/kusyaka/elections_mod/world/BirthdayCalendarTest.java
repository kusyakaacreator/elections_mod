package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class BirthdayCalendarTest {
    @Test void validatesDayAndMonthIncludingLeapDay() {
        assertTrue(BirthdayCalendar.isValidDayMonth(29, 2));
        assertFalse(BirthdayCalendar.isValidDayMonth(30, 2));
        assertFalse(BirthdayCalendar.isValidDayMonth(0, 1));
        assertFalse(BirthdayCalendar.isValidDayMonth(1, 13));
    }
    @Test void returnsNextBirthdayAfterCurrentDate() {
        assertEquals(LocalDate.of(2001, 6, 15), BirthdayCalendar.nextBirthday(LocalDate.of(2001, 1, 1), 15, 6));
        assertEquals(LocalDate.of(2002, 6, 15), BirthdayCalendar.nextBirthday(LocalDate.of(2001, 6, 15), 15, 6));
    }
    @Test void preservesFebruary29AndClampsInNonLeapYears() {
        assertEquals(LocalDate.of(2001, 2, 28), BirthdayCalendar.nextBirthday(LocalDate.of(2000, 3, 1), 29, 2));
        assertEquals(LocalDate.of(2002, 2, 28), BirthdayCalendar.nextBirthday(LocalDate.of(2001, 3, 1), 29, 2));
        assertEquals(LocalDate.of(2004, 2, 29), BirthdayCalendar.nextBirthday(LocalDate.of(2003, 3, 1), 29, 2));
    }
}
