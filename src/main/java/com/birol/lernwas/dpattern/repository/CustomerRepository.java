package com.birol.lernwas.dpattern.repository;

import com.birol.lernwas.dpattern.domain.model.Customer;

import java.util.List;
import java.util.Optional;

/** Repository Pattern: Der Service kennt nur dieses Interface, nicht JPA. */
public interface CustomerRepository {

	Optional<Customer> findById(Long id);

	List<Customer> findAll();

	Customer save(Customer customer);

	void delete(Customer customer);
}
