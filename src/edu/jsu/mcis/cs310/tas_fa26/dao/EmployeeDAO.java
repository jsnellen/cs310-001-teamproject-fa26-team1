package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * <p></p>
 * 
 * @author john c.
 */
public class EmployeeDAO {
    
    private static final String QUERY_FIND = 
            "SELECT * FROM employee WHERE id = ?";
    
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT id FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;
    
    /**
     * 
     * @param daoFactory 
     */
    EmployeeDAO (DAOFactory daoFactory) {
        
        this.daoFactory = daoFactory;
        
    }
    
    /**
     * 
     * @param id
     * @return 
     */
    public Employee find(int id) {
        
        Employee employee = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    
                    String firstname = rs.getString("firstname");
                    String middlename = rs.getString("middlename");
                    String lastname = rs.getString("lastname");
                    
                    Timestamp timestamp = rs.getTimestamp("active");
                    
                    LocalDateTime active = (timestamp != null)
                            ? timestamp.toLocalDateTime()
                            : null;
                    
                    int departmentId = rs.getInt("departmentid");
                    int shiftId = rs.getInt("shiftid");
                    int employeeTypeId = rs.getInt("employeetypeid");
                    
                    String badgeId = rs.getString("badgeid");
                    
                    Badge badge = daoFactory.getBadgeDAO().find(badgeId);
                    
                    Department department = 
                            daoFactory.getDepartmentDAO().find(departmentId);
                    
                    Shift shift =
                            daoFactory.getShiftDAO().find(shiftId);
                    
                    EmployeeType employeeType;
                    
                    if (employeeTypeId == 0) {                      
                        employeeType = EmployeeType.PART_TIME;                      
                    }
                    else {
                        employeeType = EmployeeType.FULL_TIME;
                    }
                    
                    employee = new Employee(
                            id,
                            firstname,
                            middlename,
                            lastname,
                            active,
                            badge,
                            department,
                            shift,
                            employeeType
                    );
                    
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
        
        return employee;
        
    }
    
    /**
     * 
     * @param badge
     * @return 
     */
    public Employee find(Badge badge) {
        
        Employee employee = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
                ps.setString(1, badge.getId());
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    
                    int employeeId = rs.getInt("id");
                    
                    employee = find(employeeId);
                    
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
        
        return employee;
        
    }
    
}
