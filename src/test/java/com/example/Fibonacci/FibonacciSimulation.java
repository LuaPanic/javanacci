package com.example.Fibonacci;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.rampUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import java.time.Duration;

import io.gatling.javaapi.core.Simulation;

public class FibonacciSimulation extends Simulation {

	private static final int N = Integer.getInteger("n", 30);
	private static final int USERS_PER_SEC = Integer.getInteger("users", 20);

	{
		setUp(scenario("Fibonacci")
				.exec(http("GET /fibonacci/" + N).get("/fibonacci/" + N).check(status().is(200)))
				.injectOpen(
						rampUsersPerSec(1).to(USERS_PER_SEC).during(Duration.ofSeconds(30)),
						constantUsersPerSec(USERS_PER_SEC).during(Duration.ofMinutes(1))))
			.protocols(http.baseUrl("http://localhost:8080"))
			.assertions(
					global().failedRequests().percent().lt(1.0),
					global().responseTime().percentile(95).lt(1000));
	}

}
