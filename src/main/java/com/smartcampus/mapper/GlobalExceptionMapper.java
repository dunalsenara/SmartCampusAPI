package com.smartcampus.mapper;

import com.smartcampus.application.ResponseHelper;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable e) {
        if (e instanceof NotFoundException) {
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ResponseHelper.map(
                            "status", 404,
                            "error", "Not Found",
                            "message", "The requested endpoint does not exist."
                    )).build();
        }
        System.err.println("[GlobalExceptionMapper] Unhandled: " + e.getClass().getName() + " - " + e.getMessage());
        e.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(ResponseHelper.map(
                        "status", 500,
                        "error", "Internal Server Error",
                        "message", "An unexpected error occurred. Please contact the system administrator."
                )).build();
    }
}
