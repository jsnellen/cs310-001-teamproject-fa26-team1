<<<<<<< HEAD
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;

/**
 *
 * @author Davian Turner
 */


import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 *
 * @author Davian Turner
 */
public class AbsenteeismDAO {
    
    private static final String QUERY_FIND = 
            "SELECT percentage FROM absenteeism WHERE employeeid = ? AND payperiod = ?";
    
    private static final String QUERY_CREATE = 
            "INSERT INTO absenteeism (employeeid, payperiod, percentage) VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE percentage = ?";

    private final DAOFactory daoFactory;

    AbsenteeismDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public Absenteeism find(Employee employee, LocalDate payPeriodDate) {
        
        Absenteeism absenteeism = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, employee.getBadge().getId());
                ps.setDate(2, java.sql.Date.valueOf(payPeriodDate));
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    
                    BigDecimal percentage = rs.getBigDecimal("percentage");
                    absenteeism = new Absenteeism(employee, payPeriodDate, percentage);
                    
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
        
        return absenteeism;
        
    }
    
    public void create(Absenteeism absenteeism) {
        
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_CREATE);
                ps.setString(1, absenteeism.getEmployee().getBadge().getId());
                ps.setDate(2, java.sql.Date.valueOf(absenteeism.getPayPeriod()));
                ps.setBigDecimal(3, absenteeism.getPercentage());
                ps.setBigDecimal(4, absenteeism.getPercentage());
                
                ps.executeUpdate();
                
            }
            
        } catch (SQLException e) {
            
            throw new DAOException(e.getMessage());
            
        } finally {
            
            if (ps != null) {
                
                try {
                    
                    ps.close();
                    
                } catch (SQLException e) {
                    
                    throw new DAOException(e.getMessage());
                    
                }
                
            }
            
        }
        
    }
    
=======
package edu.jsu.mcis.cs310.tas_fa26.dao;


public class AbsenteeismDAO {
    
>>>>>>> eb732f697c4fc40bd6894d2ffcb7931f4b6818cb
}
