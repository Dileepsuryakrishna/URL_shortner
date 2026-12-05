package com.linkvault.controller;

import com.linkvault.entity.Url;
import com.linkvault.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlRedirectTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlController urlController;

    @Test
    void redirectsKnownShortCodeToOriginalUrl() {
        String originalUrl = "https://example.com/destination";
        when(urlRepository.findByShortCode("a1b2c3d4"))
                .thenReturn(Optional.of(url("a1b2c3d4", originalUrl)));

        ResponseEntity<Void> response = urlController.redirectToOriginalUrl("a1b2c3d4");

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals(URI.create(originalUrl), response.getHeaders().getLocation());
        verify(urlRepository).findByShortCode("a1b2c3d4");
    }

    @Test
    void returnsNotFoundForUnknownShortCode() {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        ResponseEntity<Void> response = urlController.redirectToOriginalUrl("missing");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(urlRepository).findByShortCode("missing");
    }

    @Test
    void rejectsStoredDestinationWithUnsupportedProtocol() {
        when(urlRepository.findByShortCode("invalid"))
                .thenReturn(Optional.of(url("invalid", "ftp://example.com/file")));

        ResponseEntity<Void> response = urlController.redirectToOriginalUrl("invalid");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(urlRepository).findByShortCode("invalid");
    }

    private Url url(String shortCode, String originalUrl) {
        Url url = new Url();
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);
        return url;
    }
}
