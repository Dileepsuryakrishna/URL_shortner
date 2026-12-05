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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DuplicateUrlTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlController urlController;

    @Test
    void submittingSameOriginalUrlTwiceCreatesTwoRecordsInsteadOfReusingOne() {
        String originalUrl = "https://example.com/repeated";
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        urlController.createShortUrl(new CreateUrlRequest(originalUrl, null));
        urlController.createShortUrl(new CreateUrlRequest(originalUrl, null));

        ArgumentCaptor<Url> savedUrls = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository, times(2)).save(savedUrls.capture());
        List<Url> records = savedUrls.getAllValues();
        assertEquals(originalUrl, records.get(0).getOriginalUrl());
        assertEquals(originalUrl, records.get(1).getOriginalUrl());
    }
}
