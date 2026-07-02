package com.ucv.lab12.config;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

public class DatabaseConfig implements AutoCloseable {

    private static final String URL =
            "jdbc:sqlserver://LAPTOP-C5C9BMP0:60759;"
                    + "instanceName=SQLEXPRESS;"
                    + "databaseName=PLN_GianCarlos;"
                    + "user=AdminPLN;"
                    + "password=ucv12345;"
                    + "trustServerCertificate=true;"
                    + "encrypt=false;";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    @Override
    public void close() {
        try {
            Enumeration<Driver> drivers = DriverManager.getDrivers();
            while (drivers.hasMoreElements()) {
                Driver driver = drivers.nextElement();
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }
}