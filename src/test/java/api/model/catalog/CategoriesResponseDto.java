package api.model.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)

public record CategoriesResponseDto(
         List<CategoryDto> categories) {
}
