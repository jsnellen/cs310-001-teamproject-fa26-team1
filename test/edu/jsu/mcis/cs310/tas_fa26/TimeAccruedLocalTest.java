/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TimeAccruedLocalTest {

    @Test
    public void testNormalEightHourShift() {

        HashMap<String, String> values = new HashMap<>();
        values.put("id", "1");
        values.put("description", "Day Shift");
        values.put("shiftstart", "08:00:00");
        values.put("shiftstop", "16:00:00");
        values.put("roundinterval", "15");
        values.put("graceperiod", "5");
        values.put("dockpenalty", "15");
        values.put("lunchstart", "12:00:00");
        values.put("lunchstop", "12:30:00");
        values.put("lunchthreshold", "360");

        Shift shift = new Shift(values);
        Badge badge = new Badge("28DC3FB8", "Test Employee");

        Punch clockIn = new Punch(
            1, 1, badge,
            LocalDateTime.of(2018, 9, 7, 8, 0),
            EventType.CLOCK_IN
        );

        Punch clockOut = new Punch(
            2, 1, badge,
            LocalDateTime.of(2018, 9, 7, 16, 0),
            EventType.CLOCK_OUT
        );

        clockIn.adjust(shift);
        clockOut.adjust(shift);

        ArrayList<Punch> punches = new ArrayList<>();
        punches.add(clockIn);
        punches.add(clockOut);

        int result = DAOUtility.calculateTotalMinutes(punches, shift);

        assertEquals(450, result);
    }
    
    @Test
        public void testShiftWithRecordedLunch() {

            HashMap<String, String> values = new HashMap<>();
            values.put("id", "1");
            values.put("description", "Day Shift");
            values.put("shiftstart", "08:00:00");
            values.put("shiftstop", "16:00:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);
            Badge badge = new Badge("28DC3FB8", "Test Employee");

            Punch clockIn = new Punch(
                1, 1, badge,
                LocalDateTime.of(2018, 9, 7, 8, 0),
                EventType.CLOCK_IN
            );

            Punch lunchOut = new Punch(
                2, 1, badge,
                LocalDateTime.of(2018, 9, 7, 12, 0),
                EventType.CLOCK_OUT
            );

            Punch lunchIn = new Punch(
                3, 1, badge,
                LocalDateTime.of(2018, 9, 7, 12, 30),
                EventType.CLOCK_IN
            );

            Punch clockOut = new Punch(
                4, 1, badge,
                LocalDateTime.of(2018, 9, 7, 16, 0),
                EventType.CLOCK_OUT
            );

            clockIn.adjust(shift);
            lunchOut.adjust(shift);
            lunchIn.adjust(shift);
            clockOut.adjust(shift);

            ArrayList<Punch> punches = new ArrayList<>();
            punches.add(clockIn);
            punches.add(lunchOut);
            punches.add(lunchIn);
            punches.add(clockOut);

            int result = DAOUtility.calculateTotalMinutes(punches, shift);

            assertEquals(450, result);
    }
    
    @Test
        public void testShortShiftWithoutLunchDeduction() {

            HashMap<String, String> values = new HashMap<>();
            values.put("id", "1");
            values.put("description", "Day Shift");
            values.put("shiftstart", "08:00:00");
            values.put("shiftstop", "16:00:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);
            Badge badge = new Badge("28DC3FB8", "Test Employee");

            Punch clockIn = new Punch(
                1, 1, badge,
                LocalDateTime.of(2018, 9, 7, 8, 0),
                EventType.CLOCK_IN
            );

            Punch clockOut = new Punch(
                2, 1, badge,
                LocalDateTime.of(2018, 9, 7, 12, 0),
                EventType.CLOCK_OUT
            );

            clockIn.adjust(shift);
            clockOut.adjust(shift);

            ArrayList<Punch> punches = new ArrayList<>();
            punches.add(clockIn);
            punches.add(clockOut);

            int result = DAOUtility.calculateTotalMinutes(punches, shift);

            assertEquals(240, result);
    }
    
    @Test
        public void testMultipleClockInClockOutPairs() {

            HashMap<String, String> values = new HashMap<>();
            values.put("id", "1");
            values.put("description", "Day Shift");
            values.put("shiftstart", "08:00:00");
            values.put("shiftstop", "16:00:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);
            Badge badge = new Badge("28DC3FB8", "Test Employee");

            Punch firstClockIn = new Punch(
                1, 1, badge,
                LocalDateTime.of(2018, 9, 7, 8, 0),
                EventType.CLOCK_IN
            );

            Punch firstClockOut = new Punch(
                2, 1, badge,
                LocalDateTime.of(2018, 9, 7, 10, 0),
                EventType.CLOCK_OUT
            );

            Punch secondClockIn = new Punch(
                3, 1, badge,
                LocalDateTime.of(2018, 9, 7, 10, 30),
                EventType.CLOCK_IN
            );

            Punch secondClockOut = new Punch(
                4, 1, badge,
                LocalDateTime.of(2018, 9, 7, 12, 30),
                EventType.CLOCK_OUT
            );

            firstClockIn.adjust(shift);
            firstClockOut.adjust(shift);
            secondClockIn.adjust(shift);
            secondClockOut.adjust(shift);

            ArrayList<Punch> punches = new ArrayList<>();
            punches.add(firstClockIn);
            punches.add(firstClockOut);
            punches.add(secondClockIn);
            punches.add(secondClockOut);

            int result = DAOUtility.calculateTotalMinutes(punches, shift);

            assertEquals(240, result);
    }
    
    @Test
        public void testTimeOutWithoutClockOut() {

            HashMap<String, String> values = new HashMap<>();
            values.put("id", "1");
            values.put("description", "Day Shift");
            values.put("shiftstart", "08:00:00");
            values.put("shiftstop", "16:00:00");
            values.put("roundinterval", "15");
            values.put("graceperiod", "5");
            values.put("dockpenalty", "15");
            values.put("lunchstart", "12:00:00");
            values.put("lunchstop", "12:30:00");
            values.put("lunchthreshold", "360");

            Shift shift = new Shift(values);
            Badge badge = new Badge("28DC3FB8", "Test Employee");

            Punch clockIn = new Punch(
                1, 1, badge,
                LocalDateTime.of(2018, 9, 7, 8, 0),
                EventType.CLOCK_IN
            );

            Punch timeOut = new Punch(
                2, 1, badge,
                LocalDateTime.of(2018, 9, 7, 10, 0),
                EventType.TIME_OUT
            );

            clockIn.adjust(shift);
            timeOut.adjust(shift);

            ArrayList<Punch> punches = new ArrayList<>();
            punches.add(clockIn);
            punches.add(timeOut);

            int result = DAOUtility.calculateTotalMinutes(punches, shift);

            assertEquals(0, result);
    }

    @Test
        public void testEmptyPunchList() {

            ArrayList<Punch> punches = new ArrayList<>();

            int result = DAOUtility.calculateTotalMinutes(punches, null);

            assertEquals(0, result);
    }

}
