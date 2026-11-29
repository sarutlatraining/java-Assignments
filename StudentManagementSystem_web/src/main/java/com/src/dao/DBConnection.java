package com.src.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import com.src.exception.StudentException;

public final class DBConnection {

    private static final String CREATE_TABLE_SQL = "CREATE TABLE IF NOT EXISTS student ("
            + "stdid INT PRIMARY KEY, "
            + "stdname VARCHAR(40) NOT NULL, "
            + "stdmobileno BIGINT UNIQUE, "
            + "stdemailid VARCHAR(50) UNIQUE, "
            + "stdm1marks INT CHECK (stdm1marks >= 0), "
            + "stdm2marks INT, "
            + "stdm3marks INT, "
            + "stdtotalmarks INT, "
            + "stdpercentage DOUBLE, "
            + "stdgrade VARCHAR(1) DEFAULT 'F')";

    private static final Properties CONFIG = loadConfig();

    private static boolean tableReady;

    private DBConnection() {
    }

    private static Properties loadConfig() {
        Properties config = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                config.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read db.properties", e);
        }
        return config;
    }

    public static Connection getConnection() throws StudentException {
        Connection con = null;
        try {
            Class.forName(CONFIG.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            con = DriverManager.getConnection(
                    CONFIG.getProperty("db.url", "jdbc:mysql://localhost:3306/thirdbatchdb"),
                    CONFIG.getProperty("db.user", "root"),
                    CONFIG.getProperty("db.password", "root"));
            createTableOnce(con);
            return con;
        } catch (ClassNotFoundException e) {
            throw new StudentException("MySQL driver not found. Put the MySQL connector jar in WEB-INF/lib.", e);
        } catch (SQLException e) {
            closeQuietly(con);
            throw new StudentException("Cannot connect to the database: " + e.getMessage(), e);
        }
    }

    private static synchronized void createTableOnce(Connection con) throws SQLException {
        if (tableReady) {
            return;
        }
        try (Statement st = con.createStatement()) {
            st.execute(CREATE_TABLE_SQL);
        }
        tableReady = true;
    }

    private static void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("Warning: could not close connection: " + e.getMessage());
            }
        }
    }
}
