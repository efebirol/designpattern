package com.birol.lernwas.dpattern.domain.exception;

/** Fachliche Exception, wird in der API-Schicht auf HTTP 404 abgebildet. */
public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(Long id) {
		super("Customer mit id " + id + " nicht gefunden");
	}
}
