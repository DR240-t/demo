package com.example.demo;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Smoke-тест: приложение целиком поднимается (нужна доступная БД из application.properties). */
@Tag("integration")
@SpringBootTest
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
