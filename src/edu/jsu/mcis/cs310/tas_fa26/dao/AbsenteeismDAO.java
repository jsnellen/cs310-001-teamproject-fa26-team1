
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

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
        
        LocalDate sunday = payPeriodDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        
        try {
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, employee.getId());
                ps.setDate(2, java.sql.Date.valueOf(sunday));
                
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    BigDecimal percentage = BigDecimal.valueOf(rs.getDouble("percentage"));
                    absenteeism = new Absenteeism(employee, sunday, percentage);
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        } finally {
            if (rs != null) {
                try { rs.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
            if (ps != null) {
                try { ps.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
        }
        
        return absenteeism;
    }
    
    public void create(Absenteeism absenteeism) {
        
        PreparedStatement ps = null;
        LocalDate sunday = absenteeism.getPayperiod().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        
        try {
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                ps = conn.prepareStatement(QUERY_CREATE);
                ps.setInt(1, absenteeism.getEmployee().getId());
                ps.setDate(2, java.sql.Date.valueOf(sunday));
                ps.setDouble(3, absenteeism.getPercentage().doubleValue());
                ps.setDouble(4, absenteeism.getPercentage().doubleValue());
                
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        } finally {
            if (ps != null) {
                try { ps.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
        }
    }
}