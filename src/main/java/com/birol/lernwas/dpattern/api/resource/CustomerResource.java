package com.birol.lernwas.dpattern.api.resource;

import com.birol.lernwas.dpattern.api.dto.CustomerRequest;
import com.birol.lernwas.dpattern.api.dto.CustomerResponse;
import com.birol.lernwas.dpattern.api.mapper.CustomerMapper;
import com.birol.lernwas.dpattern.domain.model.Customer;
import com.birol.lernwas.dpattern.service.CustomerService;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;

import java.net.URI;
import java.util.List;

/** Keine Fachlogik: Parameter lesen, Service aufrufen, Response bauen. */
@Path("/customers")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

	@Inject
	CustomerService service;

	@Inject
	CustomerMapper mapper;

	@GET
	public List<CustomerResponse> list() {
		return mapper.toResponses(service.findAll());
	}

	@GET
	@Path("/{id}")
	public CustomerResponse get(@PathParam("id") Long id) {
		return mapper.toResponse(service.findById(id));
	}

	@POST
	public Response create(@Valid CustomerRequest request, @Context UriInfo uriInfo) {
		Customer created = service.create(request.name(), request.email());
		URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
		return Response.created(location).entity(mapper.toResponse(created)).build();
	}

	@PUT
	@Path("/{id}")
	public CustomerResponse update(@PathParam("id") Long id, @Valid CustomerRequest request) {
		return mapper.toResponse(service.update(id, request.name(), request.email()));
	}

	@DELETE
	@Path("/{id}")
	public Response delete(@PathParam("id") Long id) {
		service.delete(id);
		return Response.noContent().build();
	}
}
