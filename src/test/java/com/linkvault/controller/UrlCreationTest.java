package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.entity.Url;
import com.linkvault.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlCreationTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlController urlController;

    @Test
    void createsAndPersistsShortUrlWithEightCharacterCode() {
        String originalUrl = "https://example.com/articles/intro";
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        ResponseEntity<Map<String, String>> response =
                urlController.createShortUrl(new CreateUrlRequest(originalUrl, null));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        String shortCode = response.getBody().get("shortCode");
        assertTrue(shortCode.matches("[0-9a-f]{8}"));
        assertEquals(originalUrl, response.getBody().get("originalUrl"));
        assertEquals("http://localhost:8081/" + shortCode, response.getBody().get("shortUrl"));

        ArgumentCaptor<Url> savedUrl = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository).save(savedUrl.capture());
        assertEquals(originalUrl, savedUrl.getValue().getOriginalUrl());
        assertEquals(shortCode, savedUrl.getValue().getShortCode());
    }
}
