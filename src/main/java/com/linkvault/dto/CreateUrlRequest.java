package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Request to create a shortened URL.")
public class CreateUrlRequest {

    @Schema(
            description = "Absolute destination URL. Must use HTTP or HTTPS; missing, blank, or invalid "
                    + "values cause an empty 400 response.",
            requiredMode = Schema.RequiredMode.REQUIRED,
            type = "string",
            format = "uri",
            example = "https://example.com/articles/intro"
    )
    private String originalUrl;

    @Schema(
            description = "Optional local date-time indicating an intended expiration. The current "
                    + "controller does not persist or enforce this value.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            type = "string",
            format = "date-time",
            example = "2030-01-01T12:00:00"
    )
    private LocalDateTime expireAt;

    public CreateUrlRequest(){

    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expireAt){

        this.originalUrl = originalUrl;
        this.expireAt = expireAt;
    }

    public String getOriginalUrl(){
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpireAt(){
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt){
        this.expireAt = expireAt;
    }
}
