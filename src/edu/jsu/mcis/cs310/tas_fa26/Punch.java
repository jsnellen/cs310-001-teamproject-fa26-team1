/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;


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
    
    
    public Punch(int terminalid, Badge badge, EventType punchtype){
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
    }
    
    public Punch(int id, int terminalid, Badge badge, LocalDateTime originaltimestamp, EventType punchtype){
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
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
    
    public String printOriginal(){
        return "#" + badge + " " + punchtype + ": " + originaltimestamp;
    }
    
    
    
}
