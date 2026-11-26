package com.example.Fibonacci.service;

import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class FibonacciService {

	public static final int MAX_N = 45;

	private final Map<Integer, BigInteger> cache = new ConcurrentHashMap<>();

	public BigInteger fibonacci(int n) {
		if (n < 2) {
			return BigInteger.valueOf(n);
		}
		BigInteger cached = cache.get(n);
		if (cached != null) {
			return cached;
		}
		BigInteger value = fibonacci(n - 1).add(fibonacci(n - 2));
		cache.put(n, value);
		return value;
	}

}
