/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;
import com.github.cliftonlabs.json_simple.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import java.time.format.DateTimeFormatter;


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
    
    private static final String QUERY_WHOS_IN_WHOS_OUT =
        "SELECT e.badgeid, e.firstname, e.lastname, " +
        "et.description AS employeetype, " +
        "s.description AS shift, " +
        "ev.timestamp AS arrived, " +
        "ev.eventtypeid AS last_event_type " +
        "FROM employee e " +
        "JOIN employeetype et ON e.employeetypeid = et.id " +
        "JOIN shift s ON e.shiftid = s.id " +
        "LEFT JOIN event ev ON ev.id = ( " +
        "    SELECT ev2.id FROM event ev2 " +
        "    WHERE ev2.badgeid = e.badgeid " +
        "      AND ev2.timestamp <= ? " +
        "    ORDER BY ev2.timestamp DESC, ev2.id DESC LIMIT 1 " +
        ") " +
        "WHERE (? IS NULL OR e.departmentid = ?) " +
        "ORDER BY " +
        "CASE WHEN ev.eventtypeid = 1 THEN 0 ELSE 1 END, " +
        "CASE WHEN et.description = 'Full-Time Employee' THEN 0 ELSE 1 END, " +
        "e.lastname, e.firstname";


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
    public String getHoursSummary(LocalDate date, Integer departmentId, EmployeeType employeeType) {
      return "[]";
    }
    
    public String getWhosInWhosOut(LocalDateTime timestamp, Integer departmentId) {

        JsonArray results = new JsonArray();

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_WHOS_IN_WHOS_OUT)) {

                ps.setTimestamp(1, Timestamp.valueOf(timestamp));

                if (departmentId == null) {
                    ps.setNull(2, Types.INTEGER);
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(2, departmentId);
                    ps.setInt(3, departmentId);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        int lastEventType = rs.getInt("last_event_type");

                        String status = (lastEventType == 1) ? "In" : "Out";

                        JsonObject employee = new JsonObject();

                        employee.put("badgeid", rs.getString("badgeid"));
                        employee.put("firstname", rs.getString("firstname"));
                        employee.put("lastname", rs.getString("lastname"));
                        employee.put("employeetype", rs.getString("employeetype"));
                        employee.put("shift", rs.getString("shift"));
                        employee.put("status", status);
                        
                        if (status.equals("In")) {

                            Timestamp arrival = rs.getTimestamp("arrived");

                            if (arrival != null) {

                                DateTimeFormatter formatter =
                                        DateTimeFormatter.ofPattern(
                                                "EEE MM/dd/yyyy HH:mm:ss",
                                                java.util.Locale.US
                                        );

                                String formattedArrival =
                                        arrival.toLocalDateTime()
                                               .format(formatter)
                                               .toUpperCase(java.util.Locale.US);

                                employee.put("arrived", formattedArrival);
                            }
                        }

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

