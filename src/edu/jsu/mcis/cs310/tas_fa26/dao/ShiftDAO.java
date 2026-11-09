package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * <p></p>
 * @author john c.
 */
public class ShiftDAO {
    
    private static final String QUERY_FIND = 
            "SELECT * FROM shift WHERE id = ?";
    
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";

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
    
}
