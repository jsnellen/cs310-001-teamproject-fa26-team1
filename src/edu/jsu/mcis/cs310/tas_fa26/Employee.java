package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author john c.
 */
public class Employee {
    
    private final int id;
    private final String firstname, middlename, lastname;
    private final LocalDateTime active;
    private final Badge badge;
    private final Department department;
    private final Shift shift;
    private final EmployeeType employeetype;
    
    public Employee(
            int id,
            String firstname,
            String middlename,
            String lastname,
            LocalDateTime active,
            Badge badge,
            Department department,
            Shift shift,
            EmployeeType employeetype) {
        
        this.id = id;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.employeetype = employeetype;
        
    }
    
    public int getId() {
        return id;
    }
    
    public String getFirstName() {
        return firstname;
    }
    
    public String getMiddleName() {
        return middlename;
    }
    
    public String getLastName() {
        return lastname;
    }
    
    public LocalDateTime getActive() {
        return active;
    }
    
    public Badge getBadge() {
        return badge;
    }
    
    public Department getDepartment() {
        return department;
    }
    
    public Shift getShift() {
        return shift;
    }
    
    public EmployeeType getEmployeeType() {
        return employeetype;
    }
    
    @Override
    public String toString() {
        
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");
        
        return "ID #"
                + id
                + ": "
                + lastname
                + ", "
                + firstname
                + " "
                + middlename
                + " (#"
                + badge.getId()
                + "), Type: "
                + employeetype
                + ", Department: "
                + department.getDescription()
                + ", Active: "
                + active.format(formatter);
        
    }
    
}  
