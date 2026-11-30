package com.birol.lernwas.dpattern.repository;

import com.birol.lernwas.dpattern.domain.model.Customer;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class JpaCustomerRepository implements CustomerRepository {

	@PersistenceContext(unitName = "dpatternPU")
	private EntityManager em;

	@Override
	public Optional<Customer> findById(Long id) {
		return Optional.ofNullable(em.find(Customer.class, id));
	}

	@Override
	public List<Customer> findAll() {
		return em.createQuery("select c from Customer c order by c.id", Customer.class).getResultList();
	}

	@Override
	public Customer save(Customer customer) {
		if (customer.getId() == null) {
			em.persist(customer);
			return customer;
		}
		return em.merge(customer);
	}

	@Override
	public void delete(Customer customer) {
		em.remove(em.contains(customer) ? customer : em.merge(customer));
	}
}
