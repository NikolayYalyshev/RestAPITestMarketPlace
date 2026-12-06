package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class UserProvider {

    public static Stream<Arguments> providerUserFromRegister() {
        return Stream.of(Arguments.of("BazLayter@yandex.com", "infinityAndBeyond", "BazLayter"));
    }

}
