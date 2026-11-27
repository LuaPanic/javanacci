package com.example.Fibonacci;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FibonacciApplicationTests {

	@Autowired
	MockMvc mvc;

	@Test
	void fibonacciEndpoint() throws Exception {
		mvc.perform(get("/fibonacci/20"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.value").value(6765));
	}

	@Test
	void rejectsNegative() throws Exception {
		mvc.perform(get("/fibonacci/-1")).andExpect(status().isBadRequest());
	}

	@Test
	void rejectsAboveMax() throws Exception {
		mvc.perform(get("/fibonacci/46")).andExpect(status().isBadRequest());
	}

}
