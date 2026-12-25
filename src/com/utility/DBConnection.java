package com.utility;

import java.sql.Connection;    // represents an open link to the database
import java.sql.DriverManager; // creates the connection
import java.sql.SQLException;  // the error JDBC throws when the database has a problem


public class DBConnection {

    static Connection con; // static = one shared variable that belongs to the class

    // static = call it as DBConnection.dbConnect(), no object needed. It returns the connection
    public static Connection dbConnect() {

        // Step 1: load the MySQL driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // finds the driver class inside the mysql jar
            IO.println("Driver loaded...");            // prints only if the driver was found
        } catch (ClassNotFoundException e) {           // runs if the jar is not added to the project
            IO.println("Driver issue " + e.getMessage()); // prints the reason
        }

        // Step 2: open the connection
        try {
            con = DriverManager.getConnection(          // opens the connection and stores it in con
                    "jdbc:mysql://localhost:3306/finops", // server : port / database name
                    "root",                             // MySQL username
                    "");                                // MySQL password (empty = no password)
            IO.println("Connection established at loc: " + con); // prints only if it connected
        } catch (SQLException e) {                      // runs if MySQL is off, or login/database is wrong
            IO.println("Connection issue " + e.getMessage()); // prints the reason
        }

        return con; // gives the connection to whoever called this method (null if it failed)
    }

    // small test: run this file alone to check the connection
    void main() {
        DBConnection.dbConnect(); // calls the method above
    }
}
