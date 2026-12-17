package com.example.tiotec_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:tiotec-arranque")
class TiotecBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
