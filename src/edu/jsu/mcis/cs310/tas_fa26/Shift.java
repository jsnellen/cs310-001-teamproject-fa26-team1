package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.Map;
import java.util.HashMap;

/**
 *<p></p>
 * 
 * @author john c.
 */
public class Shift {
    
    private final int id;
    private final String description;
    private final DailySchedule defaultschedule;
    
    private final Map<String, DailySchedule> dailyschedules;

    /**
     * 
     * @param values 
     */
    public Shift(Map<String, String> values) {
        
        id = Integer.parseInt(values.get("id"));
        description = values.get("description");
        
        defaultschedule = new DailySchedule(values);
        
        dailyschedules = new HashMap<>();
        
        dailyschedules.put(DayOfWeek.MONDAY.toString(), defaultschedule);
        dailyschedules.put(DayOfWeek.TUESDAY.toString(), defaultschedule);
        dailyschedules.put(DayOfWeek.WEDNESDAY.toString(), defaultschedule);
        dailyschedules.put(DayOfWeek.THURSDAY.toString(), defaultschedule);
        dailyschedules.put(DayOfWeek.FRIDAY.toString(), defaultschedule);
        
    }
    
    /**
     * 
     * @return
     */
    public int calculateScheduledHours() {
        
        int scheduledMinutes = 0;
        
        for (DayOfWeek day : DayOfWeek.values()) {
            
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                
                DailySchedule schedule = getDailySchedule(day);
                
                if (!schedule.getShiftStart().equals(schedule.getShiftStop())) {
                    
                    scheduledMinutes += schedule.getShiftDuration()
                            - schedule.getLunchDuration();
                    
                }
                
            }
            
        }
        
        return scheduledMinutes;
        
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
    
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }
    
    public DailySchedule getDailySchedule(DayOfWeek day) {        
        return dailyschedules.getOrDefault(day.toString(), defaultschedule);       
    }
    
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        
        dailyschedules.put(day.toString(), schedule);
        
    }
    
    public LocalTime getShiftStart() {       
        return defaultschedule.getShiftStart();       
    }
    
    public LocalTime getShiftStop() {      
        return defaultschedule.getShiftStop();       
    }
    
    public int getRoundInterval() {       
        return defaultschedule.getRoundInterval();       
    }
    
    public int getGracePeriod() {       
        return defaultschedule.getGracePeriod();       
    }
    
    public int getDockPenalty() {     
        return defaultschedule.getDockPenalty();              
    }
    
    public LocalTime getLunchStart() {     
        return defaultschedule.getLunchStart();     
    }
    
    public LocalTime getLunchStop() {     
        return defaultschedule.getLunchStop();      
    }
    
    public int getLunchThreshold() {     
        return defaultschedule.getLunchThreshold();      
    }
    
    public int getLunchDuration() {      
        return defaultschedule.getLunchDuration();       
    }
    
    public int getShiftDuration() {     
        return defaultschedule.getShiftDuration();      
    }
    
    /**
     * 
     * @return 
     */
    @Override
    public String toString() {
       
        StringBuilder sb = new StringBuilder();
        
        sb.append(description)
                .append(": ")
                .append(getShiftStart())
                .append(" - ")
                .append(getShiftStop())
                .append(" (")
                .append(getShiftDuration())
                .append(" minutes); Lunch: ")
                .append(getLunchStart())
                .append(" - ")
                .append(getLunchStop())
                .append(" (")
                .append(getLunchDuration())
                .append(" minutes)");
                
        return sb.toString();
        
    }
      
}
