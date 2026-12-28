package com.saeedalizero.oryn;

import org.junit.Test;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class ClockTextFormatterTest {
    private Calendar timeAt(int hour, int minute) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
        calendar.clear();
        calendar.set(2026, Calendar.JANUARY, 1, hour, minute, 0);
        return calendar;
    }

    @Test
    public void twelveHourFormatShowsMidnightAsTwelveAm() {
        assertEquals("12:00 AM", ClockTextFormatter.formatTime(timeAt(0, 0), false));
    }

    @Test
    public void twelveHourFormatShowsNoonAsTwelvePm() {
        assertEquals("12:00 PM", ClockTextFormatter.formatTime(timeAt(12, 0), false));
    }

    @Test
    public void twelveHourFormatPadsHourAndMinute() {
        assertEquals("01:05 PM", ClockTextFormatter.formatTime(timeAt(13, 5), false));
    }

    @Test
    public void twentyFourHourFormatKeepsMidnightAtZero() {
        assertEquals("00:00", ClockTextFormatter.formatTime(timeAt(0, 0), true));
    }

    @Test
    public void twentyFourHourFormatShowsLateEvening() {
        assertEquals("23:59", ClockTextFormatter.formatTime(timeAt(23, 59), true));
    }

    @Test
    public void twelveHourHourPartShowsTwelveAtMidnightAndNoon() {
        assertEquals("12", ClockTextFormatter.formatHour(timeAt(0, 0), false));
        assertEquals("12", ClockTextFormatter.formatHour(timeAt(12, 0), false));
    }

    @Test
    public void hourPartUsesTwoDigitsInTwentyFourHourMode() {
        assertEquals("00", ClockTextFormatter.formatHour(timeAt(0, 0), true));
        assertEquals("23", ClockTextFormatter.formatHour(timeAt(23, 0), true));
    }

    @Test
    public void minutePartIsAlwaysZeroPadded() {
        assertEquals("05", ClockTextFormatter.formatMinute(timeAt(13, 5)));
        assertEquals("59", ClockTextFormatter.formatMinute(timeAt(23, 59)));
    }

    @Test
    public void periodIsAmBeforeNoon() {
        assertEquals("AM", ClockTextFormatter.formatPeriod(timeAt(11, 59), false));
    }

    @Test
    public void periodIsPmAtNoonAndAfter() {
        assertEquals("PM", ClockTextFormatter.formatPeriod(timeAt(12, 0), false));
        assertEquals("PM", ClockTextFormatter.formatPeriod(timeAt(23, 59), false));
    }

    @Test
    public void periodIsEmptyInTwentyFourHourMode() {
        assertEquals("", ClockTextFormatter.formatPeriod(timeAt(18, 0), true));
    }

    @Test
    public void nextMinuteDelayIsSixtySecondsAtMinuteBoundary() {
        assertEquals(60_000L, ClockTextFormatter.millisUntilNextMinute(0L));
    }

    @Test
    public void nextMinuteDelayAccountsForElapsedMilliseconds() {
        assertEquals(29_877L,
                ClockTextFormatter.millisUntilNextMinute(12L * 60_000L + 30_123L));
    }

    @Test
    public void nextMinuteDelayIsOneMillisecondBeforeBoundary() {
        assertEquals(1L, ClockTextFormatter.millisUntilNextMinute(59_999L));
    }

    @Test
    public void dateFormatUsesTheProvidedLocaleAndCalendarTimeZone() {
        assertEquals("Thursday, 1 January 2026",
                ClockTextFormatter.formatDate(timeAt(0, 0), Locale.US));
    }

    @Test
    public void dateFormattingHandlesLeapDay() {
        Calendar leapDay = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
        leapDay.clear();
        leapDay.set(2024, Calendar.FEBRUARY, 29, 23, 59, 0);
        assertEquals("Thursday, 29 February 2024",
                ClockTextFormatter.formatDate(leapDay, Locale.UK));
    }

    @Test
    public void dateFormattingUsesCalendarTimeZoneAcrossDateBoundary() {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
        utc.clear();
        utc.set(2026, Calendar.JANUARY, 1, 0, 30, 0);

        Calendar pacific = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"), Locale.US);
        pacific.setTimeInMillis(utc.getTimeInMillis());

        assertEquals("Thursday, 1 January 2026",
                ClockTextFormatter.formatDate(utc, Locale.US));
        assertEquals("Wednesday, 31 December 2025",
                ClockTextFormatter.formatDate(pacific, Locale.US));
    }

    @Test
    public void minuteDelayHandlesNegativeEpochValues() {
        assertEquals(1L, ClockTextFormatter.millisUntilNextMinute(-1L));
        assertEquals(30_000L, ClockTextFormatter.millisUntilNextMinute(-30_000L));
    }

    @Test
    public void minuteDelayResetsAtPositiveMinuteRollover() {
        assertEquals(60_000L, ClockTextFormatter.millisUntilNextMinute(60_000L));
        assertEquals(59_999L, ClockTextFormatter.millisUntilNextMinute(60_001L));
    }
    @Test
    public void dateFormattingUsesDefaultLocaleWhenLocaleIsNull() {
        Locale originalDefault = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            assertEquals("Thursday, 1 January 2026",
                    ClockTextFormatter.formatDate(timeAt(0, 0), null));
        } finally {
            Locale.setDefault(originalDefault);
        }
    }

}
