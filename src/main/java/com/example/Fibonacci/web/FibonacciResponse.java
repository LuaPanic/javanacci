package com.example.Fibonacci.web;

import java.math.BigInteger;

public record FibonacciResponse(int n, BigInteger value, long durationMicros) {
}
