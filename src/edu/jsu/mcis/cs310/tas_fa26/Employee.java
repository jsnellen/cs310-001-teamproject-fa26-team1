package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *<p></p>
 * 
 * @author john c.
 */
public class Employee implements Jsonable {
    
    private final int id;
    private final String firstname, middlename, lastname;
    private final LocalDateTime active;
    private final Badge badge;
    private final Department department;
    private final Shift shift;
    private final EmployeeType employeetype;
    
    /**
     * 
     * @param id
     * @param firstname
     * @param middlename
     * @param lastname
     * @param active
     * @param badge
     * @param department
     * @param shift
     * @param employeetype 
     */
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
        this.employeetype = employeetype;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        
        
    }
    
    /**
     * 
     * @return 
     */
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
    
    /**
     * 
     * @return 
     */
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
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        JsonObject json = new JsonObject();
        json.put("id", this.id);
        json.put("firstname", this.firstname);
        json.put("middlename", this.middlename);
        json.put("lastname", this.lastname);
        json.put("active", this.active.format(formatter));
        json.put("badge", this.badge);
        json.put("department", this.department);
        json.put("shift", this.shift);
        json.put("employeetype", this.employeetype.getValue());
        json.put("inactive", null);
        
        return json;
    }
    
}  
