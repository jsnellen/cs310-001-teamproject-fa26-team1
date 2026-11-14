package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import edu.jsu.mcis.cs310.tas_fa26.dao.EmployeeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import org.junit.*;
import static org.junit.Assert.*;

public class Version2_ShiftScheduleTest {
    
    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }
    
    @Test
    public void test1TemporaryOverrideAllEmployees() {
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        
        /* Create Badge end Employee Objects */
        
        Badge b = badgeDAO.find("D2CC71D4");
        Employee e = employeeDAO.find(b);
        
        /* PART ONE */
        
        /* Get Shift Object for Pay Period Starting 08-26-2018 (regular Shift 1 schedule) */
        
        LocalDate ts = LocalDate.of(2018, Month.AUGUST, 26);
        LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        Shift s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #1 */
        
        ArrayList<Punch> p1 = punchDAO.list(b, begin, end);
        
        for (Punch p : p1) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 08-26-2018 Absenteeism */
        
        BigDecimal percentage = DAOUtility.calculateAbsenteeism(p1, s);
        Absenteeism a1 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#D2CC71D4 (Pay Period Starting 08-26-2018): -17.50%", a1.toString());
        
        /* PART TWO */
        
        /* Get Shift Object for Pay Period Starting 09-02-2018 (should include Labor Day (09-03) override) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 2);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #2 */
        
        ArrayList<Punch> p2 = punchDAO.list(b, begin, end);
        
        for (Punch p : p2) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-02-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p2, s);
        Absenteeism a2 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#D2CC71D4 (Pay Period Starting 09-02-2018): -29.69%", a2.toString());
        
        /* PART THREE */
        
        /* Get Shift Object for Pay Period Starting 09-09-2018 (regular Shift 1 schedule) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 9);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #3 */
        
        ArrayList<Punch> p3 = punchDAO.list(b, begin, end);
        
        for (Punch p : p3) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-09-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p3, s);
        Absenteeism a3 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#D2CC71D4 (Pay Period Starting 09-09-2018): -4.38%", a3.toString());
        
    }
    
    @Test
    public void test2TemporaryOverrideIndividualEmployee() {
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        
        /* Create Badge end Employee Objects */
        
        Badge b = badgeDAO.find("0FFA272B");
        Employee e = employeeDAO.find(b);
        
        /* PART ONE */
        
        /* Get Shift Object for Pay Period Starting 09-02-2018 (should include Labor Day (09-03) override) */
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 2);
        LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        Shift s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #1 */
        
        ArrayList<Punch> p1 = punchDAO.list(b, begin, end);
        
        for (Punch p : p1) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-02-2018 Absenteeism */
        
        BigDecimal percentage = DAOUtility.calculateAbsenteeism(p1, s);
        Absenteeism a1 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#0FFA272B (Pay Period Starting 09-02-2018): 28.13%", a1.toString());
        
        /* PART TWO */
        
        /* Get Shift Object for Pay Period Starting 09-09-2018 (should include temporary "Wednesday Off" override) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 9);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #2 */
        
        ArrayList<Punch> p2 = punchDAO.list(b, begin, end);
        
        for (Punch p : p2) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-09-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p2, s);
        Absenteeism a2 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#0FFA272B (Pay Period Starting 09-09-2018): -0.78%", a2.toString());
        
        /* PART THREE */
        
        /* Get Shift Object for Pay Period Starting 09-09-2018 (should NOT include temporary "Wednesday Off" override) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 9);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        Badge b2 = badgeDAO.find("76B87761");
        Employee e2 = employeeDAO.find(b2);
        
        s = shiftDAO.find(b2, ts);
        
        /* Retrieve Punch List #3 */
        
        ArrayList<Punch> p3 = punchDAO.list(b2, begin, end);
        
        for (Punch p : p3) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-09-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p3, s);
        Absenteeism a3 = new Absenteeism(e2, ts, percentage);
        
        assertEquals("#76B87761 (Pay Period Starting 09-09-2018): 15.00%", a3.toString());
        
        /* PART FOUR */
        
        /* Get Shift Object for Pay Period Starting 09-16-2018 (regular Shift 1 schedule) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 16);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #4 */
        
        ArrayList<Punch> p4 = punchDAO.list(b, begin, end);
        
        for (Punch p : p4) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-16-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p4, s);
        Absenteeism a4 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#0FFA272B (Pay Period Starting 09-16-2018): 55.00%", a4.toString());
        
    }
    
    @Test
    public void test3RecurringOverrideIndividualEmployee() {
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        
        /* Create Badge end Employee Objects */
        
        Badge b = badgeDAO.find("3282F212");
        Employee e = employeeDAO.find(b);
        
        /* PART ONE */
        
        /* Get Shift Object for Pay Period Starting 09-09-2018 (regular Shift 1 schedule) */
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 9);
        LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        Shift s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #1 */
        
        ArrayList<Punch> p1 = punchDAO.list(b, begin, end);
        
        for (Punch p : p1) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-09-2018 Absenteeism */
        
        BigDecimal percentage = DAOUtility.calculateAbsenteeism(p1, s);
        Absenteeism a1 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#3282F212 (Pay Period Starting 09-09-2018): -23.75%", a1.toString());
        
        /* PART TWO */
        
        /* Get Shift Object for Pay Period Starting 09-16-2018 (should include "Leave Early on Friday" override) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 16);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #2 */
        
        ArrayList<Punch> p2 = punchDAO.list(b, begin, end);
        
        for (Punch p : p2) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-16-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p2, s);
        Absenteeism a2 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#3282F212 (Pay Period Starting 09-16-2018): -43.59%", a2.toString());
        
        /* PART THREE */
        
        /* Get Shift Object for Pay Period Starting 09-23-2018 (should include "Leave Early on Friday" override) */
        
        ts = LocalDate.of(2018, Month.SEPTEMBER, 23);
        begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        s = shiftDAO.find(b, ts);
        
        /* Retrieve Punch List #3 */
        
        ArrayList<Punch> p3 = punchDAO.list(b, begin, end);
        
        for (Punch p : p3) {
            p.adjust(s);
        }
        
        /* Calculate Pay Period 09-23-2018 Absenteeism */
        
        percentage = DAOUtility.calculateAbsenteeism(p3, s);
        Absenteeism a3 = new Absenteeism(e, ts, percentage);
        
        assertEquals("#3282F212 (Pay Period Starting 09-23-2018): -41.03%", a3.toString());
        
    }
    
    @Test
    public void test4IndividualOverrideIsolation() {
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        
        // Employee with the temporary Wednesday Off override
        Badge b1 = badgeDAO.find("0FFA272B");
        
        // Employee without that indivdual override
        Badge b2 = badgeDAO.find("76B87761");
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 9);
        
        Shift s1 = shiftDAO.find(b1, ts);
        Shift s2 = shiftDAO.find(b2, ts);
        
        // Wednesday should be a day off for employee 1
        DailySchedule wednesday1 =
                s1.getDailySchedule(DayOfWeek.WEDNESDAY);
        
        assertEquals(
                wednesday1.getShiftStart(),
                wednesday1.getShiftStop()
        );
        
        // Wednesday should remain a regular workday for employee 2
        DailySchedule wednesday2 =
                s2.getDailySchedule(DayOfWeek.WEDNESDAY);
        
        assertFalse(
                wednesday2.getShiftStart().equals(
                wednesday2.getShiftStop()
                )
        );
        
    }
    
    @Test
    public void test5RecurringOverrideAcrossPayPeriods() {
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        
        Badge b = badgeDAO.find("3282F212");
        
        // Retrieve the employee's default shift
        Shift defaultShift = shiftDAO.find(b);
        
        // Pay period starting September 16
        LocalDate firstDate =
                LocalDate.of(2018, Month.SEPTEMBER, 16);
        
        Shift firstShift = shiftDAO.find(b, firstDate);
        
        // Pay period starting September 23
        LocalDate secondDate =
                LocalDate.of(2018, Month.SEPTEMBER, 23);
        
        Shift secondShift = shiftDAO.find(b, secondDate);
        
        // Retrieve Friday schedules
        DailySchedule defaultFriday =
                defaultShift.getDailySchedule(DayOfWeek.FRIDAY);
        
        DailySchedule firstFriday =
                firstShift.getDailySchedule(DayOfWeek.FRIDAY);
        
        DailySchedule secondFriday =
                secondShift.getDailySchedule(DayOfWeek.FRIDAY);
        
        // The recurring override should change Friday's schedule
        assertFalse(
                defaultFriday.getShiftStop().equals(
                firstFriday.getShiftStop()
                )
        );
        
        // The recurring override should still apply in the next pay period
        assertFalse(
                defaultFriday.getShiftStop().equals(
                secondFriday.getShiftStop()
                )
        );
        
        assertEquals(
                firstFriday.getShiftStart(),
                secondFriday.getShiftStart()
        );
        
        assertEquals(
                firstFriday.getShiftStop(),
                secondFriday.getShiftStop()
        );
        
        assertEquals(
                LocalTime.of(14, 30),
                firstFriday.getShiftStop()
        );
        
    }
    
}