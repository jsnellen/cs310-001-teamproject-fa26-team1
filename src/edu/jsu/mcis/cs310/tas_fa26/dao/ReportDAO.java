/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;
import com.github.cliftonlabs.json_simple.*;


   public class ReportDAO {
      
    private static final String QUERY_BADGE_SUMMARY =
        "SELECT e.badgeid AS badgeid, " +
        "CONCAT(e.lastname, ', ', e.firstname, ' ', e.middlename) AS name, " +
        "d.description AS department, " +
        "et.description AS type " +
        "FROM employee e " +
        "JOIN badge b ON e.badgeid = b.id " +
        "JOIN department d ON e.departmentid = d.id " +
        "JOIN employeetype et ON e.employeetypeid = et.id " +
        "WHERE (? IS NULL OR e.departmentid = ?) " +
        "ORDER BY e.lastname, e.firstname, e.middlename";


    private final DAOFactory daoFactory;

    public ReportDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    
  public String getBadgeSummary(Integer departmentId) {

    JsonArray results = new JsonArray();

    try {
        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_BADGE_SUMMARY)) {

            if (departmentId == null) {
                ps.setNull(1, Types.INTEGER);
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(1, departmentId);
                ps.setInt(2, departmentId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JsonObject employee = new JsonObject();

                    employee.put("badgeid",
                            rs.getString("badgeid"));

                    employee.put("name",
                            rs.getString("name"));

                    employee.put("department",
                            rs.getString("department"));

                    employee.put("type",
                            rs.getString("type"));

                    results.add(employee);
                }
            }
        }

    } catch (SQLException e) {
        throw new DAOException(e.getMessage());
    }

    return results.toJson();
  }

}

