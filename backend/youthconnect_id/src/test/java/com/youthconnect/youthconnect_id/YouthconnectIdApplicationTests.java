package com.youthconnect.youthconnect_id;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Starts the whole application on an in-memory database. Fails when a bean, an
 * entity mapping or a repository query is broken.
 */
@SpringBootTest
@ActiveProfiles("test")
class YouthconnectIdApplicationTests {

	@Test
	void contextLoads() {
	}

}
