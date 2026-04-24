package com.smartcampus.mapper;

import com.smartcampus.application.ResponseHelper;
import com.smartcampus.exception.RoomNotEmptyException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {
    @Override
    public Response toResponse(RoomNotEmptyException e) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(ResponseHelper.map(
                        "status", 409,
                        "error", "Conflict",
                        "message", e.getMessage(),
                        "hint", "Remove or reassign all sensors before deleting the room."
                )).build();
    }
}
