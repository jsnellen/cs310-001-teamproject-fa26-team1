
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;


/**
 *
 * @author dmiddlebrooks@stu.jsu.edu, odjac
 */
public class PunchDAO {
    
    private static final String QUERY_CREATE =
            "INSERT INTO event (terminalid, badgeid, timestamp, eventtypeid) " +
            "VALUES (?, ?, ?, ?)";
    
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";
    
    private static final String QUERY_LIST =
        "SELECT * FROM event WHERE badgeid = ? AND DATE(timestamp) = ?";


    private final DAOFactory daoFactory;

    public PunchDAO(DAOFactory daoFactory) {
        
        this.daoFactory = daoFactory;
        
    }
    
    public int create(Punch punch){
        
        if (punch == null
                || punch.getBadge() == null
                || punch.getPunchtype() == null
                || punch.getOriginaltimestamp() == null) {
            
            return 0;
            
        }
        
        if (punch.getTerminalid() != 0) {
            
            Employee employee;
            
            try {
                
                employee =
                        daoFactory.getEmployeeDAO().find(punch.getBadge());
                
            }
            
            catch (DAOException e) {
                
                return 0;
                
            }
            
            if (employee == null
                    || employee.getDepartment() == null
                    || employee.getDepartment().getTerminalId() == null
                    || punch.getTerminalid()
                    != employee.getDepartment().getTerminalId()) {
                
                return 0;
                
            }
            
        }

        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn == null || conn.isClosed()) {
                
                return 0;
                
            }
            
            try (PreparedStatement ps = conn.prepareStatement(
                    QUERY_CREATE, Statement.RETURN_GENERATED_KEYS)) {
                
                ps.setInt(1, punch.getTerminalid());
                ps.setString(2, punch.getBadge().getId());
                ps.setTimestamp(3,
                        Timestamp.valueOf(punch.getOriginaltimestamp()));
                
                ps.setInt(4, eventTypeToId(punch.getPunchtype()));
                
                int rowsInserted = ps.executeUpdate();
                
                if (rowsInserted != 1) {
                    
                    return 0;
                    
                }
                
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                    
                }
                
            }
            
        } catch (SQLException e) {
            
            return 0;
            
        }
        
        return 0;
        
    }
    
    private int eventTypeToId(EventType type) {
        
        switch (type) {
            case CLOCK_OUT:
                return 0;
            case CLOCK_IN:
                return 1;
            case TIME_OUT:
                return 2;
            default:
                throw new IllegalArgumentException(
                    "Unsupported event type");
        }
        
    }
    
      public Punch find(int id) {

        Punch punch = null;

        try {
            
            Connection conn = daoFactory.getConnection();
            
            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_FIND)) {
                
                ps.setInt(1, id);
                
                try (ResultSet rs = ps.executeQuery()) {
                    
                    if (rs.next()) {
                        
                        int terminalid = rs.getInt("terminalid");
                        String badgeid = rs.getString("badgeid");
                        
                        LocalDateTime timestamp =
                                rs.getTimestamp("timestamp")
                                        .toLocalDateTime();
                        
                        int eventtypeid = rs.getInt("eventtypeid");
                        
                        Badge badge =
                                daoFactory.getBadgeDAO().find(badgeid);
                        
                        EventType punchtype =
                                EventType.eventtypetoInt(eventtypeid);
                        
                        punch = new Punch(
                                id, 
                                terminalid,
                                badge,
                                timestamp,
                                punchtype);
                        
                    }
                    
                }
                
            }
                
        } catch (SQLException e) {
            
            throw new DAOException(e.getMessage());
            
        }
            
        return punch;
        
    }
      
        public ArrayList<Punch> list(Badge badgeparam, LocalDate ts) {

        Punch punch = null;
        ArrayList<Punch> punchlist = new ArrayList<>();

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_LIST);
                ps.setString(1, badgeparam.getId());
                ps.setDate(2, java.sql.Date.valueOf(ts));

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        int terminalid = rs.getInt("terminalid");
                        int id = rs.getInt("id");
                        String badge = rs.getString("badgeid");
                        Badge badgegetter = new Badge(badge, null);
                        EventType eventtypeid = EventType.eventtypetoInt(rs.getInt("eventtypeid"));
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        LocalDateTime originaltimestamp = timestamp.toLocalDateTime();
                        
                        
                        
                        punch = new Punch(id, terminalid, badgegetter, originaltimestamp, eventtypeid);
                        punchlist.add(punch);
                        

                    }

                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return punchlist;

    }

        
}


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.time.LocalDateTime;

/**
 *
 * @author odjac
 */
public class PunchDAO {
    private static final String QUERY_CREATE =
            "INSERT INTO event (terminalid, badgeid, timestamp, eventtypeid) " +
            "VALUES (?, ?, ?, ?)";
    
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";

    private final DAOFactory factory;

    public PunchDAO(DAOFactory factory) {
        this.factory = factory;
    }
    
    public int create(Punch punch){
        int punchId = 0;
        
        Connection conn = factory.getConnection();
        
        try {
            PreparedStatement ps = conn.prepareStatement(
                QUERY_CREATE, Statement.RETURN_GENERATED_KEYS
            );

            ps.setInt(1, punch.getTerminalid());
            ps.setString(2, punch.getBadge().getId());
            ps.setTimestamp(3,
                java.sql.Timestamp.valueOf(punch.getOriginaltimestamp()));
            ps.setInt(4, punch.getPunchtype().ordinal());
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()){
                if (rs.next()){
                    punchId = rs.getInt(1);
                }
            }
            
            ps.close();


        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return punchId;

    }
      public Punch find(int id) {

        Punch punch = null;

        Connection conn = factory.getConnection();

        try {
            PreparedStatement ps = conn.prepareStatement(QUERY_FIND);

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int terminalid = rs.getInt("terminalid");
                String badgeid = rs.getString("badgeid");

                LocalDateTime timestamp =
                    rs.getTimestamp("timestamp").toLocalDateTime();

                int eventtypeid = rs.getInt("eventtypeid");

                Badge badge = factory.getBadgeDAO().find(badgeid);

                EventType punchtype = EventType.values()[eventtypeid];

                punch = new Punch(id, terminalid, badge, timestamp, punchtype);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return punch;
    }

}  



