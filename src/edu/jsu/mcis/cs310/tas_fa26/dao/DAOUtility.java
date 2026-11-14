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
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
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
        
        public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {
            
            int totalMinutes = 0;
            int dailyMinutes = 0;
            
            if (dailypunchlist.isEmpty()) {
                return 0;
            }
            
            LocalDate currentDay = null;
            
            LocalDateTime clockInTime = null;
            
            DailySchedule schedule = null;
            
            boolean lunchTaken = false;
            boolean workedDuringLunchWindow = false;
            
            for (Punch punch : dailypunchlist) {
                
                LocalDateTime adjustedTime = punch.getAdjustedtimestamp();
                
                LocalDate punchDay = adjustedTime.toLocalDate();
                
                if (currentDay == null) {
                    currentDay = punchDay;
                }
                
                if (!punchDay.equals(currentDay)) {
                    
                    if (!lunchTaken && workedDuringLunchWindow && dailyMinutes > schedule.getLunchThreshold()) {
                        
                        totalMinutes -= schedule.getLunchDuration();
                        
                    }
                    
                    currentDay = punchDay;
                    dailyMinutes = 0;
                    lunchTaken = false;
                    workedDuringLunchWindow = false;
                    clockInTime = null;
                    
                }
                
                schedule = shift.getDailySchedule(punchDay.getDayOfWeek());
                
                if (punch.getPunchtype() == EventType.CLOCK_IN) {
                    
                    clockInTime = adjustedTime;
                    
                } else if (punch.getPunchtype() == EventType.CLOCK_OUT && clockInTime != null) {
                    
                    LocalDateTime clockOutTime = adjustedTime;
                    
                    long minutesWorked = Duration.between(clockInTime, clockOutTime).toMinutes();
                    
                    if (minutesWorked > 0) {
                        
                        totalMinutes += (int) minutesWorked;
                        dailyMinutes += (int) minutesWorked;
                        
                        LocalDateTime lunchStart = currentDay.atTime(schedule.getLunchStart());
                        
                        LocalDateTime lunchStop = currentDay.atTime(schedule.getLunchStop());
                        
                        if (clockInTime.isBefore(lunchStop) && clockOutTime.isAfter(lunchStart)) {
                            
                            workedDuringLunchWindow = true;
                            
                        }
                        
                    }
                    
                    clockInTime = null;
                    
                } else if (punch.getPunchtype() == EventType.TIME_OUT) {
                    
                    clockInTime = null;
                    
                }
                
            }
            
            if (!lunchTaken && workedDuringLunchWindow && dailyMinutes > schedule.getLunchThreshold()) {
                
                totalMinutes -= schedule.getLunchDuration();
                
            }
            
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
        
        // Calculate scheduled minutes for the two-week pay period
        int scheduledMinutes = 0;
        
        for (int week = 0; week < 2; week++) {
            
            for (DayOfWeek day : DayOfWeek.values()) {              
            
                if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {

                    DailySchedule schedule = s.getDailySchedule(day);

                    if (!schedule.getShiftStart().equals(schedule.getShiftStop())) {

                        scheduledMinutes += schedule.getShiftDuration()
                                - schedule.getLunchDuration();

                    }
                
                }
                
            }
            
        }

        double percentage = ((double) (scheduledMinutes - totalMinutesWorked)
                / scheduledMinutes) * 100.0;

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