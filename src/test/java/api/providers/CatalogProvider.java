package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class CatalogProvider {

    public static Stream<Arguments> providerCatalog() {
        return Stream.of(Arguments.of("550e8400-e29b-41d4-a716-446655440039", "nvidia"));
    }

    public static Stream<Arguments> providerErrorCatalog() {
        return Stream.of(Arguments.of("590e8400-e29b-41d4-a716-446655440004"));
    }

    public static Stream<Arguments> providerCatalogWithParamBrand() {
        return Stream.of(Arguments.of("apple", 10));
    }

    public static Stream<Arguments> providerCatalogWithAllParam() {
        return Stream.of(Arguments.of(10, "apple", 24900, 150000, "iphone", "price_asc"));
    }

    public static Stream<Arguments> providerCategory() {
        return Stream.of(Arguments.of("770e8400-e29b-41d4-a716-446655440004", "Гаджеты"));
    }
}
