package com.apex.beanbank;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class BeanbankApplicationTests {

	@Test
	void contextLoads() {
	}

}
