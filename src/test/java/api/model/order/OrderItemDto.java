package api.model.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderItemDto(String productId,
                           int quantity,
                           String priceCents) {

}
