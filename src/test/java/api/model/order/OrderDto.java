package api.model.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDto(String id,
                       String userId,
                       List<OrderItemDto> items, // Для пустой корзины Jackson запишет пустой список
                       String totalAmountCents,
                       String status,
                       String createdAt,
                       String deliveryMethod,
                       String deliveryFeeCents,
                       DeliveryInfoDto deliveryInfo) {
}
