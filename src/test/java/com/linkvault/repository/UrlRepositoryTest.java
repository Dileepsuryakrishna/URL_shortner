package com.linkvault.repository;

import com.linkvault.entity.Url;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@DataJpaTest(properties = {
        "spring.datasource.url=${LINKVAULT_TEST_DB_URL}",
        "spring.datasource.username=${LINKVAULT_TEST_DB_USERNAME:postgres}",
        "spring.datasource.password=${LINKVAULT_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.generate-ddl=false",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(replace = NONE)
@EnabledIfEnvironmentVariable(
        named = "LINKVAULT_TEST_DB_URL",
        matches = "jdbc:postgresql://[^/]+/linkvault_test(?:\\?.*)?"
)
class UrlRepositoryTest {

    @Autowired
    private UrlRepository urlRepository;

    @Test
    void savesAndRetrievesUrlByShortCode() {
        Url saved = urlRepository.saveAndFlush(url(
                "repo001",
                "https://example.com/repository"));

        assertNotNull(saved.getId());
        Url found = urlRepository.findByShortCode("repo001").orElseThrow();
        assertEquals("https://example.com/repository", found.getOriginalUrl());
    }

    @Test
    void findsPersistedOriginalUrlAmongAllRecords() {
        urlRepository.saveAndFlush(url(
                "repo002",
                "https://example.com/find-original"));

        assertTrue(urlRepository.findAll().stream()
                .anyMatch(found -> "https://example.com/find-original"
                        .equals(found.getOriginalUrl())));
    }

    @Test
    void deletesPersistedUrl() {
        Url saved = urlRepository.saveAndFlush(url(
                "repo003",
                "https://example.com/delete"));

        urlRepository.deleteById(saved.getId());
        urlRepository.flush();

        assertFalse(urlRepository.findById(saved.getId()).isPresent());
    }

    private Url url(String shortCode, String originalUrl) {
        Url url = new Url();
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);
        return url;
    }
}
