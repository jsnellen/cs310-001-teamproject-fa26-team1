package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.sql.*;

/**
 *
 * @author john c.
 */
public class EmployeeDAO {
    
    private static final String QUERY_FIND = 
            "SELECT * FROM employee WHERE id = ?";
    
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT id FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;
    
}
