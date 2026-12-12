package api.model.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CartItemDto(
        String productId,              // Изменено: String -> UUID
        int quantity
) {}
