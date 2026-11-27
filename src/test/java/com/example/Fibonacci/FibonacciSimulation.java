package com.example.Fibonacci;

import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.feed;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import java.time.Duration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

import io.gatling.javaapi.core.Simulation;

public class FibonacciSimulation extends Simulation {

	private static final int MAX_N = Integer.getInteger("maxN", 35);
	private static final int USERS = Integer.getInteger("users", 50);

	{
		Iterator<Map<String, Object>> randomN = Stream
				.generate(() -> Map.<String, Object>of("n", ThreadLocalRandom.current().nextInt(MAX_N + 1)))
				.iterator();

		setUp(scenario("Fibonacci")
				.exec(feed(randomN),
						http("GET /fibonacci/#{n}").get("/fibonacci/#{n}").check(status().is(200)))
				// Modèle fermé : dès qu'un utilisateur a sa réponse, un autre le remplace.
				.injectClosed(
						rampConcurrentUsers(1).to(USERS).during(Duration.ofSeconds(30)),
						constantConcurrentUsers(USERS).during(Duration.ofMinutes(1))))
			// Sans partage, chaque utilisateur ouvre une connexion et Windows peut manquer de ports.
			.protocols(http.baseUrl("http://localhost:8080").shareConnections())
			.assertions(global().failedRequests().percent().lt(1.0));
	}

}
