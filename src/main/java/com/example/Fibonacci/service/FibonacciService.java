package com.example.Fibonacci.service;

import java.math.BigInteger;

import org.springframework.stereotype.Service;

@Service
public class FibonacciService {

	public static final int MAX_N = 45;

	public BigInteger fibonacci(int n) {
		if (n < 2) {
			return BigInteger.valueOf(n);
		}
		return fibonacci(n - 1).add(fibonacci(n - 2));
	}

}
