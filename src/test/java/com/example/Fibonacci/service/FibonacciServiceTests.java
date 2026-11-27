package com.example.Fibonacci.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigInteger;

import org.junit.jupiter.api.Test;

class FibonacciServiceTests {

	FibonacciService service = new FibonacciService();

	@Test
	void computesKnownValues() {
		assertThat(service.fibonacci(0)).isEqualTo(BigInteger.ZERO);
		assertThat(service.fibonacci(1)).isEqualTo(BigInteger.ONE);
		assertThat(service.fibonacci(10)).isEqualTo(BigInteger.valueOf(55));
		assertThat(service.fibonacci(30)).isEqualTo(BigInteger.valueOf(832_040));
	}

}
