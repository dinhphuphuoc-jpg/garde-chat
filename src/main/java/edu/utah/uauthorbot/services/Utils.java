package edu.utah.uauthorbot.services;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

public class Utils {
    public static String dateToISO8601String(Date date) {
        SimpleDateFormat sdf;
        sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formattedDatetime = sdf.format(date);
        return formattedDatetime;
    }

    public static Date now() {
        return Date.from( Instant.now() );
    }
}
