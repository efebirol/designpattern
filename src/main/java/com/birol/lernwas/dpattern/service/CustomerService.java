package com.birol.lernwas.dpattern.service;

import com.birol.lernwas.dpattern.domain.exception.CustomerNotFoundException;
import com.birol.lernwas.dpattern.domain.model.Customer;
import com.birol.lernwas.dpattern.repository.CustomerRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/** Fachlogik und Transaktionsgrenzen. */
@ApplicationScoped
@Transactional
public class CustomerService {

	private CustomerRepository repository;

	/** Für CDI-Proxy. */
	protected CustomerService() {
	}

	@Inject
	public CustomerService(CustomerRepository repository) {
		this.repository = repository;
	}

	public List<Customer> findAll() {
		return repository.findAll();
	}

	public Customer findById(Long id) {
		return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
	}

	public Customer create(String name, String email) {
		return repository.save(new Customer(name, email));
	}

	public Customer update(Long id, String name, String email) {
		Customer customer = findById(id);
		customer.setName(name);
		customer.setEmail(email);
		return repository.save(customer);
	}

	public void delete(Long id) {
		repository.delete(findById(id));
	}
}
