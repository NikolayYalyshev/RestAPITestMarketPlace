package api.model.catalog;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CatalogResponseDto(CatalogDto product) {
}
