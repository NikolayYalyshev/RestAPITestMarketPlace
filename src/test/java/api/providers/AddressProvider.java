package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class AddressProvider {

    public static Stream<Arguments> providerUserAddress() {
        return Stream.of(Arguments.of("DannyOcean@Google.com",
                "brainsGang",
                "Дэнни"));
    }

    public static Stream<Arguments> providerUserAddresses() {
        return Stream.of(Arguments.of("RustyRyan@Google.com",
                "rightHandOcean",
                "Расти"));
    }

    public static Stream<Arguments> providerUserPostAddress() {
        return Stream.of(Arguments.of( "LinusCaldwell@Yandex.ru", "pickpocket", "Лайнус",
                "Дом",
                "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z"));
    }

    public static Stream<Arguments> providerUserPostAndDeleteAddress() {
        return Stream.of(Arguments.of("ReubenTishkoff@Yandex.ru", "TeamSponsor", "Рубен",
                "Дом",
                "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z"));
    }

    public static Stream<Arguments> providerUserPatchAddress() {
        return Stream.of(Arguments.of("BasherTarot@Yandex.ru", "Saboteur", "Бэшер",
                "Дом",
                "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z",
                "Минск",
                "121"));
    }

    public static Stream<Arguments> providerPickupPoint() {
        return Stream.of(Arguments.of("660e8400-e29b-41d4-a716-446655440002",
                "SolBloom@Yandex.ru", "ElderlyConArtist", "Сол"));
    }

    public static Stream<Arguments> providerPickupPoints() {
        return Stream.of(Arguments.of(
                "FrankCatton@Rambler.ru", "FormerCroupier", "Фрэнк"));
    }

}
