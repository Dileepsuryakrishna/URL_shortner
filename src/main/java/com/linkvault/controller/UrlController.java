
package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.entity.Url;
import com.linkvault.repository.UrlRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@Tag(name = "URL Shortening")
public class UrlController {

    private final UrlRepository urlRepository;

    // Constructor injection
    public UrlController(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    // POST: Create and save a short URL
    @PostMapping("/api/v1/urls")
    @Operation(
            summary = "Create a short URL",
            description = "Validates an absolute HTTP or HTTPS URL, generates a unique short code, "
                    + "saves it, and returns the original URL, short code, and short URL. "
                    + "The optional expireAt request field is currently accepted but is not applied."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Short URL created.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(type = "object"),
                            examples = @ExampleObject(
                                    name = "Created URL",
                                    value = "{\"originalUrl\":\"https://example.com/articles/intro\","
                                            + "\"shortCode\":\"a1b2c3d4\","
                                            + "\"shortUrl\":\"http://localhost:8081/a1b2c3d4\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The originalUrl is missing, blank, malformed, or is not an absolute "
                            + "HTTP or HTTPS URL. The response has no body."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "An unexpected server or persistence error occurred. "
                            + "No application-specific error response body is defined."
            )
    })
    public ResponseEntity<Map<String, String>> createShortUrl(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Destination URL and optional expiration timestamp. "
                            + "Expiration is not currently enforced by the application.",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateUrlRequest.class),
                            examples = @ExampleObject(
                                    name = "Create URL",
                                    value = "{\"originalUrl\":\"https://example.com/articles/intro\","
                                            + "\"expireAt\":\"2030-01-01T12:00:00\"}"
                            )
                    )
            )
            @RequestBody CreateUrlRequest request) {

        String originalUrl = request.getOriginalUrl();

        // Validate original URL
        if (originalUrl == null || originalUrl.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        URI originalUri;

        try {
            originalUri = URI.create(originalUrl);

            String scheme = originalUri.getScheme();

            if (!originalUri.isAbsolute()
                    || scheme == null
                    || !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))
                    || originalUri.getHost() == null) {

                return ResponseEntity.badRequest().build();
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        // Generate a unique short code
        String shortCode;

        do {
            shortCode = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8);

        } while (urlRepository.findByShortCode(shortCode).isPresent());

        // Create URL entity
        Url url = new Url();

        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());

        // Save URL in PostgreSQL
        urlRepository.save(url);

        String shortUrl = "http://localhost:8081/" + shortCode;

        // Return response
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "originalUrl", originalUrl,
                        "shortCode", shortCode,
                        "shortUrl", shortUrl
                )
        );
    }

    // GET: Find URL in PostgreSQL and redirect
    @GetMapping("/{shortCode}")
    @Tag(name = "URL Redirection")
    @Operation(
            summary = "Redirect using a short code",
            description = "Looks up the short code and responds with a temporary redirect to the saved "
                    + "destination. An unknown code returns an empty 404 response. Stored destinations "
                    + "that are not valid HTTP or HTTPS URLs return an empty 400 response."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "The short code was found. Follow the Location response header to the original URL.",
                    headers = @io.swagger.v3.oas.annotations.headers.Header(
                            name = "Location",
                            description = "The original destination URL.",
                            schema = @Schema(type = "string", format = "uri", example = "https://example.com/")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The stored destination is not a valid absolute HTTP or HTTPS URL. "
                            + "The response has no body."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No URL exists for the supplied short code. The response has no body."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "An unexpected server or persistence error occurred. "
                            + "No application-specific error response body is defined."
            )
    })
    public ResponseEntity<Void> redirectToOriginalUrl(
            @Parameter(
                    description = "Short code returned when the URL was created.",
                    example = "a1b2c3d4",
                    required = true
            )
            @PathVariable String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElse(null);

        if (url == null) {
            return ResponseEntity.notFound().build();
        }

        String originalUrl = url.getOriginalUrl();

        // Validate destination before redirecting
        try {
            URI originalUri = URI.create(originalUrl);

            String scheme = originalUri.getScheme();

            if (!originalUri.isAbsolute()
                    || scheme == null
                    || !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))
                    || originalUri.getHost() == null) {

                return ResponseEntity.badRequest().build();
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(originalUrl));

        return new ResponseEntity<>(
                headers,
                HttpStatus.FOUND
        );
    }
}
