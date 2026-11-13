package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import edu.jsu.mcis.cs310.tas_fa26.dao.EmployeeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import com.github.cliftonlabs.json_simple.*;
import org.junit.*;
import static org.junit.Assert.*;

public class JSONTest2 {
    
    private DAOFactory daoFactory;
    
    @Before
    public void setup() {
        
        daoFactory = new DAOFactory("tas.jdbc");
        
    }
    
    @Test
    public void testJSONShift1Weekday() {
        
        try {
            
            EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
            PunchDAO punchDAO = daoFactory.getPunchDAO();
            
            /* Expected JSON Data */
            String expectedJSON = "{\"absenteeism\":\"2.50%\",\"totalminutes\":2340,\"punchlist\":[{\"originaltimestamp\":\"TUE 09/04/2018 06:48:31\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"TUE 09/04/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"3279\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"TUE 09/04/2018 12:02:42\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"TUE 09/04/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\",\"terminalid\":\"104\",\"id\":\"3333\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"WED 09/05/2018 06:46:48\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"WED 09/05/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"3395\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"WED 09/05/2018 12:02:26\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"WED 09/05/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\",\"terminalid\":\"104\",\"id\":\"3461\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"WED 09/05/2018 12:26:35\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"WED 09/05/2018 12:30:00\",\"adjustmenttype\":\"Lunch Stop\",\"terminalid\":\"104\",\"id\":\"3462\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"WED 09/05/2018 17:33:44\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"WED 09/05/2018 17:30:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"3498\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"THU 09/06/2018 06:46:06\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"THU 09/06/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"3523\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"THU 09/06/2018 12:03:34\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"THU 09/06/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\",\"terminalid\":\"104\",\"id\":\"3569\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"THU 09/06/2018 12:27:34\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"THU 09/06/2018 12:30:00\",\"adjustmenttype\":\"Lunch Stop\",\"terminalid\":\"104\",\"id\":\"3570\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"THU 09/06/2018 17:33:21\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"THU 09/06/2018 17:30:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"3597\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"FRI 09/07/2018 06:50:35\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"FRI 09/07/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"3634\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"FRI 09/07/2018 12:03:54\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"FRI 09/07/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\",\"terminalid\":\"104\",\"id\":\"3687\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"FRI 09/07/2018 12:23:41\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"FRI 09/07/2018 12:30:00\",\"adjustmenttype\":\"Lunch Stop\",\"terminalid\":\"104\",\"id\":\"3688\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"FRI 09/07/2018 15:34:13\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"FRI 09/07/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"104\",\"id\":\"3716\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"SAT 09/08/2018 05:55:36\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"SAT 09/08/2018 06:00:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"3756\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"SAT 09/08/2018 12:03:37\",\"badgeid\":\"28DC3FB8\",\"adjustedtimestamp\":\"SAT 09/08/2018 12:00:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"3839\",\"punchtype\":\"CLOCK OUT\"}]}";
            JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));
            
            /* Get Punch */
            Punch p = punchDAO.find(3634);
            Employee e = employeeDAO.find(p.getBadge());
            Shift s = e.getShift();
            Badge b = e.getBadge();

