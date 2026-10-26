package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.*;
import java.util.*;
<<<<<<< HEAD
import java.util.ArrayList;
import java.util.HashMap;
=======
import java.util.Locale;
import java.util.ArrayList;
>>>>>>> 8fd9018 (Implemented JSON and Punch Create functionality)
import java.time.temporal.ChronoUnit;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;

/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {
    private DAOUtility() {
        
    }
    public static String getPunchListAsJSON(ArrayList<Punch> punchList){
        JsonArray jsonArray = new JsonArray(); 
        
        for (Punch punch : punchList) {
            
            JsonObject jsonPunch = new JsonObject();
            
            jsonPunch.put("id", String.valueOf(punch.getId()));
            jsonPunch.put("terminalid", String.valueOf(punch.getTerminalid()));
            jsonPunch.put("badgeid", punch.getBadge().getId());
            jsonPunch.put("punchtype", punch.getPunchtype().toString());
            
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss", Locale.US);
            
            jsonPunch.put("originaltimestamp",
                    punch.getOriginaltimestamp().format(formatter).toUpperCase(Locale.US));
            jsonPunch.put("adjustedtimestamp",
                    punch.getAdjustedtimestamp().format(formatter).toUpperCase(Locale.US));
            jsonPunch.put("adjustmenttype", punch.getAdjustmenttype());
                    
            
            jsonArray.add(jsonPunch);
        }
        return Jsoner.serialize(jsonArray);
    }

}