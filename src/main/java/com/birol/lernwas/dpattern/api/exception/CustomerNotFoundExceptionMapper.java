package com.birol.lernwas.dpattern.api.exception;

import com.birol.lernwas.dpattern.domain.exception.CustomerNotFoundException;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Zentrale Fehlerabbildung: CustomerNotFoundException -> 404. */
@Provider
public class CustomerNotFoundExceptionMapper implements ExceptionMapper<CustomerNotFoundException> {

	public record ErrorResponse(String message) {
	}

	@Override
	public Response toResponse(CustomerNotFoundException e) {
		return Response.status(Response.Status.NOT_FOUND)
				.type(MediaType.APPLICATION_JSON)
				.entity(new ErrorResponse(e.getMessage()))
				.build();
	}
}
