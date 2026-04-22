/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.api.resources;
import com.api.models.Sensor;
import com.api.models.Room;
import com.api.storage.DataStore;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;
import java.util.stream.Collectors;
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {
    //  GET all sensors (with optional filter)
    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {
        // If no filter → return all
        if (type == null) {
            return DataStore.sensors.values();
        }
        // Filter by type (FIXED version)
        return DataStore.sensors.values()
                .stream()
                .filter(s -> s.getType() != null && s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }
    //  POST create sensor
    @POST
    public Response createSensor(Sensor sensor) {
       Room room = DataStore.rooms.get(sensor.getRoomId());
        if (room == null) {
            return Response.status(422)
                    .entity("Room does not exist")
                    .build();
        }
        // Add sensor
        DataStore.sensors.put(sensor.getId(), sensor);
        // Link sensor to room
        room.getSensorIds().add(sensor.getId());
        return Response.status(Response.Status.CREATED)
                .entity(sensor)
                .build();
    }
    //  Sub-resource locator for sensor readings
    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
