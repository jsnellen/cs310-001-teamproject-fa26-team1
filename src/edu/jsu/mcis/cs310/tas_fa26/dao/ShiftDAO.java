package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.sql.Timestamp;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * <p></p>
 * 
 * @author john c.
 */
public class ShiftDAO {
    
    private static final String QUERY_FIND = 
            "SELECT s.id, s.description, "
            + "ds.shiftstart, ds.shiftstop, "
            + "ds.roundinterval, ds.graceperiod, "
            + "ds.dockpenalty, ds.lunchstart, "
            + "ds.lunchstop, ds.lunchthreshold "
            + "FROM shift s "
            + "JOIN dailyschedule ds "
            + "ON s.dailyscheduleid = ds.id "
            + "WHERE s.id = ?";
    
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";
    
    private static final String QUERY_OVERRIDES =
            "SELECT so.id, so.day, so.start, so.end, so.badgeid, "
            + "ds.shiftstart, ds.shiftstop, "
            + "ds.roundinterval, ds.graceperiod, "
            + "ds.dockpenalty, ds.lunchstart, "
            + "ds.lunchstop, ds.lunchthreshold "
            + "FROM scheduleoverride so "
            + "JOIN dailyschedule ds "
            + "ON so.dailyscheduleid = ds.id "
            + "WHERE (so.badgeid IS NULL OR so.badgeid = ?) "
            + "AND so.start <= ? "
            + "AND (so.end IS NULL OR so.end >= ?) "
            + "ORDER BY "
            + "(so.end IS NULL) DESC, "
            + "(so.badgeid IS NULL) DESC, "
            + "so.start ASC, so.id ASC";

    private final DAOFactory daoFactory;

    /**
     * 
     * @param daoFactory 
     */
    ShiftDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * 
     * @param id
     * @return 
     */
    public Shift find(int id) {
        
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    
                    Map<String, String> values = new HashMap<>();
                    
                    values.put("id", rs.getString("id"));
                    values.put("description", rs.getString("description"));
                    values.put("shiftstart", rs.getString("shiftstart"));
                    values.put("shiftstop", rs.getString("shiftstop"));
                    values.put("roundinterval", rs.getString("roundinterval"));
                    values.put("graceperiod", rs.getString("graceperiod"));
                    values.put("dockpenalty", rs.getString("dockpenalty"));
                    values.put("lunchstart", rs.getString("lunchstart"));
                    values.put("lunchstop", rs.getString("lunchstop"));
                    values.put("lunchthreshold", rs.getString("lunchthreshold"));
                    
                    shift = new Shift(values);
                    
                }
                
            }
            
        } catch (SQLException e) {
            
            throw new DAOException(e.getMessage());
            
        } finally  {
            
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
        
        return shift;
        
    }
    
    /**
     * 
     * @param badge
     * @return 
     */
    public Shift find(Badge badge) {
        
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement (QUERY_FIND_BY_BADGE);
                ps.setString(1, badge.getId());
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    
                    int shiftId = rs.getInt("shiftid");
                    
                    shift = find(shiftId);
                    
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
                    
                    throw new DAOException (e.getMessage());
                    
                }
                
            }
            
        }
        
        return shift;
        
    }
    
    /**
     * Finds an employee's shift for a specified date.
     * 
     * @param badge employee badge
     * @param date date within the requested pay period
     * @return employee shift with its default daily schedules
     */
    public Shift find(Badge badge, LocalDate date) {
        
        if (badge == null || date == null) {
            throw new IllegalArgumentException("Badge and date cannot be null");
        }
        
        Shift shift = find(badge);
        
        if (shift == null) {
            return null;
        }
        
        // Determine Sunday-Saturday pay period bounds
        LocalDate begin = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn != null && conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_OVERRIDES);
                
                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(end.atTime(23, 59, 59)));
                ps.setTimestamp(3, Timestamp.valueOf(begin.atStartOfDay()));
                
                rs = ps.executeQuery();
                
                while (rs.next()) {
                    
                    int dayValue = rs.getInt("day");
                    DayOfWeek dayOfWeek = DayOfWeek.of(dayValue);
                    
                    LocalDate applicableDate = begin.with(TemporalAdjusters.nextOrSame(dayOfWeek));
                    
                    LocalDate overrideStart = rs.getTimestamp("start")
                            .toLocalDateTime().toLocalDate();
                    
                    LocalDate overrideEnd = null;
                    
                    if (rs.getTimestamp("end") != null) {
                        
                        overrideEnd = rs.getTimestamp("end")
                                .toLocalDateTime().toLocalDate();
                        
                    }
                    
                    if (applicableDate.isBefore(overrideStart)) {
                        continue;
                    }
                    
                    if (overrideEnd != null && applicableDate.isAfter(overrideEnd)) {
                        continue;
                    }
                    
                    Map<String, String> values = new HashMap<>();
                    readScheduleValues(rs, values);
                    
                    DailySchedule schedule = new DailySchedule(values);
                    
                    // Overwrite the default schedule for this day of the week
                    shift.setDailySchedule(dayOfWeek, schedule);
                    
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
        
        return shift;
        
    }
    
    
    private void readScheduleValues(
            ResultSet rs,
            Map<String, String> values) throws SQLException {
        
        values.put("shiftstart", rs.getString("shiftstart"));
        values.put("shiftstop", rs.getString("shiftstop"));
        
        values.put("roundinterval", rs.getString("roundinterval"));
        values.put("graceperiod", rs.getString("graceperiod"));
        values.put("dockpenalty", rs.getString("dockpenalty"));
        
        values.put("lunchstart", rs.getString("lunchstart"));
        values.put("lunchstop", rs.getString("lunchstop"));
        values.put("lunchthreshold", rs.getString("lunchthreshold"));
        
    }
    
}
