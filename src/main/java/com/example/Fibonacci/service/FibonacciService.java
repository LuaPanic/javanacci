package com.example.Fibonacci.service;

import org.springframework.stereotype.Service;

@Service
public class FibonacciService {

	public static final int MAX_N = 92;

	public long fibonacci(int n) {
		if (n < 2) {
			return n;
		}
		return fibonacci(n - 1) + fibonacci(n - 2);
	}

}
