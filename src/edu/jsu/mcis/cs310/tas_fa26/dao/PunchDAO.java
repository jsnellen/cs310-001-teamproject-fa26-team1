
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
import java.time.LocalDate;
import java.util.ArrayList;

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

    private static final String QUERY_LIST =
            "SELECT * FROM event WHERE badgeid = ? " +
             "AND DATE(timestamp) = ? ORDER BY timestamp";
    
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
    public ArrayList<Punch> list(Badge badge, LocalDate date) {

         ArrayList<Punch> punches = new ArrayList<>();
            Connection conn = factory.getConnection();

            try {
                PreparedStatement ps = conn.prepareStatement(QUERY_LIST);

                ps.setString(1, badge.getId());
                ps.setDate(2, java.sql.Date.valueOf(date));

                ResultSet rs = ps.executeQuery();
                
                while (rs.next()) {

                    int id = rs.getInt("id");
                    int terminalid = rs.getInt("terminalid");

                    LocalDateTime timestamp =
                        rs.getTimestamp("timestamp").toLocalDateTime();

                    int eventtypeid = rs.getInt("eventtypeid");

                    EventType punchtype = EventType.values()[eventtypeid];

                    Punch punch = new Punch(
                        id, terminalid, badge, timestamp, punchtype
                    );

                    punches.add(punch);
                }

                rs.close();
                ps.close();

            } catch (SQLException e) {
                throw new DAOException(e.getMessage());
            }
         return punches;
    }
}  