package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


/**
 *
 * @author 
 */
public class Punch implements Jsonable {
    private int terminalid;
    private Badge badge;
    private EventType punchtype;
    private int id;
    private LocalDateTime originaltimestamp;
    private LocalDateTime adjustedtimestamp;
    private LocalDate ts;
    private PunchAdjustmentType adjustmenttype;
    
    public Punch(int terminalid, Badge badge, EventType punchtype){
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
        this.originaltimestamp = LocalDateTime.now().withNano(0);
        this.adjustedtimestamp = null;
        this.adjustmenttype = PunchAdjustmentType.NONE;
    }
    
    public Punch(int id, int terminalid, Badge badge, LocalDateTime originaltimestamp, EventType punchtype){
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
        this.punchtype = punchtype;
        this.adjustedtimestamp = originaltimestamp;
        this.adjustmenttype = PunchAdjustmentType.NONE;
        
    }
    
    public Punch(int id, int terminalid, Badge badge, LocalDate ts, EventType punchtype){
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.ts = ts;
        this.punchtype = punchtype;
        
    }

    
    public int getTerminalid(){
        return this.terminalid;
    }
    
    public Badge getBadge(){
        return this.badge;
    }
    
    public EventType getPunchtype(){
        return this.punchtype;
    }
    
    public int getId(){
        return this.id;
    }
    
    public LocalDateTime getOriginaltimestamp(){
        return this.originaltimestamp;
    }
    
    public LocalDateTime getAdjustedtimestamp(){
        return this.adjustedtimestamp;
    }
    
    public PunchAdjustmentType getAdjustmenttype(){
        return this.adjustmenttype;
    }
    
    public String printOriginal() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEE MM/dd/yyyy HH:mm:ss", Locale.US
        );

        String formattedTime = originaltimestamp
                .format(formatter)
                .toUpperCase(Locale.US);

        return "#" + badge.getId() + " " + punchtype
                + ": " + formattedTime;
    }   
    
    public void adjust(Shift shift){
        
        if (shift == null || originaltimestamp == null) {
            
            throw new IllegalArgumentException("Shift and original timestamp cannot be null");
        
        }
        
        adjustedtimestamp = originaltimestamp;
        adjustmenttype = PunchAdjustmentType.NONE;
        
        DailySchedule schedule = shift.getDailySchedule(originaltimestamp.getDayOfWeek());
        
        boolean isWeekend = originaltimestamp.getDayOfWeek() == java.time.DayOfWeek.SATURDAY || originaltimestamp.getDayOfWeek() == java.time.DayOfWeek.SUNDAY;
        
        int interval = schedule.getRoundInterval();
        
        if (interval <= 0) {
            
            throw new IllegalArgumentException("Rounding interval must be positive");
            
        }
        
        int seconds = originaltimestamp.toLocalTime().toSecondOfDay();
        long intervalSeconds = interval * 60L;
        
        if (originaltimestamp.getMinute() % interval == 0) {
            
            adjustedtimestamp = originaltimestamp.withSecond(0).withNano(0);
            adjustmenttype = PunchAdjustmentType.NONE;
            
        } else {
            
            long roundSeconds = ((seconds + intervalSeconds / 2) / intervalSeconds) * intervalSeconds;
            adjustedtimestamp = originaltimestamp.toLocalDate().atStartOfDay().plusSeconds(roundSeconds);
            adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
            
        }
        
        if (!isWeekend) {
            
            LocalDateTime lunchStart = originaltimestamp.toLocalDate().atTime(schedule.getLunchStart());
            
            LocalDateTime lunchStop = originaltimestamp.toLocalDate().atTime(schedule.getLunchStop());
            
            long lunchWindow = schedule.getRoundInterval() * 60L;
            
            long secondsFromLunchStart = Duration.between(lunchStart, originaltimestamp).getSeconds();
            
            long secondsFromLunchStop = Duration.between(lunchStop, originaltimestamp).getSeconds();
            
            if (punchtype == EventType.CLOCK_OUT && Math.abs(secondsFromLunchStart) <= lunchWindow) {
                
                adjustedtimestamp = lunchStart;
                adjustmenttype = PunchAdjustmentType.LUNCH_START;
                
            } else if (punchtype == EventType.CLOCK_IN && Math.abs(secondsFromLunchStop) <= lunchWindow) {
                
                adjustedtimestamp = lunchStop;
                adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
            
            }
                
        }   
        
        // Apply shift-start rules to weekday clock-ins
        if (!isWeekend && punchtype == EventType.CLOCK_IN
            && adjustmenttype != PunchAdjustmentType.LUNCH_STOP) {

            LocalDateTime shiftStart = originaltimestamp.toLocalDate()
                    .atTime(schedule.getShiftStart());

        long secondsFromStart = java.time.Duration.between(
            shiftStart, originaltimestamp
                ).getSeconds();

            int gracePeriod = schedule.getGracePeriod();
            int dockPenalty = schedule.getDockPenalty();

        if (secondsFromStart <= gracePeriod * 60L
            && secondsFromStart >= -schedule.getRoundInterval() * 60L) {

                adjustedtimestamp = shiftStart;
                adjustmenttype = PunchAdjustmentType.SHIFT_START;

         } else if (secondsFromStart > gracePeriod * 60L
                && secondsFromStart <= dockPenalty * 60L) {

             adjustedtimestamp = shiftStart.plusMinutes(dockPenalty);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
             }
        }
        // Apply shift-stop rules to weekday clock-outs
        if (!isWeekend && punchtype == EventType.CLOCK_OUT
            && adjustmenttype != PunchAdjustmentType.LUNCH_START) {

            LocalDateTime shiftStop = originaltimestamp.toLocalDate()
                    .atTime(schedule.getShiftStop());

            long secondsFromStop = java.time.Duration.between(
                    shiftStop, originaltimestamp
            ).getSeconds();

            long graceSeconds = schedule.getGracePeriod() * 60L;
            long dockSeconds = schedule.getDockPenalty() * 60L;

            if (secondsFromStop >= -graceSeconds
                && secondsFromStop <= dockSeconds) {

                adjustedtimestamp = shiftStop;
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;

            } else if (secondsFromStop < -graceSeconds
                    && secondsFromStop >= -dockSeconds) {

                adjustedtimestamp = shiftStop.minusMinutes(
                        schedule.getDockPenalty()
                );
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
            }
        }
    }
    public String printAdjusted() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEE MM/dd/yyyy HH:mm:ss", Locale.US
        );

        String formattedTime = adjustedtimestamp
                .format(formatter)
                .toUpperCase(Locale.US);

        return "#" + badge.getId() + " " + punchtype
                + ": " + formattedTime
                + " (" + adjustmenttype + ")";
    }
    
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
        "EEE MM/dd/yyyy HH:mm:ss", Locale.US
);
        json.put("id", this.id);
    json.put("terminalid", this.terminalid);
    json.put("badge", this.badge);
    json.put("eventtype", this.punchtype == null
            ? null
            : this.punchtype.getValue());
    json.put("originaltimestamp", this.originaltimestamp == null
            ? null
            : this.originaltimestamp.format(formatter));
    json.put("adjustedtimestamp", this.adjustedtimestamp == null
            ? null
            : this.adjustedtimestamp.format(formatter));
    json.put("adjustmenttype", this.adjustmenttype == null
            ? null
            : this.adjustmenttype.getValue());        
        return json;
    }
}
