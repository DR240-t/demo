plugins {
	id("java")
	id("war")
	id("org.springframework.boot") version "4.1.1"
	id("io.spring.dependency-management") version "1.1.6"
}


group = "com.example"
version = "0.0.1-SNAPSHOT"

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.apache.tomcat.embed:tomcat-embed-jasper")
	implementation("jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api")
	implementation("org.glassfish.web:jakarta.servlet.jsp.jstl")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.security:spring-security-taglibs")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	runtimeOnly("org.postgresql:postgresql")

	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("com.microsoft.playwright:playwright:1.58.0")
	testImplementation("org.springframework.security:spring-security-test")
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform {
		if (project.hasProperty("noE2e")) {
			excludeTags("e2e")
		}
		if (project.hasProperty("unitOnly")) {
			excludeTags("e2e", "integration")
		}
	}
	systemProperty("e2e.headed", System.getProperty("e2e.headed") ?: "false")
	testLogging {
		events("passed", "failed", "skipped")
		exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
	}
}