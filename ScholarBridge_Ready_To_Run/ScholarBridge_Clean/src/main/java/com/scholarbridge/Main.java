package com.scholarbridge;

import com.scholarbridge.server.WebServer;
import com.scholarbridge.util.DBConnection;

import java.net.BindException;

/** Application entry point. */
public class Main {
    public static void main(String[] args) throws Exception {
        // Prepare the database automatically before starting the website.
        DBConnection.initializeDatabase();
        DBConnection.testConnection();

        WebServer server = new WebServer();
        try {
            server.start(8080);
        } catch (BindException portInUse) {
            System.out.println("Port 8080 is already in use. Trying port 8081...");
            server.start(8081);
        }
    }
}
