package api.model.catalog;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record CatalogDto(String id, String name, String description, String priceCents,
int stockQuantity, String brand, String categoryId) {
}
