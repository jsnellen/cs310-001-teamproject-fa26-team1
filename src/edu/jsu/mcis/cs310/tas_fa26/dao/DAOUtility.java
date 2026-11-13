package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.*;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
    public final class DAOUtility {
           public static int calculateTotalMinutes(
            ArrayList<Punch> dailypunchlist, Shift shift) {

        int totalMinutes = 0;
        
            int dailyMinutes = 0;
            LocalDate currentDay = null;
        
            System.out.println("DEBUG Shift Duration: " + shift.getShiftDuration());
            System.out.println("DEBUG Lunch Threshold: " + shift.getLunchThreshold());
            System.out.println("DEBUG Lunch Duration: " + shift.getLunchDuration());
            System.out.println("DEBUG Shift: " + shift.getDescription());
            System.out.println("DEBUG Lunch Start: " + shift.getLunchStart());
            System.out.println("DEBUG Lunch Stop: " + shift.getLunchStop());
            
            LocalDateTime clockInTime = null;
            
            boolean lunchTaken = false;
            boolean waitingForClockIn = false;
            boolean workedDuringLunchWindow = false;

        for (Punch punch : dailypunchlist) {
            
            LocalDate punchDay = punch.getAdjustedtimestamp().toLocalDate();
            
            if (currentDay == null) {
                 currentDay = punchDay;
                 
            }
            
            if (!punchDay.equals(currentDay)) {

                System.out.println("DEBUG Day: " + currentDay
                        + " | Minutes: " + dailyMinutes
                        + " | Lunch Taken: " + lunchTaken);
                
                if (!lunchTaken && workedDuringLunchWindow && dailyMinutes > shift.getLunchThreshold()) {
                    totalMinutes -= shift.getLunchDuration();
                    System.out.println("DEBUG Lunch deducted for: " + currentDay);
    
                }

                currentDay = punchDay;
                dailyMinutes = 0;
                lunchTaken = false;
                waitingForClockIn = false;
                workedDuringLunchWindow = false;
                
                }
            
            System.out.println("DEBUG Punch: " + punch.getPunchtype()
                     + " | " + punch.getAdjustedtimestamp());

            if (punch.getPunchtype() == EventType.CLOCK_IN) {

            if (waitingForClockIn) {
                lunchTaken = true;
                waitingForClockIn = false;
            }

            clockInTime = punch.getAdjustedtimestamp();

        } else if (punch.getPunchtype() == EventType.CLOCK_OUT
                && clockInTime != null) {

                LocalDateTime clockOutTime = punch.getAdjustedtimestamp();

                if (clockOutTime != null) {
                    long minutesWorked = Duration.between(
                            clockInTime, clockOutTime
                    ).toMinutes();

                    if (minutesWorked > 0) {
                        totalMinutes += (int) minutesWorked;
                        dailyMinutes += (int) minutesWorked;
                        
                        LocalDateTime lunchStart =
                                currentDay.atTime(shift.getLunchStart());
                        
                        LocalDateTime lunchStop =
                                currentDay.atTime(shift.getLunchStop());
                        
                        if (clockInTime.isBefore(lunchStop)
                                && clockOutTime.isAfter(lunchStart)) {
                            
                            workedDuringLunchWindow = true;
                            
                        }
                    }
                }

                clockInTime = null;
                waitingForClockIn = true;
            }

            else if (punch.getPunchtype() == EventType.TIME_OUT) {
                clockInTime = null;
            }
            
        }
            
            System.out.println("DEBUG Final Day: " + currentDay
                    + " | Minutes: " + dailyMinutes
                    + " | Lunch Taken: " + lunchTaken);
            
            // Deduct lunch for the final workday if necessary
            if (!lunchTaken && workedDuringLunchWindow && dailyMinutes > shift.getLunchThreshold()) {
                 totalMinutes -= shift.getLunchDuration();
            }
            
                System.out.println("DEBUG Final Day After Lunch: " + totalMinutes);
                 
                System.out.println("DEBUG Total Minutes: " + totalMinutes);
                        
                return totalMinutes;
    }
    
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss", Locale.US);

    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchList,
            Shift s) {

        Map<LocalDate, ArrayList<Punch>> punchesByDay = new TreeMap<>();

        for (Punch punch : punchList) {
            LocalDate date = punch.getOriginaltimestamp().toLocalDate();
            punchesByDay.computeIfAbsent(date, k -> new ArrayList<>()).add(punch);
        }

        int totalMinutesWorked = 0;

        for (ArrayList<Punch> dailyPunches : punchesByDay.values()) {
            totalMinutesWorked += calculateTotalMinutes(dailyPunches, s);
        }

        int dailyScheduledMinutes = s.getShiftDuration()
                - s.getLunchDuration();

        int weeklyScheduledMinutes = dailyScheduledMinutes * 5;

        double percentage = ((double) (weeklyScheduledMinutes - totalMinutesWorked)
                / weeklyScheduledMinutes) * 100.0;

        BigDecimal absenteeism = BigDecimal.valueOf(percentage)
                .setScale(2, RoundingMode.HALF_UP);

        return absenteeism;
    }

    private DAOUtility() {
        
    }
    
    public static String getPunchListAsJSON(
            ArrayList<Punch> punchList) {
        
        JsonArray jsonArray = new JsonArray();
        
        for (Punch punch : punchList) {
            
            JsonObject jsonPunch = new JsonObject();
            
            jsonPunch.put("id",
                    String.valueOf(punch.getId()));
            
            jsonPunch.put("badgeid",
                    punch.getBadge().getId());
            
            jsonPunch.put("terminalid",
                    String.valueOf(punch.getTerminalid()));
            
            jsonPunch.put("punchtype",
                    punch.getPunchtype().toString());
            
            jsonPunch.put("adjustmenttype",
                    String.valueOf(punch.getAdjustmenttype()));
            
            jsonPunch.put("originaltimestamp",
                    punch.getOriginaltimestamp()
                            .format(TIMESTAMP_FORMAT)
                            .toUpperCase(Locale.US));
            
            String adjustedTimestamp;
            
            if (punch.getAdjustedtimestamp() == null) {
                
                adjustedTimestamp = "";
                
            }
            else {
                
                adjustedTimestamp = punch.getAdjustedtimestamp()
                        .format(TIMESTAMP_FORMAT)
                        .toUpperCase(Locale.US);
                
            }
            
            jsonPunch.put("adjustedtimestamp",
                    adjustedTimestamp);
            
            jsonArray.add(jsonPunch);
            
        }
        
        return Jsoner.serialize(jsonArray);
        
    }
    
    /**
     * Generates JSON string  containing pay period
     * punches, total accrued minutes, and absenteeism
     * percentage.
     * 
     * @param
     * @param
     * @return
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {
        
        JsonObject json = new JsonObject();
        JsonArray punches = new JsonArray();
        
        Map<LocalDate, ArrayList<Punch>> punchesByDay = new TreeMap<>();
        
        for (Punch punch : punchlist) {
            
            LocalDate date = punch.getOriginaltimestamp().toLocalDate();
            
            punchesByDay.computeIfAbsent(
                    date, k -> new ArrayList<>()
            ).add(punch);
            
            JsonObject punchdata = new JsonObject();
            
            punchdata.put("originaltimestamp", punch.getOriginaltimestamp().format(TIMESTAMP_FORMAT).toUpperCase(Locale.US));
            
            punchdata.put("badgeid", String.valueOf(punch.getBadge().getId()));
            
            String adjustedTimestamp = "";
            
            if (punch.getAdjustedtimestamp() != null) {
                
                adjustedTimestamp = punch.getAdjustedtimestamp().format(TIMESTAMP_FORMAT).toUpperCase(Locale.US);
                
            }
            
            punchdata.put("adjustedtimestamp", adjustedTimestamp);
            
            punchdata.put("adjustmenttype", String.valueOf(punch.getAdjustmenttype()));
            
            punchdata.put("terminalid", String.valueOf(punch.getTerminalid()));
            
            punchdata.put("id", String.valueOf(punch.getId()));
                    
            punchdata.put("punchtype", punch.getPunchtype().toString());        
            
            punches.add(punchdata);
            
        }
        
        json.put("punchlist", punches);
        
        int totalminutes = 0;
        
        for (ArrayList<Punch> dailyPunches : punchesByDay.values()) {
            
            totalminutes += calculateTotalMinutes(dailyPunches, shift);
            
        }
        
        json.put("totalminutes", totalminutes);
        
        BigDecimal absenteeism = calculateAbsenteeism(punchlist, shift);
        
        json.put("absenteeism", absenteeism.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%");
        
        return Jsoner.serialize(json);
        
    }
    
}