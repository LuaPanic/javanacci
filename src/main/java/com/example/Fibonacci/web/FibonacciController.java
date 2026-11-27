package com.example.Fibonacci.web;

import java.math.BigInteger;

import com.example.Fibonacci.service.FibonacciService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/fibonacci")
public class FibonacciController {

	private final FibonacciService fibonacciService;

	public FibonacciController(FibonacciService fibonacciService) {
		this.fibonacciService = fibonacciService;
	}

	@GetMapping("/{n}")
	public FibonacciResponse fibonacci(@PathVariable int n) {
		if (n < 0 || n > FibonacciService.MAX_N) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"n doit être compris entre 0 et " + FibonacciService.MAX_N);
		}
		long start = System.nanoTime();
		BigInteger value = fibonacciService.fibonacci(n);
		long durationMicros = (System.nanoTime() - start) / 1_000;
		return new FibonacciResponse(n, value, durationMicros);
	}

}
