package com.cortezromeo.clansplus.util;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class ScheduleUtil {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm:ss");
    private static final Duration MAX_CATCH_UP = Duration.ofMinutes(5);

    private ScheduleUtil() {
    }


    public static boolean isDue(String time, Instant lastCheck, Instant now, ZoneId zone) {
        LocalTime target;
        try {
            target = LocalTime.parse(time.trim(), TIME);
        } catch (DateTimeParseException exception) {
            return false;
        }
        Instant from = lastCheck.isBefore(now.minus(MAX_CATCH_UP)) ? now.minus(MAX_CATCH_UP) : lastCheck;
        LocalDate today = now.atZone(zone).toLocalDate();
        for (LocalDate date : new LocalDate[]{today.minusDays(1), today}) {
            Instant occurrence = date.atTime(target).atZone(zone).toInstant();
            if (occurrence.isAfter(from) && !occurrence.isAfter(now))
                return true;
        }
        return false;
    }
}
