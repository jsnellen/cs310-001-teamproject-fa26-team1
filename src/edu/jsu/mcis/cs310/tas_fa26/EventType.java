package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

public enum EventType implements JsonKey {

    CLOCK_OUT("CLOCK OUT"),
    CLOCK_IN("CLOCK IN"),
    TIME_OUT("TIME OUT");

    private final String description;

    private EventType(String d) {
        description = d;
    }
      
    //Create a method to convert from eventtype to integers using switchcase.
    
    public static EventType eventtypetoInt(int value){
        return switch(value){
        
            case 0 -> CLOCK_OUT;
            case 1 -> CLOCK_IN;
            case 2 -> TIME_OUT;
                
            default -> throw new IllegalArgumentException(
             "Improper entry."
            );
        
        };
    
    }

    @Override
    public String toString() {
        return description;
    }
    
    private static final EventType[] VALUES = values();
    @Override
    public String getKey() { return this.name().toLowerCase(); }
    @Override
    public Object getValue() { return this.description; }
    public static String toJson() {
        JsonArray json = new JsonArray();
        for (int i = 0; i < VALUES.length; ++i) {
            JsonObject value = new JsonObject();
            value.put("ordinal", VALUES[i].ordinal());
            value.put("name", VALUES[i].name());
            value.put("description", VALUES[i].description);
            json.add(value);
        }
        return Jsoner.serialize(json);
    }

}
