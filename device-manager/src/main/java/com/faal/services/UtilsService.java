package com.faal.services;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
public class UtilsService {

    /**
     * convert Date to LocalDateTime
     * @param dateToConvert Date
     * @return LocalDateTime
     */
    public static LocalDateTime convertToLocalDateTime(Date dateToConvert) {
        return LocalDateTime.ofInstant(
            dateToConvert.toInstant(), ZoneId.systemDefault());
    }

    /**
     * Convert LocalDateTime to Date
     * @param dateToConvert LocalDateTime
     * @return Date
     */
    public static Date convertToDate(LocalDateTime dateToConvert) {
        return Date
            .from(dateToConvert.atZone(ZoneId.systemDefault())
                .toInstant());
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        if (value <= 0) return 0.0;

        return new BigDecimal(value).setScale(places, RoundingMode.HALF_UP).doubleValue();
    }
}
