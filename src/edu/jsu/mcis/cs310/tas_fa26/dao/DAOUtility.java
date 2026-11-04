package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.*;
import java.util.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;
import edu.jsu.mcis.cs310.tas_fa26.Punch;

import java.time.format.DateTimeFormatter;

import com.github.cliftonlabs.json_simple.*;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;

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
            LocalDateTime clockInTime = null;
            
            boolean lunchTaken = false;
            boolean waitingForClockIn = false;

        for (Punch punch : dailypunchlist) {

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
                    }
                }

                clockInTime = null;
                waitingForClockIn = true;
            }

            else if (punch.getPunchtype() == EventType.TIME_OUT) {
                clockInTime = null;
            }
            
        }
            
            // Deduct lunch if no lunch break was recorded
            if (!lunchTaken && totalMinutes > shift.getLunchThreshold()) {
                totalMinutes -= shift.getLunchDuration();
            }
     
                return totalMinutes;
    }
    
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss", Locale.US);
    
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
}
