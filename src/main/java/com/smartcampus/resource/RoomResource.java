package com.smartcampus.resource;

import com.smartcampus.application.DataStore;
import com.smartcampus.application.ResponseHelper;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore store = DataStore.getInstance();

    @GET
    public Response getAllRooms() {
        List<Room> rooms = new ArrayList<>(store.getRooms().values());
        return Response.ok(rooms).build();
    }

    @POST
    public Response createRoom(Room room) {
        if (room == null || room.getId() == null || room.getId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ResponseHelper.map("error", "Room ID is required"))
                    .build();
        }
        if (store.getRooms().containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ResponseHelper.map("error", "Room with ID '" + room.getId() + "' already exists"))
                    .build();
        }
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        store.getRooms().put(room.getId(), room);
        return Response.status(Response.Status.CREATED)
                .entity(ResponseHelper.map(
                        "message", "Room created successfully",
                        "room", room,
                        "link", "/api/v1/rooms/" + room.getId()
                )).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ResponseHelper.map("error", "Room not found: " + roomId))
                    .build();
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ResponseHelper.map("error", "Room not found: " + roomId))
                    .build();
        }
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                    "Room '" + roomId + "' cannot be deleted because it still has " +
                    room.getSensorIds().size() + " sensor(s) assigned: " + room.getSensorIds()
            );
        }
        store.getRooms().remove(roomId);
        return Response.ok(ResponseHelper.map(
                "message", "Room '" + roomId + "' has been successfully decommissioned"
        )).build();
    }
}