            /* Get Pay Period Punch List */
            LocalDate ts = p.getOriginaltimestamp().toLocalDate();
            LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
            
            ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);

            /* Adjust Punch List */
            for (Punch punch : punchlist) {
                
                punch.adjust(s);
                
            }
            
            /* JSON Conversion */
            String actualJSON = DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, s);
            
            JsonObject actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
            /* Compare to Expected JSON */
            assertEquals(expected, actual);
            
        }
        catch (Exception e) {
            fail("Test failed: " + e.getMessage());
        }
        
    }
    
    @Test
    public void testJSONShift1Weekend() {
        
        try {
            
            EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
            PunchDAO punchDAO = daoFactory.getPunchDAO();
            
            /* Expected JSON Data */
            String expectedJSON = "{\"absenteeism\":\"-20.00%\",\"totalminutes\":2880,\"punchlist\":[{\"originaltimestamp\":\"MON 08/06/2018 06:54:17\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"MON 08/06/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"105\",\"id\":\"508\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"MON 08/06/2018 15:32:18\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"MON 08/06/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"105\",\"id\":\"565\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"TUE 08/07/2018 06:54:42\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"TUE 08/07/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"105\",\"id\":\"619\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"TUE 08/07/2018 16:32:47\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"TUE 08/07/2018 16:30:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"105\",\"id\":\"702\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"WED 08/08/2018 06:54:30\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"WED 08/08/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"105\",\"id\":\"739\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"WED 08/08/2018 16:32:41\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"WED 08/08/2018 16:30:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"105\",\"id\":\"814\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"THU 08/09/2018 06:53:58\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"THU 08/09/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"105\",\"id\":\"851\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"THU 08/09/2018 15:33:16\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"THU 08/09/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"105\",\"id\":\"927\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"FRI 08/10/2018 06:54:25\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"FRI 08/10/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"105\",\"id\":\"975\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"FRI 08/10/2018 15:35:35\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"FRI 08/10/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"105\",\"id\":\"1074\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"SAT 08/11/2018 05:54:58\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"SAT 08/11/2018 06:00:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"105\",\"id\":\"1087\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"SAT 08/11/2018 12:04:02\",\"badgeid\":\"F1EE0555\",\"adjustedtimestamp\":\"SAT 08/11/2018 12:00:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"105\",\"id\":\"1162\",\"punchtype\":\"CLOCK OUT\"}]}";
            JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));
            
            /* Get Punch */
            Punch p = punchDAO.find(1087);
            Employee e = employeeDAO.find(p.getBadge());
            Shift s = e.getShift();
            Badge b = e.getBadge();
            
            /* Get Pay Period Punch List */
            LocalDate ts = p.getOriginaltimestamp().toLocalDate();
            LocalDate begin =
            ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
            
            ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);
            
            /* Adjust Punch List */
            for (Punch punch : punchlist) {
                
                punch.adjust(s);
                
            }
            
            /* JSON Conversion */
            String actualJSON = DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, s);
            
            JsonObject actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
            /* Compare to Expected JSON */
            assertEquals(expected, actual);
            
        }
        catch (Exception e) {
            fail("Test failed: " + e.getMessage());
        }
        
    }
    
    @Test
    public void testJSONShift2Weekend() {
        
        try {
            
            EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
            PunchDAO punchDAO = daoFactory.getPunchDAO();
            
            /* Expected JSON Data */
            String expectedJSON = "{\"absenteeism\":\"-28.75%\",\"totalminutes\":3090,\"punchlist\":[{\"originaltimestamp\":\"MON 09/17/2018 11:30:37\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"MON 09/17/2018 11:30:00\",\"adjustmenttype\":\"None\",\"terminalid\":\"104\",\"id\":\"4809\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"MON 09/17/2018 20:32:06\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"MON 09/17/2018 20:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"104\",\"id\":\"4880\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"TUE 09/18/2018 11:59:33\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"TUE 09/18/2018 12:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"4943\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"TUE 09/18/2018 21:30:27\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"TUE 09/18/2018 21:30:00\",\"adjustmenttype\":\"None\",\"terminalid\":\"104\",\"id\":\"5004\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"WED 09/19/2018 12:07:51\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"WED 09/19/2018 12:15:00\",\"adjustmenttype\":\"Shift Dock\",\"terminalid\":\"104\",\"id\":\"5091\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"WED 09/19/2018 22:31:05\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"WED 09/19/2018 22:30:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"5162\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"THU 09/20/2018 11:57:30\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"THU 09/20/2018 12:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"5228\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"THU 09/20/2018 22:30:31\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"THU 09/20/2018 22:30:00\",\"adjustmenttype\":\"None\",\"terminalid\":\"104\",\"id\":\"5307\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"FRI 09/21/2018 11:52:08\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"FRI 09/21/2018 12:00:00\",\"adjustmenttype\":\"Shift Start\",\"terminalid\":\"104\",\"id\":\"5383\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"FRI 09/21/2018 20:30:51\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"FRI 09/21/2018 20:30:00\",\"adjustmenttype\":\"Shift Stop\",\"terminalid\":\"104\",\"id\":\"5455\",\"punchtype\":\"CLOCK OUT\"},{\"originaltimestamp\":\"SAT 09/22/2018 05:49:00\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"SAT 09/22/2018 05:45:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"5463\",\"punchtype\":\"CLOCK IN\"},{\"originaltimestamp\":\"SAT 09/22/2018 12:04:15\",\"badgeid\":\"08D01475\",\"adjustedtimestamp\":\"SAT 09/22/2018 12:00:00\",\"adjustmenttype\":\"Interval Round\",\"terminalid\":\"104\",\"id\":\"5541\",\"punchtype\":\"CLOCK OUT\"}]}";
            JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));
            
            /* Get Punch */
            Punch p = punchDAO.find(4943);
            Employee e = employeeDAO.find(p.getBadge());
            Shift s = e.getShift();
            Badge b = e.getBadge();
            
            /* Get Pay Period Punch List */
            LocalDate ts = p.getOriginaltimestamp().toLocalDate();
            LocalDate begin =
            ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
            
            ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);

            /* Adjust Punch List */
            for (Punch punch : punchlist) {
                
                punch.adjust(s);

            }
            
            /* JSON Conversion */
            String actualJSON = DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, s);

            JsonObject actual = (JsonObject)Jsoner.deserialize(actualJSON);

            /* Compare to Expected JSON */
            assertEquals(expected, actual);
        }
        catch (Exception e) {
            fail("Test failed: " + e.getMessage());
        }
        
    }
    
    @Test
    public void testJSONShift2Weekday() throws Exception {
        
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        
        Punch p = punchDAO.find(4809);
        
        Employee e = employeeDAO.find(p.getBadge());
        Shift s = e.getShift();
        Badge b = e.getBadge();
        
        LocalDate ts = p.getOriginaltimestamp().toLocalDate();
        
        LocalDate begin = ts.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        
        LocalDate end = begin.with(
                TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);
        
        for (Punch punch : punchlist) {
            
            punch.adjust(s);
            
        }
        
        String actualJSON = DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, s);
        
        JsonObject actual = (JsonObject) Jsoner.deserialize(actualJSON);
        
        assertNotNull(actual);
        assertTrue(actual.containsKey("punchlist"));
        assertTrue(actual.containsKey("totalminutes"));
        assertTrue(actual.containsKey("absenteeism"));
        
        assertTrue(actual.get("totalminutes") instanceof Number);
        assertTrue(actual.get("absenteeism") instanceof String);
        
        JsonArray punches = (JsonArray) actual.get("punchlist");
        
        assertFalse(punches.isEmpty());
        
        JsonObject firstPunch = (JsonObject) punches.get(0);
        
        assertTrue(firstPunch.containsKey("id"));
        assertTrue(firstPunch.containsKey("badgeid"));
        assertTrue(firstPunch.containsKey("terminalid"));
        assertTrue(firstPunch.containsKey("punchtype"));
        assertTrue(firstPunch.containsKey("adjustmenttype"));
        assertTrue(firstPunch.containsKey("originaltimestamp"));
        assertTrue(firstPunch.containsKey("adjustedtimestamp"));
        
    }
    
    @Test
    public void testJSONDifferentEmployee() throws Exception {
        
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        
        Punch p = punchDAO.find(3634);
        
        Employee e = employeeDAO.find(p.getBadge());
        Shift s = e.getShift();
        Badge b = e.getBadge();
        
        LocalDate ts = p.getOriginaltimestamp().toLocalDate();
        
        LocalDate begin = ts.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        
        LocalDate end = begin.with(
                TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);
        
        for (Punch punch : punchlist) {
            
            punch.adjust(s);
            
        }
        
        String actualJSON = DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, s);
        
        JsonObject actual = (JsonObject) Jsoner.deserialize(actualJSON);
        
        assertNotNull(actual);
        
        JsonArray punches = (JsonArray) actual.get("punchlist");
        
        assertFalse(punches.isEmpty());
        
        for (Object obj : punches) {
            
            JsonObject punch = (JsonObject) obj;
            
            assertEquals(String.valueOf(b.getId()), punch.get("badgeid"));
            
            assertTrue(actual.get("totalminutes") instanceof Number);
            assertTrue(actual.get("absenteeism") instanceof String);
            
            String absenteeism = (String) actual.get("absenteeism");
            
            assertTrue(absenteeism.matches("-?\\d+\\.\\d{2}%"));
            
        }
        
    }
    
    @Test
    public void testJSONEmptyPunchList() throws Exception {

        // Create an empty list of punches
        ArrayList<Punch> punchlist = new ArrayList<>();

        // Retrieve a valid shift
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        Shift shift = shiftDAO.find(1);

        // Generate JSON for the empty punch list
        String actualJSON =
                DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, shift);

        // Convert the JSON string into an object
        JsonObject actual =
                (JsonObject) Jsoner.deserialize(actualJSON);

        // Verify the total accrued minutes
        assertEquals(0, ((Number) actual.get("totalminutes")).intValue());

        // Verify that the punch list is empty
        JsonArray punches = (JsonArray) actual.get("punchlist");
        assertTrue(punches.isEmpty());
        
    }

    @Test
    public void testJSONUnmatchedClockIn() throws Exception {

        // Retrieve a valid punch and its shift
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();

        Punch p = punchDAO.find(3634);
        assertEquals(EventType.CLOCK_IN, p.getPunchtype());

        Employee employee = employeeDAO.find(p.getBadge());
        Shift shift = employee.getShift();

        // Create a list with only one punch
        ArrayList<Punch> punchlist = new ArrayList<>();
        punchlist.add(p);

        // Adjust the punch using its shift rules
        p.adjust(shift);

        // Generate JSON
        String actualJSON =
                DAOUtility.getPunchListPlusTotalsAsJSON(punchlist, shift);

        // Deserialize the JSON
        JsonObject actual =
                (JsonObject) Jsoner.deserialize(actualJSON);

        // Verify that an unmatched punch earns no minutes
        assertEquals(0, ((Number) actual.get("totalminutes")).intValue());

        // Verify the punch is still included in the JSON
        JsonArray punches = (JsonArray) actual.get("punchlist");
        assertEquals(1, punches.size());
        
    }

}