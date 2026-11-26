package com.example.Fibonacci.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FibonacciServiceTests {

	FibonacciService service = new FibonacciService();

	@Test
	void computesKnownValues() {
		assertThat(service.fibonacci(0)).isZero();
		assertThat(service.fibonacci(1)).isEqualTo(1);
		assertThat(service.fibonacci(10)).isEqualTo(55);
		assertThat(service.fibonacci(30)).isEqualTo(832_040);
	}

}
