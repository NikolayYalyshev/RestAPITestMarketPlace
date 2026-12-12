package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class CartProvider {

    public static Stream<Arguments> providerGetOrder() {
        return Stream.of(Arguments.of("BoJackHorseman@MyEmail.com", "igogogo", "BoJack"));
    }

    public static Stream<Arguments> providerAddItemsUserCart() {
        return Stream.of(Arguments.of("DianeNguyen@yandex.com", "NguyenBro", "DianeNguyen", "550e8400-e29b-41d4-a716-446655440001", 3));
    }

    public static Stream<Arguments> providerDeleteItemsUserCart() {
        return Stream.of(Arguments.of("PrincessCarolyn@yandex.com", "AgentBoJack", "PrincessCarolyn", "550e8400-e29b-41d4-a716-446655440001", 3, "550e8400-e29b-41d4-a716-446655440011", 2));
    }

    public static Stream<Arguments> providerAddPromo() {
        return Stream.of(Arguments.of("ToddChavez@yandex.com", "UnemployedMan", "Todd", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> providerDeletePromo() {
        return Stream.of(Arguments.of("Tarantulino@yandex.com", "SpiderMan", "Tarantulino", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> provideNotMoreItems() {
        return Stream.of(Arguments.of("Mr.UnderTail@yandex.com", "DianeHusband", "UnderTail", "550e8400-e29b-41d4-a716-446655440010"));
    }

    public static Stream<Arguments> providerCleanPromoWithDeleteItems() {
        return Stream.of(Arguments.of("SaraLinn@yandex.com", "exgirlfriend", "SaraLinn", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> providerAddInvalidPromo() {
        return Stream.of(Arguments.of("HarbKassak@yandex.com", "showrunner", "HarbKassak", "550e8400-e29b-41d4-a716-446655440036", 1, "save"),
                Arguments.of("JydaMannoydog@yandex.com", "assist", "JydaMannoydog", "550e8400-e29b-41d4-a716-446655440036", 1, "GOODLUCKTOTHEDACHA"));
    }

    public static Stream<Arguments> providerFinalCost() {
        return Stream.of(Arguments.of("SaraLinn@yandex.com", "exgirlfriend", "SaraLinn", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> providerWorkWithoutToken() {
        return Stream.of(Arguments.of("SharlottaCarsone@yandex.com", "oldfriend", "SharlottaCarsone", "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> providerSomeoneElseUserId() {
        return Stream.of(Arguments.of("PinkiPenguin@yandex.com", "unsuccessfulPublisher", "PinkiPenguin",
                "VandaPirse@yandex.com", "headChannel", "VandaPirse",
                "550e8400-e29b-41d4-a716-446655440036", 1));
    }

    public static Stream<Arguments> providerComboProductsInCart() {
        return Stream.of(Arguments.of("JonnyFynt@yandex.com", "rockArtist", "JonnyFynt",
                "550e8400-e29b-41d4-a716-446655440001", 1, "550e8400-e29b-41d4-a716-446655440031", 1 ));
    }

    public static Stream<Arguments> providerNotPartComboSet() {
        return Stream.of(Arguments.of("Witch@yandex.com", "LennyColeHenchman", "Witch",
                "550e8400-e29b-41d4-a716-446655440007", 1, "550e8400-e29b-41d4-a716-446655440031", 1 ));
    }

    public static Stream<Arguments> providerDiscountWithPromoAndComboItems() {
        return Stream.of(Arguments.of("JonnyFynt@yandex.com", "rockArtist", "JonnyFynt",
                "550e8400-e29b-41d4-a716-446655440001", 1, "550e8400-e29b-41d4-a716-446655440031", 1 ));
    }
}
