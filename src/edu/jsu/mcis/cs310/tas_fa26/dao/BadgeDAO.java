package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

public class BadgeDAO {

    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String QUERY_CREATE =
        "INSERT INTO badge (id, description) VALUES (?, ?)";
    private static final String QUERY_DELETE =
        "DELETE FROM badge WHERE id = ?";

    private final DAOFactory daoFactory;

    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public Badge find(String id) {

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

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

        return badge;

    }


    public boolean create(Badge badge) {

        boolean result = false;

        if (badge == null) {
            return result;
        }

        try {
            Connection conn = daoFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(QUERY_CREATE);
            ps.setString(1, badge.getId());
            ps.setString(2, badge.getDescription());
            result = (ps.executeUpdate() >0);

        }catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return result;
    }
    public boolean delete(String id) {

        boolean result = false;

        if (id == null) {
            return false;
        }
        try {
            Connection conn = daoFactory.getConnection();
            
            try (PreparedStatement ps = 
                    conn.prepareStatement(QUERY_DELETE)) {
                ps.setString(1, id);
                result = (ps.executeUpdate() > 0);
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return result;
    }
}