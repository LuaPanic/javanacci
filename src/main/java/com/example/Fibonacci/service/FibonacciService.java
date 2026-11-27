package com.example.Fibonacci.service;

import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class FibonacciService {

	public static final int MAX_N = 45;

	private final Map<Integer, BigInteger> cache = new ConcurrentHashMap<>();

	private static final int WARMUP_STEP = 1_000;

	public BigInteger fibonacci(int n) {
		for (int i = WARMUP_STEP; i < n; i += WARMUP_STEP) {
			compute(i);
		}
		return compute(n);
	}

	private BigInteger compute(int n) {
		if (n < 2) {
			return BigInteger.valueOf(n);
		}
		BigInteger cached = cache.get(n);
		if (cached != null) {
			return cached;
		}
		BigInteger value = compute(n - 1).add(compute(n - 2));
		cache.put(n, value);
		return value;
	}

}
