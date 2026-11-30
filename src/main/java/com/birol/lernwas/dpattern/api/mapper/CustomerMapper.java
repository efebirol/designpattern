package com.birol.lernwas.dpattern.api.mapper;

import com.birol.lernwas.dpattern.api.dto.CustomerResponse;
import com.birol.lernwas.dpattern.domain.model.Customer;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CustomerMapper {

	public CustomerResponse toResponse(Customer customer) {
		return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail());
	}

	public List<CustomerResponse> toResponses(List<Customer> customers) {
		return customers.stream().map(this::toResponse).toList();
	}
}
