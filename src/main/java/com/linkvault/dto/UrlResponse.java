
package com.linkvault.dto;

import java.time.LocalDateTime;
import com.linkvault.enums.UrlStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "URL details response shape. This DTO is not currently returned by an API endpoint.")
public class UrlResponse {

    // Instance variables
    @Schema(description = "Database identifier.", example = "42")
    private Long id;
    @Schema(description = "Original destination URL.", format = "uri", example = "https://example.com/")
    private String originalUrl;
    @Schema(description = "Generated short code.", example = "a1b2c3d4")
    private String shortCode;
    @Schema(description = "Complete shortened URL.", format = "uri", example = "http://localhost:8081/a1b2c3d4")
    private String shortUrl;
    @Schema(description = "Whether the shortened URL is active.", example = "true")
    private Boolean active;
    @Schema(description = "Operational status of the shortened URL.", example = "ACTIVE")
    private UrlStatus status;
    @Schema(description = "Number of visits to the shortened URL.", example = "12")
    private Long clickCount;
    @Schema(description = "Creation timestamp.", type = "string", format = "date-time", example = "2026-01-15T10:30:00")
    private LocalDateTime createdAt;
    @Schema(description = "Last update timestamp.", type = "string", format = "date-time", example = "2026-01-15T10:30:00")
    private LocalDateTime updatedAt;
    @Schema(description = "Expiration timestamp, if configured.", type = "string", format = "date-time", example = "2030-01-01T12:00:00")
    private LocalDateTime expiresAt;
    @Schema(description = "Most recent access timestamp.", type = "string", format = "date-time", example = "2026-01-16T08:45:00")
    private LocalDateTime lastAccessedAt;

    // Constructor
    public UrlResponse(
            Long id,
            String originalUrl,
            String shortCode,
            String shortUrl,
            Boolean active,
            UrlStatus status,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime expiresAt,
            LocalDateTime lastAccessedAt
    ) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.active = active;
        this.status = status;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortCode() { return shortCode; }
    public String getShortUrl() { return shortUrl; }
    public Boolean getActive() { return active; }
    public UrlStatus getStatus() { return status; }
    public Long getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
}
