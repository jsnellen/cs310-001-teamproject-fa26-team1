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
    private String adjustmenttype;
    private LocalDate ts;
    
    public Punch(int terminalid, Badge badge, EventType punchtype){
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
        this.originaltimestamp = LocalDateTime.now().withNano(0);
    }
    
    public Punch(int id, int terminalid, Badge badge, LocalDateTime originaltimestamp, EventType punchtype){
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
        this.punchtype = punchtype;
        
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
    
    public String timestampFormat(){
    DateTimeFormatter dtf =
    DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss", Locale.US).withLocale(Locale.US);
    String formattedDate = dtf.format(originaltimestamp).toUpperCase(Locale.US);
    return formattedDate;
    }
    
    public String printOriginal(){
        return "#" + badge.getId() + " " + punchtype + ": " + timestampFormat();
    }
    
    public void adjust(Shift s){
        adjustedtimestamp = originaltimestamp;
    }
    public String printAdjusted() {
        return "#" + badge + " " + punchtype + ": " + adjustedtimestamp;
    }
    public LocalDateTime getAdjustedtimestamp() {
        return this.adjustedtimestamp; 
    }
    public String getAdjustmenttype() {
        return this.adjustmenttype;
    }
     
}
