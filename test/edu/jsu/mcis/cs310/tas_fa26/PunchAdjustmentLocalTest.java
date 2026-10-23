/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class PunchAdjustmentLocalTest {

    @Test
    public void testOriginalPunchFormatting() {

        Badge badge = new Badge("28DC3FB8", "Test Employee");

        LocalDateTime timestamp = LocalDateTime.of(
                2018, 9, 7, 6, 50, 35
        );

        Punch punch = new Punch(
                1, 1, badge, timestamp, EventType.CLOCK_IN
        );

        String expected =
                "#28DC3FB8 CLOCK IN: FRI 09/07/2018 06:50:35";

        assertEquals(expected, punch.printOriginal());
    }
    @Test
    public void testShiftStartAdjustment() {

        Map<String, String> values = new HashMap<>();

        values.put("id", "1");
        values.put("description", "Test Shift");
        values.put("shiftstart", "07:00:00");
        values.put("shiftstop", "15:30:00");
        values.put("roundinterval", "15");
        values.put("graceperiod", "5");
        values.put("dockpenalty", "15");
        values.put("lunchstart", "12:00:00");
        values.put("lunchstop", "12:30:00");
        values.put("lunchthreshold", "360");

        Shift shift = new Shift(values);

        Badge badge = new Badge("28DC3FB8", "Test Employee");

        LocalDateTime timestamp = LocalDateTime.of(
                2018, 9, 7, 6, 50, 35
        );

        Punch punch = new Punch(
                1, 1, badge, timestamp, EventType.CLOCK_IN
        );

        punch.adjust(shift);

        String expected =
                "#28DC3FB8 CLOCK IN: FRI 09/07/2018 07:00:00 (Shift Start)";

        assertEquals(expected, punch.printAdjusted());
    }
    @Test
        public void testWeekendIntervalRounding() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Saturday, September 8, 2018 at 5:49 AM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 8, 5, 49, 0);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_IN
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK IN: SAT 09/08/2018 05:45:00 (Interval Round)";

            assertEquals(expected, punch.printAdjusted());
        }
    @Test
        public void testLateArrivalDockPenalty() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 7:08:57 AM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 7, 8, 57);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_IN
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK IN: FRI 09/07/2018 07:15:00 (Shift Dock)";

            assertEquals(expected, punch.printAdjusted());
       }
    @Test
        public void testGracePeriodAdjustment() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 7:02:23 AM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 7, 2, 23);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_IN
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK IN: FRI 09/07/2018 07:00:00 (Shift Start)";

            assertEquals(expected, punch.printAdjusted());
    }
    @Test
        public void testLunchStartAdjustment() {

        Map<String, String> values = new HashMap<>();

        values.put("id", "1");
        values.put("description", "Test Shift");
        values.put("shiftstart", "07:00:00");
        values.put("shiftstop", "15:30:00");
        values.put("roundinterval", "15");
        values.put("graceperiod", "5");
        values.put("dockpenalty", "15");
        values.put("lunchstart", "12:00:00");
        values.put("lunchstop", "12:30:00");
        values.put("lunchthreshold", "360");

        Shift shift = new Shift(values);

        Badge badge = new Badge("28DC3FB8", "Test Employee");

        // Friday, September 7, 2018 at 12:03:54 PM
        LocalDateTime timestamp =
                LocalDateTime.of(2018, 9, 7, 12, 3, 54);

        Punch punch = new Punch(
                1, 1, badge, timestamp, EventType.CLOCK_OUT
        );

        punch.adjust(shift);

        String expected =
                "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 12:00:00 (Lunch Start)";

        assertEquals(expected, punch.printAdjusted());
    }
    
    @Test
        public void testLunchStopAdjustment() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 12:23:41 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 12, 23, 41);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_IN
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK IN: FRI 09/07/2018 12:30:00 (Lunch Stop)";

            assertEquals(expected, punch.printAdjusted());
    }
    
    @Test
        public void testShiftStopAdjustment() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 3:34:13 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 15, 34, 13);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 15:30:00 (Shift Stop)";

            assertEquals(expected, punch.printAdjusted());
    }
    
    @Test
        public void testEarlyClockOutShiftDock() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 3:15 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 15, 15, 0);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 15:15:00 (Shift Dock)";

            assertEquals(expected, punch.printAdjusted());
    }
    
    @Test
        public void testWeekdayIntervalRounding() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 3:07:52 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 15, 7, 52);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 15:15:00 (Interval Round)";

            assertEquals(expected, punch.printAdjusted());
    }

    @Test
        public void testNoAdjustmentNeeded() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "2");
            values.put("description", "Test Shift 2");
            values.put("shiftstart", "12:00:00");
            values.put("shiftstop", "21:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "16:00:00");
            values.put("lunchstop", "16:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 9:30:27 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 21, 30, 27);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 21:30:00 (None)";

            assertEquals(expected, punch.printAdjusted());
    }

    @Test
        public void testEarlyClockOutWithinGracePeriod() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 3:28 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 15, 28, 0);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 15:30:00 (Shift Stop)";

            assertEquals(expected, punch.printAdjusted());
    }

    @Test
        public void testLateClockOutWithinGracePeriod() {

            Map<String, String> values = new HashMap<>();

            values.put("id", "1");
            values.put("description", "Test Shift");
            values.put("shiftstart", "07:00:00");
            values.put("shiftstop", "15:30:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);

            Badge badge = new Badge("28DC3FB8", "Test Employee");

            // Friday, September 7, 2018 at 3:33 PM
            LocalDateTime timestamp =
                    LocalDateTime.of(2018, 9, 7, 15, 33, 0);

            Punch punch = new Punch(
                    1, 1, badge, timestamp, EventType.CLOCK_OUT
            );

            punch.adjust(shift);

            String expected =
                    "#28DC3FB8 CLOCK OUT: FRI 09/07/2018 15:30:00 (Shift Stop)";

            assertEquals(expected, punch.printAdjusted());
    }

}