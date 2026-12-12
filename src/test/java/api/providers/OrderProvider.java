package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class OrderProvider {

    public static Stream<Arguments> provideAddOrder() {
        return Stream.of(Arguments.of("LennyCole@yandex.com", "LondonGangster", "Lenny"));
    }

    public static Stream<Arguments> provideGetUserOrders() {
        return Stream.of(Arguments.of("Archie@google.com", "rightHand", "Archie"));
    }

    public static Stream<Arguments> provideGetOneOrder() {
        return Stream.of(Arguments.of("One.Two@google.com", "LeaderScammers", "Gerard"));
    }

    public static Stream<Arguments> provideDeleteOrder() {
        return Stream.of(Arguments.of("Mumbler@Rumbler.com", "GangsterNigga", "Idris"));
    }

    public static Stream<Arguments> provideRepeatDeleteOrder() {
        return Stream.of(Arguments.of("Stella@Rumbler.com", "highlyPaidAccountant", "Stella"));
    }

    public static Stream<Arguments> provideReceivingRemoteOrder() {
        return Stream.of(Arguments.of("Mikey@Gmail.com", "musicProducer", "Mikey"));
    }

    public static Stream<Arguments> provideCancelOrder() {
        return Stream.of(Arguments.of("HandsomeBob@mail.ru", "GayEveryDay", "Tom"));
    }

    public static Stream<Arguments> provideStatusOrder() {
        return Stream.of(Arguments.of("JohnnyPound@google.com", "RockNRoller", "Johnny"));
    }

    public static Stream<Arguments> providerCheckingMissingOrders() {
        return Stream.of(Arguments.of("Tank@google.com", "TankInHammer", "Tank"));
    }

    public static Stream<Arguments> providerPaidCourierDelivery() {
        return Stream.of(Arguments.of("Roman@google.com", "musicProducer", "Roman"));
    }

    public static Stream<Arguments> providerFreeCourierDelivery() {
        return Stream.of(Arguments.of("Witch@google.com", "chiefBone", "Witch"));
    }

    public static Stream<Arguments> providerCourierDeliveryWithoutAddress() {
        return Stream.of(Arguments.of("Telegraph@google.com", "friendJohnny", "Telegraph"));
    }

    public static Stream<Arguments> providerfreeShippingWhenDiscount() {
        return Stream.of(Arguments.of("HandsomeBob@google.com", "Handsome", "Bob"));
    }
}
