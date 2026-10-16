package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.sql.*;
import java.time.LocalDateTime;


/**
 *
 * @author dmiddlebrooks@stu.jsu.edu
 */


public class PunchDAO {
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?"; 
    

    private final DAOFactory daoFactory;

    PunchDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }
    
    private LocalDateTime originaltimestamp;
    private EventType punchtype;
    private Badge badge;
    
    

    public Punch find(int id) {

        Punch punch = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        int terminalid = rs.getInt("terminalid");
                        String badge = rs.getString("badgeid");
                        Badge badgegetter = new Badge(badge, null);
                        EventType eventtypeid = EventType.eventtypetoInt(rs.getInt("eventtypeid"));
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        LocalDateTime originaltimestamp = timestamp.toLocalDateTime();
                        

                        punch = new Punch(id, terminalid, badgegetter, originaltimestamp, eventtypeid);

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

        return punch;

    }
}
