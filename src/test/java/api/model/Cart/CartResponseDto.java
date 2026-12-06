package api.model.Cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record CartResponseDto(List<CartItemDto> items,
                              String totalPriceCents,
                              String subtotalCents,
                              String discountCents,
                              String appliedPromocode,
                              boolean comboDiscountApplied,
                              String expiresAt
) {}
