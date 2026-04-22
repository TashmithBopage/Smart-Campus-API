/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.api;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import java.io.IOException;
import java.net.URI;

public class Main {
    public static void main(String[] args) throws IOException {
        // Base URL
        final String BASE_URI = ("http://localhost:9091/api/v1/");
        // Register resources AND exceptions package
        ResourceConfig config = new ResourceConfig()
                .packages("com.api.resources", "com.api.exceptions"); 
        // Start server
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
        System.out.println("Server started at " + BASE_URI);
        System.out.println("Press ENTER to stop the server...");
        // Keep server running
        System.in.read();
        server.shutdownNow();
    }
}
