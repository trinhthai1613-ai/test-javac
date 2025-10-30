package com.leavemgmt.util;
import com.leavemgmt.model.*;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date operations
 */
public class DateUtil {
    
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    /**
     * Calculate working days between two dates (excluding weekends)
     * @param startDate Start date
     * @param endDate End date
     * @return Number of working days
     */
    public static BigDecimal calculateWorkingDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return BigDecimal.ZERO;
        }
        
        if (startDate.isAfter(endDate)) {
            return BigDecimal.ZERO;
        }
        
        long totalDays = 0;
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            DayOfWeek dayOfWeek = current.getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                totalDays++;
            }
            current = current.plusDays(1);
        }
        
        return BigDecimal.valueOf(totalDays);
    }
    
    /**
     * Check if a date is a weekend
     */
    public static boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }
    
    /**
     * Format date for display
     */
    public static String formatForDisplay(LocalDate date) {
        if (date == null) return "";
        return date.format(DISPLAY_FORMATTER);
    }
    
    /**
     * Parse date from string
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateString, DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get current year
     */
    public static int getCurrentYear() {
        return LocalDate.now().getYear();
    }
    
    /**
     * Check if date range overlaps with another date range
     */
    public static boolean isOverlapping(LocalDate start1, LocalDate end1, 
                                       LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !end1.isBefore(start2);
    }
}
