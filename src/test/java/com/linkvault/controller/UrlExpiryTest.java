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

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlExpiryTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlController urlController;

    @Test
    void createsUrlWithoutExpiry() {
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        var response = urlController.createShortUrl(new CreateUrlRequest(
                "https://example.com/no-expiry", null));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSavedExpiryIsNull();
    }

    @Test
    void acceptsFutureExpiryButDoesNotPersistIt() {
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        var response = urlController.createShortUrl(new CreateUrlRequest(
                "https://example.com/future-expiry",
                LocalDateTime.of(2030, 1, 1, 12, 0)));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSavedExpiryIsNull();
    }

    @Test
    void acceptsPastAndCurrentTimeExpiryWithoutApplyingExpiryRules() {
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());
        LocalDateTime currentTime = LocalDateTime.now();

        var pastResponse = urlController.createShortUrl(new CreateUrlRequest(
                "https://example.com/past-expiry",
                LocalDateTime.of(2000, 1, 1, 0, 0)));
        var exactTimeResponse = urlController.createShortUrl(new CreateUrlRequest(
                "https://example.com/current-expiry", currentTime));

        assertEquals(HttpStatus.CREATED, pastResponse.getStatusCode());
        assertEquals(HttpStatus.CREATED, exactTimeResponse.getStatusCode());
        ArgumentCaptor<Url> savedUrls = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository, org.mockito.Mockito.times(2)).save(savedUrls.capture());
        assertNull(savedUrls.getAllValues().get(0).getExpireAt());
        assertNull(savedUrls.getAllValues().get(1).getExpireAt());
    }

    @Test
    void redirectsUrlEvenWhenItsStoredExpiryIsInThePast() {
        Url expiredUrl = new Url();
        expiredUrl.setShortCode("expired1");
        expiredUrl.setOriginalUrl("https://example.com/expired");
        expiredUrl.setExpireAt(LocalDateTime.of(2000, 1, 1, 0, 0));
        when(urlRepository.findByShortCode("expired1")).thenReturn(Optional.of(expiredUrl));

        var response = urlController.redirectToOriginalUrl("expired1");

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals("https://example.com/expired", response.getHeaders().getLocation().toString());
    }

    private void assertSavedExpiryIsNull() {
        ArgumentCaptor<Url> savedUrl = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository).save(savedUrl.capture());
        assertNull(savedUrl.getValue().getExpireAt());
    }
}
