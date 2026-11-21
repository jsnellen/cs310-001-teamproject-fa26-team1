package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import static edu.jsu.mcis.cs310.tas_fa26.EventType.values;

public enum PunchAdjustmentType implements JsonKey {

    NONE("None"),
    SHIFT_START("Shift Start"),
    SHIFT_STOP("Shift Stop"),
    SHIFT_DOCK("Shift Dock"),
    LUNCH_START("Lunch Start"),
    LUNCH_STOP("Lunch Stop"),
    INTERVAL_ROUND("Interval Round");

    private final String description;

    private PunchAdjustmentType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }
    
    private static final PunchAdjustmentType[] VALUES = values();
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
