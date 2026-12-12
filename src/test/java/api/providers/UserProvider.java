package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class UserProvider {

    public static Stream<Arguments> providerUserFromRegister() {
        return Stream.of(Arguments.of("BazLayter@yandex.com", "infinityAndBeyond", "BazLayter"));
    }

    public static Stream<Arguments> providerGetUserToken() {
        return Stream.of(Arguments.of("SheriffWoody@Google.com", "snakeInBoot", "SheriffWoody"));
    }

    public static Stream<Arguments> providerGetUserProfile() {
        return Stream.of(Arguments.of("Mr.PotatoHead@Google.com", "anInscriptionMyBox", "PotatoHead"));
    }

    public static Stream<Arguments> providerDeleteUser() {
        return Stream.of(Arguments.of("sergeant@Yahoo.com", "goodFighter", "Sergeant"));
    }

    public static Stream<Arguments> providerNegativeRegister() {
        return Stream.of(Arguments.of("dfvfdfd", "dfvdfv", "dfvdfv"));
    }

    public static Stream<Arguments> providerNegativeEmptyValues() {
        return Stream.of(Arguments.of("  ", "  ", "  "));
    }

    public static Stream<Arguments> providerNegativeDeleteAnotherUser() {
        return Stream.of(Arguments.of("Jessie@Gmail.com", "Heehaw", "Jessie", "Hamm@Yandex.ru", "cretinosaur", "Hamm"));
    }

    public static Stream<Arguments> providerDeleteUserWithActiveOrder() {
        return Stream.of(Arguments.of("aliens@Yahoo.com", "fuckEarth", "aliens"));
    }
}
