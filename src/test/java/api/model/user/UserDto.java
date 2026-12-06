package api.model.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(
        String id,
        String email,
        String name,
        String createdAt,
        String role
) {}
