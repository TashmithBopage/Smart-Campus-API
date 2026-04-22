/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.api.resources;
import com.api.exceptions.SensorUnavailableException;
import com.api.models.Sensor;
import com.api.models.SensorReading;
import com.api.storage.DataStore;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;
public class SensorReadingResource {
    private static final Map<String, List<SensorReading>> readingsMap = new HashMap<>();
    private final String sensorId;
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        List<SensorReading> readings = readingsMap.getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        System.out.println("DEBUG: reading = " + reading);
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Sensor not found")
                    .build();
        }
        //  FIXED NULL SAFE CHECK
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is under maintenance");
        }
        readingsMap.putIfAbsent(sensorId, new ArrayList<>());
        readingsMap.get(sensorId).add(reading);
        sensor.setCurrentValue(reading.getValue());
        return Response.status(Response.Status.CREATED)
                .entity(reading)
                .build();
    }
}

