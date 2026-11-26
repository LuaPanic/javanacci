package com.example.Fibonacci.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class FibonacciServiceTests {

	FibonacciService service = new FibonacciService();

	@Test
	void computesKnownValues() {
		assertThat(service.fibonacci(0)).isEqualTo(BigInteger.ZERO);
		assertThat(service.fibonacci(1)).isEqualTo(BigInteger.ONE);
		assertThat(service.fibonacci(10)).isEqualTo(BigInteger.valueOf(55));
		assertThat(service.fibonacci(30)).isEqualTo(BigInteger.valueOf(832_040));
	}

	@Test
	@Timeout(value = 5, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
	void computesMaxValueThanksToCache() {
		assertThat(service.fibonacci(92)).isEqualTo(BigInteger.valueOf(7_540_113_804_746_346_429L));
	}

}
