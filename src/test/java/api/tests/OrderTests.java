package api.tests;

import api.model.adress.AddressResponseDto;
import api.model.order.*;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Address;
import api.steps.Cart;
import api.steps.Order;
import api.steps.User;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTests extends BaseTest {

    Order order;

    User user;

    Address address;

    Cart cart;

    @BeforeEach
    public void setUpSteps() {
        order = new Order(reqSpec, reqOrder, resSpec200);
        user = new User(reqSpec);
        address = new Address(reqSpec, reqSpecBase, resSpec200);
        cart = new Cart(reqSpec, resSpec200);
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка добавление заказа пользователю {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void addOrder(String email,
                         String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        ErrorOrderDto response = order.addOrderUser(getToken.accessToken(), body, recSpec400).extract().as(ErrorOrderDto.class);
        assertThat(response.message()).isEqualTo("Заказ без товаров не может быть создан");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка получения всех заказов пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideGetUserOrders")
    public void getUserOrders(String email,
                              String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        order.addOrderUser(getToken.accessToken(), body, resSpec200);
        OrdersCollectionResponseDto response = order.getUserOrders(createUser.user().id(), getToken.accessToken(), resSpec200)
                .extract().as(OrdersCollectionResponseDto.class);
        assertThat(response)
                .as("Объект коллекции заказов не должен быть null")
                .isNotNull();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка получения заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideGetOneOrder")
    public void getUserOrder(String email,
                             String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        OrderRootResponseDto response = order.getUserOrderById(addOrder.order().id(), getToken.accessToken(), resSpec200)
                .extract().as(OrderRootResponseDto.class);
        assertThat(response).isNotNull();
        assertThat(response.order()).isNotNull();
        OrderDto order = response.order();
        assertThat(order.id())
                .as("ID заказа в ответе должен совпадать с запрашиваемым")
                .isEqualTo(addOrder.order().id());
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка удаления заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideDeleteOrder")
    public void deleteUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        order.deleteOrderById(addOrder.order().id(), getToken.accessToken(), resSpec200);
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка повторного удаления одного заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideRepeatDeleteOrder")
    public void repeatDeleteUserOrder(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        order.deleteOrderById(addOrder.order().id(), getToken.accessToken(), resSpec200);
        ErrorOrderDto response = order.deleteOrderById(addOrder.order().id(), getToken.accessToken(), recSpec404)
                .extract().as(ErrorOrderDto.class);
        assertEquals(5, response.code(), "код ошибки должен быть равен 5 (NotFound)"
        );

        assertEquals(
                "заказ не найден", response.message(), "Сообщение об ошибке должно быть 'заказ не найден'"
        );

        assertTrue(
                response.details() == null || response.details().isEmpty(), "Список details должен быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка просмотра удаленого заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideReceivingRemoteOrder")
    public void receivingRemoteOrder(String email,
                                     String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        order.deleteOrderById(addOrder.order().id(), getToken.accessToken(), resSpec200);
        ErrorOrderDto response = order.getUserOrderById(addOrder.order().id(), getToken.accessToken(), recSpec404)
                .extract().as(ErrorOrderDto.class);
        assertEquals(
                5,
                response.code(),
                "Код ошибки должен быть равен 5 (NotFound) при попытке просмотра удаленного заказа"
        );
        assertEquals(
                "заказ не найден",
                response.message(),
                "Сообщение об ошибке должно быть 'заказ не найден'"
        );
        assertTrue(
                response.details() == null || response.details().isEmpty(),
                "Список details должен быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка отмены заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideCancelOrder")
    public void cancelUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        OrderRootResponseDto response = order.cancelOrderUser(getToken.accessToken(), addOrder.order().id());
        assertEquals(addOrder.order().id(), response.order().id(),
                "ID заказа в ответе должен совпадать с ID отменяемого заказа");
        assertEquals("ORDER_STATUS_CANCELLED", response.order().status(),
                "Статус заказа должен измениться на CANCELLED");
        assertEquals(createUser.user().id(), response.order().userId(),
                "ID пользователя в заказе не должен измениться после отмены");
        assertNotNull(response.order().createdAt(),
                "Дата обновления заказа должна быть заполнена");
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка смены статуса заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideStatusOrder")
    public void changeStatusUserOrder(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body, resSpec200)
                .extract().as(OrderRootResponseDto.class);
        Map<String, Object> changeStatus = Map.of(
                "fromStatus", addOrder.order().status(),
                "toStatus", "ORDER_STATUS_PAID"
        );
        OrderRootResponseDto response = order.statusOrderUser(getToken.accessToken(), addOrder.order().id(), changeStatus);
        assertThat(response).as("Ответ сервера не должен быть null").isNotNull();
        assertThat(response.order()).as("Объект order в ответе не должен быть null").isNotNull();

        var orderDto = response.order();
        assertThat(orderDto.status())
                .as("Статус заказа должен измениться на ORDER_STATUS_PAID")
                .isEqualTo("ORDER_STATUS_PAID");

        assertThat(orderDto.id())
                .as("ID заказа в ответе должен совпадать с созданным ранее")
                .isEqualTo(addOrder.order().id());
        assertThat(orderDto.userId())
                .as("ID пользователя в заказе должен совпадать с зарегистрированным")
                .isEqualTo(createUser.user().id());

        assertThat(orderDto.items())
                .as("Список товаров не должен измениться (в данном кейсе пустой)")
                .isEmpty();
        assertThat(orderDto.totalAmountCents())
                .as("Итоговая сумма в центах не должна измениться")
                .isEqualTo("0");
        assertThat(orderDto.deliveryFeeCents())
                .as("Стоимость доставки в центах не должна измениться")
                .isEqualTo("0");

        assertThat(orderDto.deliveryMethod())
                .as("Метод доставки должен остаться DELIVERY_METHOD_PICKUP")
                .isEqualTo("DELIVERY_METHOD_PICKUP");

        assertThat(orderDto.deliveryInfo())
                .as("Блок информации о доставке не должен быть null")
                .isNotNull();

        var deliveryInfo = orderDto.deliveryInfo();
        assertThat(deliveryInfo.city()).as("Город доставки должен быть Москва").isEqualTo("Москва");
        assertThat(deliveryInfo.pickupCode()).as("Код пункта выдачи должен быть MSK-001").isEqualTo("MSK-001");
        assertThat(deliveryInfo.pickupAddress()).as("Адрес пункта выдачи должен совпадать").isEqualTo("Москва, ул. Тверская, 12");
        assertThat(deliveryInfo.workHours()).as("Часы работы пункта выдачи должны совпадать").isEqualTo("10:00–22:00");

        assertThat(orderDto.createdAt())
                .as("Дата создания заказа не должна перезаписываться при смене статуса")
                .isEqualTo(addOrder.order().createdAt());
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка запроса на проверку отсуствующих заказов {0}")
    @MethodSource("api.providers.OrderProvider#providerCheckingMissingOrders")
    public void checkingMissingOrders(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        ErrorOrderDto response = order.getUserOrders(createUser.user().id(), getToken.accessToken(), recSpec400)
                .extract().as(ErrorOrderDto.class);
        org.assertj.core.api.Assertions.assertThat(response)
                .withFailMessage("Ответ от сервера пустой")
                .isNotNull();
        org.assertj.core.api.Assertions.assertThat(response.code())
                .withFailMessage("Ожидался внутренний код ошибки 400, но пришел %s", response.code())
                .isEqualTo(400);
        org.assertj.core.api.Assertions.assertThat(response.message())
                .withFailMessage("Текст сообщения об ошибке не совпадает")
                .isEqualTo("заказы не найдены");
        org.assertj.core.api.Assertions.assertThat(response.details())
                .isEmpty();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("api.providers.OrderProvider#providerPaidCourierDelivery")
    public void checkingPaidCourierDelivery(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = address.postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440001",
                "quantity", 2
        );
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), product, resSpec200);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), bodyOrder, resSpec200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();
        long expectedTotalAmount = computedSubtotal + 29900;

        assertEquals(
                "DELIVERY_METHOD_COURIER",
                orderInfo.deliveryMethod(),
                "Метод доставки в заказе должен быть DELIVERY_METHOD_COURIER"
        );

        assertEquals(
                29900,
                actualDeliveryFee,
                "Стоимость курьерской доставки для данного сабтотала должна составлять 29900 центов"
        );

        assertEquals(
                expectedTotalAmount,
                actualTotalAmount,
                "Итоговая сумма заказа (totalAmountCents) рассчитана неверно"
        );

        assertFalse(
                orderInfo.deliveryInfo().addressLine().isEmpty(),
                "Поле addressLine в информации о доставке не должно быть пустым"
        );

    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("api.providers.OrderProvider#providerFreeCourierDelivery")
    public void checkingFreeCourierDelivery(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = address.postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440006",
                "quantity", 2
        );
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), product, resSpec200);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), bodyOrder, resSpec200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();

        assertTrue(computedSubtotal >= 500000, "Тест настроен неверно: сабтотал товаров (" + computedSubtotal + ") меньше 500000 центов"
        );

        assertEquals(0, actualDeliveryFee, "При сабтотале ≥ 500000 центов курьерская доставка должна быть бесплатной (0 центов)"
        );

        assertEquals(computedSubtotal, actualTotalAmount, "Итоговая сумма заказа (totalAmountCents) должна быть равна сабтоталу товаров, так как доставка бесплатна"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка возможности создать заказ без адреса доставки {0}")
    @MethodSource("api.providers.OrderProvider#providerCourierDeliveryWithoutAddress")
    public void courierDeliveryWithoutAddress(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440006",
                "quantity", 1
        );
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), product, resSpec200);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER"

        );
        ErrorOrderDto response = order.addOrderUser(getToken.accessToken(), bodyOrder, recSpec400)
                .extract().as(ErrorOrderDto.class);

       assertEquals(3, response.code(), "Код ошибки должен быть равен 3 (InvalidArgument)"
        );

        assertEquals("address_id обязателен для курьерской доставки", response.message(), "Текст сообщения об ошибке не совпадает с ожидаемым"
        );

        assertTrue(response.details() == null || response.details().isEmpty(), "Список details должен быть пустым"
        );
    }



    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("api.providers.OrderProvider#providerfreeShippingWhenDiscount")
    public void freeShippingWhenDiscountIsApplied(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = address.postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440019",
                "quantity", 3
        );
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), product, resSpec200);

        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200);

        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), bodyOrder, resSpec200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();

        assertTrue(computedSubtotal >= 500000, "Тест настроен неверно: сабтотал товаров (" + computedSubtotal + ") меньше 500000 центов"
        );

        assertEquals(0, actualDeliveryFee, "Доставка должна быть бесплатной, так как сабтотал товаров (" + computedSubtotal + ") ≥ 500000 центов"
        );

        assertEquals(computedSubtotal, actualTotalAmount, "Итоговая сумма заказа должна быть равна сабтоталу товаров. Промокод из корзины не должен переноситься на заказ!"
        );

        assertEquals("DELIVERY_METHOD_COURIER", orderInfo.deliveryMethod(), "Метод доставки в заказе должен быть DELIVERY_METHOD_COURIER"
        );

    }
}