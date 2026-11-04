package edu.jsu.mcis.cs310.tas_fa26;

public enum EventType {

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

}
