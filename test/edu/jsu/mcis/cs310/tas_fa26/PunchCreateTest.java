package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.*;
import static org.junit.Assert.*;

public class PunchCreateTest {

    private DAOFactory daoFactory;
    private PunchDAO punchDAO;
    
    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");
        punchDAO = daoFactory.getPunchDAO();

    }

    @Test
    /**
     * Possibly deprecated, needs to be verified by developer
     */
    public void testAuthorizedPunch1() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        /* Create New Punch Object */
        
        Punch p1 = new Punch(103, badgeDAO.find("021890C0"), EventType.CLOCK_IN);

        /* Create Timestamp Objects */
        
        LocalDateTime ots, rts;

        /* Get Punch Properties */
        
        String badgeid = p1.getBadge().getId();
        ots = p1.getOriginaltimestamp();
        int terminalid = p1.getTerminalid();
        EventType punchtype = p1.getPunchtype();

        /* Insert Punch Into Database */
        
        int punchid = punchDAO.create(p1);

        /* Retrieve New Punch */
        
        Punch p2 = punchDAO.find(punchid);

        /* Compare Punches */
        
        assertEquals(badgeid, p2.getBadge().getId());

        rts = p2.getOriginaltimestamp();

        assertEquals(terminalid, p2.getTerminalid());
        assertEquals(punchtype, p2.getPunchtype());
        assertEquals(ots.format(dtf), rts.format(dtf));

    }
    
    @Test
    public void testAuthorizedPunch() {

        Badge badge = daoFactory.getBadgeDAO().find("021890C0");
        assertNotNull("Test badge must exist", badge);
        
        Punch punch = new Punch(103, badge, EventType.CLOCK_IN);
        int id = punchDAO.create(punch);
        
        assertTrue("Authorized punch should be inserted", id > 0);
        
        Punch saved = punchDAO.find(id);
        assertNotNull(saved);
        
        assertEquals(badge.getId(), saved.getBadge().getId());
        assertEquals(103, saved.getTerminalid());
        assertEquals(EventType.CLOCK_IN, saved.getPunchtype());
        assertEquals(
                punch.getOriginaltimestamp(),
                saved.getOriginaltimestamp());

    }
    
    @Test
    public void testAdministrativePunch() {
        
        Badge badge = daoFactory.getBadgeDAO().find("021890C0");
        assertNotNull(badge);
        
        Punch punch = new Punch(0, badge, EventType.CLOCK_IN);
        int id = punchDAO.create(punch);
        
        assertTrue("Adminstrative punch should be authorized", id > 0);
       
        Punch saved = punchDAO.find(id);
        assertNotNull(saved);
        
        assertEquals(0, saved.getTerminalid());
        assertEquals(badge.getId(), saved.getBadge().getId());
        
    }
    
    @Test
    public void testUnauthorizedTerminal() {
        
        Badge badge = daoFactory.getBadgeDAO().find("021890c0");
        assertNotNull(badge);
        
        Employee employee = daoFactory.getEmployeeDAO().find(badge);
        assertNotNull(employee);
        assertNotNull(employee.getDepartment());
        
        Integer correctTerminal =
                employee.getDepartment().getTerminalId();
        assertNotNull(correctTerminal);
        
        int incorrectTerminal =
                correctTerminal == 9999 ? 9998 : 9999;
        
        Punch punch = new Punch(
                incorrectTerminal, badge, EventType.CLOCK_IN);
        
        assertEquals(0, punchDAO.create(punch));
        
    }
    
    @Test
    public void testDifferentEmployeeAuthorized() {
        
        Badge badge = daoFactory.getBadgeDAO().find("F1EE0555");
        assertNotNull(badge);
        
        Employee employee = daoFactory.getEmployeeDAO().find(badge);
        assertNotNull(employee);
        assertNotNull(employee.getDepartment());
        
        assertEquals(
                Integer.valueOf(105),
                employee.getDepartment().getTerminalId());
        
        Punch punch = new Punch(105, badge, EventType.CLOCK_OUT);
        int id = punchDAO.create(punch);
        
        assertTrue(id > 0);
        
        Punch saved = punchDAO.find(id);
        assertNotNull(saved);
        
        assertEquals(badge.getId(), saved.getBadge().getId());
        assertEquals(105, saved.getTerminalid());
        assertEquals(EventType.CLOCK_OUT, saved.getPunchtype());
        
    }
    
    @Test
    public void testDifferentEmployeeUnauthorized() {
        
        Badge badge = daoFactory.getBadgeDAO().find("F1EE0555");
        assertNotNull(badge);
        
        Employee employee = daoFactory.getEmployeeDAO().find(badge);
        assertNotNull(employee);
        assertNotNull(employee.getDepartment());
        
        Integer correctTerminal =
                employee.getDepartment().getTerminalId();
        assertNotNull(correctTerminal);
        
        int incorrectTerminal =
                correctTerminal == 9999 ? 9998 : 9999;
        
        Punch punch = new Punch(
                incorrectTerminal, badge, EventType.CLOCK_OUT);
        
        assertEquals(0, punchDAO.create(punch));
        
    }
    
    @Test
    public void testNullPunch() {
        
        assertEquals(0, punchDAO.create(null));
        
    }

}
