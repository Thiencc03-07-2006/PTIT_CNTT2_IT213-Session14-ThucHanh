package com.rikkei.th;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Basic application context smoke test.
 *
 * <p>Uses test properties to avoid requiring real database and API connections
 * during CI/CD. For full integration tests, use a Testcontainers-based profile.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.ai.openai.api-key=test-key",
        "spring.ai.vectorstore.pgvector.initialize-schema=false"
})
class AssistantApplicationTest {

    @Test
    void contextLoads() {
        // Verifies that the Spring application context loads without errors
    }
}
