package com.cortezromeo.clansplus.util;

import com.cortezromeo.clansplus.Settings;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class TimeUtil {

    public static TimeZone getConfiguredTimeZone() {
        return Settings.TIME_ZONE;
    }

    public static DateFormat getDateFormat(String pattern) {
        DateFormat dateFormat = new SimpleDateFormat(pattern);
        dateFormat.setTimeZone(getConfiguredTimeZone());
        return dateFormat;
    }

    public static String format(String pattern, Date date) {
        return getDateFormat(pattern).format(date);
    }

    public static Calendar getCalendar() {
        return Calendar.getInstance(getConfiguredTimeZone());
    }

}