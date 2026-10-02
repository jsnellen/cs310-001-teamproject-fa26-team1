package edu.jsu.mcis.cs310.tas_fa26;

public class Department {

    private Integer id;
    private String description;
    private Integer terminalid;

    public Department(Integer id, String description, Integer terminalid) {

        this.id = id;
        this.description = description;
        this.terminalid = terminalid;

    }

    public Integer getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Integer getTerminalId() {
        return terminalid;
    }

    @Override
    public String toString() {

        return "#" + id + " (" + description + "), Terminal ID: " + terminalid;

    }

}