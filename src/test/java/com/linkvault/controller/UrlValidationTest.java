package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlValidationTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlController urlController;

    @Test
    void acceptsValidHttpUrl() {
        assertCreated("http://example.com/path");
    }

    @Test
    void acceptsValidHttpsUrl() {
        assertCreated("https://example.com/path");
    }

    @Test
    void rejectsMalformedUrl() {
        assertRejected("http://bad host");
    }

    @Test
    void rejectsEmptyUrl() {
        assertRejected("");
    }

    @Test
    void rejectsNullUrl() {
        assertRejected(null);
    }

    @Test
    void rejectsUnsupportedProtocol() {
        assertRejected("ftp://example.com/file");
    }

    private void assertCreated(String originalUrl) {
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        ResponseEntity<Map<String, String>> response =
                urlController.createShortUrl(new CreateUrlRequest(originalUrl, null));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(urlRepository).save(any());
    }

    private void assertRejected(String originalUrl) {
        ResponseEntity<Map<String, String>> response =
                urlController.createShortUrl(new CreateUrlRequest(originalUrl, null));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verifyNoInteractions(urlRepository);
    }
}
