package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 *<p>Represents scheduling parameters
 * for a single business day.</p>
 * 
 * Stores shift start and stop times, lunch times,
 * rounding intervals, grace periods, dock penalties,
 * and lunch deduction thresholds.
 * 
 * @author john c.
 */
public class DailySchedule {
    
    private final int roundinterval, graceperiod, dockpenalty, lunchthreshold;
    private final LocalTime shiftstart, shiftstop, lunchstart, lunchstop;
    private final int lunchduration, shiftduration;
    
    /**
     * Constructs a Daily Schedule using database values.
     * 
     * @param values map containing daily schedule parameters
     */
    public DailySchedule(Map<String, String> values) {
        
        shiftstart = LocalTime.parse(values.get("shiftstart"));
        shiftstop = LocalTime.parse(values.get("shiftstop"));
        
        roundinterval = Integer.parseInt(values.get("roundinterval"));
        graceperiod = Integer.parseInt(values.get("graceperiod"));
        dockpenalty = Integer.parseInt(values.get("dockpenalty"));
        
        lunchstart = LocalTime.parse(values.get("lunchstart"));
        lunchstop = LocalTime.parse(values.get("lunchstop"));
        
        lunchthreshold = Integer.parseInt(values.get("lunchthreshold"));
        
        lunchduration = calculateDuration(lunchstart, lunchstop);
        shiftduration = calculateDuration(shiftstart, shiftstop);
        
    }
    
    /**
     * Calculates the duration between two times in minutes.
     * Accounts for schedules that cross midnight.
     * 
     * @param start starting time
     * @param stop ending time
     * @return duration in minutes
     */
    private int calculateDuration(LocalTime start, LocalTime stop) {
        
        long minutes = Duration.between(start, stop).toMinutes();
        
        if (minutes < 0) {
            
            minutes += 24 * 60;
            
        }
        
        return (int) minutes;
        
    }
    
    public LocalTime getShiftStart() {        
        return shiftstart;        
    }
    
    public LocalTime getShiftStop() {        
        return shiftstop;        
    }
    
    public int getRoundInterval() {        
        return roundinterval;        
    }
    
    public int getGracePeriod() {        
        return graceperiod;        
    }
    
    public int getDockPenalty() {        
        return dockpenalty;        
    }
    
    public LocalTime getLunchStart() {        
        return lunchstart;        
    }
    
    public LocalTime getLunchStop() {        
        return lunchstop;        
    }
    
    public int getLunchThreshold() {        
        return lunchthreshold;        
    }
    
    public int getLunchDuration() {        
        return lunchduration;        
    }
    
    public int getShiftDuration() {        
        return shiftduration;        
    }
    
}
