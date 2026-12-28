package com.saeedalizero.oryn;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/** Pure formatting helpers for the clock's time and date labels. */
public final class ClockTextFormatter {
    private ClockTextFormatter() {
        // Utility class.
    }

    public static String formatHour(Calendar time, boolean use24Hour) {
        int hour = time.get(Calendar.HOUR_OF_DAY);
        if (use24Hour) {
            return twoDigits(hour);
        }

        int displayHour = hour % 12;
        if (displayHour == 0) {
            displayHour = 12;
        }
        return twoDigits(displayHour);
    }

    public static String formatMinute(Calendar time) {
        return twoDigits(time.get(Calendar.MINUTE));
    }

    public static String formatTime(Calendar time, boolean use24Hour) {
        String formattedTime = formatHour(time, use24Hour) + ":" + formatMinute(time);
        return use24Hour ? formattedTime : formattedTime + " " + formatPeriod(time, false);
    }

    /** Returns the AM/PM suffix for 12-hour displays, or an empty value for 24-hour time. */
    public static String formatPeriod(Calendar time, boolean use24Hour) {
        if (use24Hour) {
            return "";
        }
        return time.get(Calendar.HOUR_OF_DAY) < 12 ? "AM" : "PM";
    }

    public static String formatDate(Calendar date, Locale locale) {
        Locale safeLocale = locale == null ? Locale.getDefault() : locale;
        SimpleDateFormat formatter =
                new SimpleDateFormat("EEEE, d MMMM yyyy", safeLocale);
        TimeZone timeZone = date.getTimeZone();
        formatter.setTimeZone(timeZone);
        return formatter.format(date.getTime());
    }

    /**
     * Returns the delay until the next wall-clock minute boundary.
     * The clock does not display seconds, so refreshing more often is unnecessary.
     */
    public static long millisUntilNextMinute(long currentTimeMillis) {
        long remainder = currentTimeMillis % 60_000L;
        if (remainder < 0L) {
            remainder += 60_000L;
        }
        return 60_000L - remainder;
    }

    private static String twoDigits(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }
}
