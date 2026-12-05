
package com.linkvault;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=${LINKVAULT_TEST_DB_URL}",
        "spring.datasource.username=${LINKVAULT_TEST_DB_USERNAME:postgres}",
        "spring.datasource.password=${LINKVAULT_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.generate-ddl=false",
        "spring.sql.init.mode=never"
})
@EnabledIfEnvironmentVariable(
        named = "LINKVAULT_TEST_DB_URL",
        matches = "jdbc:postgresql://[^/]+/linkvault_test(?:\\?.*)?"
)
class LinkVaultApplicationTests {

    @Test
    void contextLoads() {
    }
}
