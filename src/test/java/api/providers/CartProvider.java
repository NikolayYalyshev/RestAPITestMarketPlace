package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class CartProvider {

    public static Stream<Arguments> providerGetOrder() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut"));
    }

    public static Stream<Arguments> providerAddItemsUserCart() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut", "550e8400-e29b-41d4-a716-446655440001", 3));
    }

    public static Stream<Arguments> providerDeleteItemsUserCart() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut", "550e8400-e29b-41d4-a716-446655440001", 3, "550e8400-e29b-41d4-a716-446655440011", 2));
    }

    public static Stream<Arguments> providerAddPromo() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> provideDeletePromo() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut", "550e8400-e29b-41d4-a716-446655440048", 10));
    }

}
