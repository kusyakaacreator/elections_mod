package dev.kusyaka.elections_mod.world;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;

/** Date-of-birth helpers. The player's selected day/month are preserved across non-leap years. */
public final class BirthdayCalendar {
    private BirthdayCalendar() {}

    public static boolean isValidDayMonth(int day, int month) {
        if (month < 1 || month > 12 || day < 1) return false;
        return day <= YearMonth.of(2000, month).lengthOfMonth(); // 2000 permits February 29.
    }

    public static int daysInMonth(int month) {
        if (month < 1 || month > 12) throw new IllegalArgumentException("month must be 1..12");
        return YearMonth.of(2000, month).lengthOfMonth();
    }

    /** Returns the next occurrence strictly after currentDate, clamping Feb 29 in non-leap years. */
    public static LocalDate nextBirthday(LocalDate currentDate, int day, int month) {
        if (currentDate == null) throw new IllegalArgumentException("currentDate cannot be null");
        if (!isValidDayMonth(day, month)) throw new IllegalArgumentException("Invalid birthday day/month");
        LocalDate candidate = birthdayInYear(currentDate.getYear(), day, month);
        if (!candidate.isAfter(currentDate)) candidate = birthdayInYear(currentDate.getYear() + 1, day, month);
        return candidate;
    }

    public static LocalDate birthdayInYear(int year, int day, int month) {
        if (!isValidDayMonth(day, month)) throw new IllegalArgumentException("Invalid birthday day/month");
        int safeDay = Math.min(day, YearMonth.of(year, month).lengthOfMonth());
        try {
            return LocalDate.of(year, month, safeDay);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Invalid birthday", exception);
        }
    }
}
