package com.smartcampus.mapper;

import com.smartcampus.application.ResponseHelper;
import com.smartcampus.exception.LinkedResourceNotFoundException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException e) {
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(ResponseHelper.map(
                        "status", 422,
                        "error", "Unprocessable Entity",
                        "message", e.getMessage(),
                        "hint", "Ensure the roomId in the request body references an existing room."
                )).build();
    }
}
