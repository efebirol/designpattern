package com.birol.lernwas.dpattern.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.birol.lernwas.dpattern.domain.exception.CustomerNotFoundException;
import com.birol.lernwas.dpattern.domain.model.Customer;
import com.birol.lernwas.dpattern.repository.CustomerRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

	@Mock
	CustomerRepository repository;

	@InjectMocks
	CustomerService service;

	@Test
	@DisplayName("findById liefert vorhandenen Customer")
	void findByIdReturnsCustomer() {
		Customer customer = new Customer("Max", "max@example.com");
		when(repository.findById(1L)).thenReturn(Optional.of(customer));

		assertEquals("Max", service.findById(1L).getName());
	}

	@Test
	@DisplayName("findById wirft CustomerNotFoundException wenn nicht vorhanden")
	void findByIdThrowsWhenMissing() {
		when(repository.findById(42L)).thenReturn(Optional.empty());

		assertThrows(CustomerNotFoundException.class, () -> service.findById(42L));
	}

	@Test
	@DisplayName("create speichert über das Repository")
	void createSavesCustomer() {
		when(repository.save(org.mockito.ArgumentMatchers.any(Customer.class)))
				.thenAnswer(inv -> inv.getArgument(0));

		Customer created = service.create("Anna", "anna@example.com");

		assertEquals("anna@example.com", created.getEmail());
		verify(repository).save(created);
	}
}
