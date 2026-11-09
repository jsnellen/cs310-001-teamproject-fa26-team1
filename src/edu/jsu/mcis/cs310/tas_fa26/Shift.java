package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map; 
/**
 *<p></p>
 * @author john c.
 */
public class Shift {
    
    private final int id, roundinterval, graceperiod, dockpenalty, lunchthreshold;
    private final String description;
    private final LocalTime shiftstart, shiftstop, lunchstart, lunchstop;
    
    private final int lunchduration, shiftduration;

    /**
     * 
     * @param values 
     */
    public Shift(Map<String, String> values) {
        
        id = Integer.parseInt(values.get("id"));
        description = values.get("description");
        
        shiftstart = LocalTime.parse(values.get ("shiftstart"));
        shiftstop = LocalTime.parse(values.get ("shiftstop"));
        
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
     * 
     * @param start
     * @param stop
     * @return 
     */
    private int calculateDuration(LocalTime start, LocalTime stop) {
        
        long minutes = Duration.between(start, stop).toMinutes();
        
        /*
        * A shift can cross over past midnight.
        * This produces a negative duration,
        * so twenty four hours should be added
        */
        if (minutes < 0) {
            minutes += 24 * 60;
        }
        
        return (int) minutes;
        
    }
    
    /**
     * 
     * @return 
     */
    public int getId() {
        return id;      
    }
    
    public String getDescription() {       
        return description;       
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
    
    /**
     * 
     * @return 
     */
    @Override
    public String toString() {
        
        return description
                + ": "
                + shiftstart
                + " - "
                + shiftstop
                + " ("
                + shiftduration
                + " minutes); Lunch: "
                + lunchstart
                + " - "
                + lunchstop
                + " ("
                + lunchduration
                + " minutes)";
        
    }
      
}
