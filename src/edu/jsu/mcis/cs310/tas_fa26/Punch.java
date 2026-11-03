package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


/**
 *
 * @author dmiddlebrooks@stu.jsu.edu
 */
public class Punch {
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
        if (shift == null || originaltimestamp == null){
            throw new IllegalArgumentException(
                 "Shift and original timestamp canot be null"
            );
        }
        //Begin with the original timestamp
        adjustedtimestamp = originaltimestamp;
        adjustmenttype = PunchAdjustmentType.NONE;
        
        //Determine whether the punch occured on a weekend
        boolean isWeekend = 
                originaltimestamp.getDayOfWeek() == java.time.DayOfWeek.SATURDAY ||
                originaltimestamp.getDayOfWeek() == java.time.DayOfWeek.SUNDAY;
        //Get the rounding interval from the shift
        int interval = shift.getRoundInterval();
        
        if (interval <= 0){
            throw new IllegalArgumentException(
                "Rounding interval must be positive"
            );
        }
        //Convert the orignal time into seconds since midnight
        int seconds = originaltimestamp.toLocalTime().toSecondOfDay();
        
        //Convert the rounding interval into seconds
        long intervalSeconds = interval * 60L;
        
        //Roundto the nearest interval
        long roundSeconds = 
                ((seconds + intervalSeconds / 2) / intervalSeconds)
                * intervalSeconds;
        
        //Calculate the adjusted timestamp
        adjustedtimestamp = originaltimestamp.toLocalDate()
                .atStartOfDay()
                .plusSeconds(roundSeconds);
        
        //Record the reason for the adjustment
        adjustmenttype = (seconds / 60) % interval == 0
            ? PunchAdjustmentType.NONE
            : PunchAdjustmentType.INTERVAL_ROUND;
        
        // Get the scheduled lunch times for this date
        LocalDateTime lunchStart = originaltimestamp.toLocalDate()
                .atTime(shift.getLunchStart());

        LocalDateTime lunchStop = originaltimestamp.toLocalDate()
                .atTime(shift.getLunchStop());
        
        // Check lunch adjustments on weekdays
        if (!isWeekend) {

            long secondsFromLunchStart = java.time.Duration.between(
                 lunchStart, originaltimestamp
                     ).getSeconds();

            long secondsFromLunchStop = java.time.Duration.between(
                lunchStop, originaltimestamp
                ).getSeconds();

        long lunchWindow = shift.getRoundInterval() * 60L;

        if (punchtype == EventType.CLOCK_OUT
                && Math.abs(secondsFromLunchStart) <= lunchWindow) {

            adjustedtimestamp = lunchStart;
            adjustmenttype = PunchAdjustmentType.LUNCH_START;

        } else if (punchtype == EventType.CLOCK_IN
                && Math.abs(secondsFromLunchStop) <= lunchWindow) {

            adjustedtimestamp = lunchStop;
            adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
        }
    }
        
        // Apply shift-start rules to weekday clock-ins
        if (!isWeekend && punchtype == EventType.CLOCK_IN
            && adjustmenttype != PunchAdjustmentType.LUNCH_STOP) {

            LocalDateTime shiftStart = originaltimestamp.toLocalDate()
                    .atTime(shift.getShiftStart());

        long secondsFromStart = java.time.Duration.between(
            shiftStart, originaltimestamp
                ).getSeconds();

            int gracePeriod = shift.getGracePeriod();
            int dockPenalty = shift.getDockPenalty();

        if (secondsFromStart <= gracePeriod * 60L
            && secondsFromStart >= -shift.getRoundInterval() * 60L) {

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
                    .atTime(shift.getShiftStop());

            long secondsFromStop = java.time.Duration.between(
                    shiftStop, originaltimestamp
            ).getSeconds();

            long graceSeconds = shift.getGracePeriod() * 60L;
            long dockSeconds = shift.getDockPenalty() * 60L;
            long intervalSecondsForStop = shift.getRoundInterval() * 60L;

            if (secondsFromStop >= -graceSeconds
                && secondsFromStop <= intervalSecondsForStop / 2
                && !(secondsFromStop > 0
                     && (seconds / 60) % interval == 0)) {

                adjustedtimestamp = shiftStop;
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;

            } else if (secondsFromStop < -graceSeconds
                    && secondsFromStop >= -dockSeconds) {

                adjustedtimestamp = shiftStop.minusMinutes(
                        shift.getDockPenalty()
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
}
