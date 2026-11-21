package edu.jsu.mcis.cs310.tas_fa26;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

public class Department implements Jsonable {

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
        json.put("id", this.id);
        json.put("description", this.description);
        json.put("terminalid", this.terminalid);
        return json;
    }

}