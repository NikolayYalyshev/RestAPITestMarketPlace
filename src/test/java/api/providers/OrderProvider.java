package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class OrderProvider {

    public static Stream<Arguments> provideAddOrder() {
        return Stream.of(Arguments.of("SystemOutPrint@yandex.com", "soutln", "SystemOut"));
    }
}
