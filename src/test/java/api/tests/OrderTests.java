package api.tests;

import api.model.order.OrderDto;
import api.model.order.OrderRootResponseDto;
import api.model.order.OrdersCollectionResponseDto;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Order;
import api.steps.User;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OrderTests extends BaseTest{

    Order order;

    User user;

    @BeforeEach
    public void setUpSteps() {
        order = new Order(reqSpec, reqOrder, resSpec200);
        user = new User(reqSpec, resSpec200);
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name ="Проверка добавление заказа пользователю {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void addOrder(String email,
                                   String pass, String nameUser){
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto response = order.addOrderUser(getToken.accessToken(), body);
        OrderDto order = response.order();

        assertThat(order).isNotNull();

        assertThat(order.id())
                .as("ID заказа должен быть валидным UUID")
                .isNotNull();

        assertThat(order.userId())
                .as("userId заказа должен совпадать с ID созданного пользователя")
                .isEqualTo(createUser.user().id());

        assertThat(order.status())
                .as("Новый заказ должен иметь статус CREATED")
                .isEqualTo("ORDER_STATUS_CREATED");
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name ="Проверка получения всех заказов пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void getUserOrders(String email,
                                   String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        order.addOrderUser(getToken.accessToken(), body);
        OrdersCollectionResponseDto response = order.getUserOrders(createUser.user().id(), getToken.accessToken());

        assertThat(response)
                .as("Объект коллекции заказов не должен быть null")
                .isNotNull();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name ="Проверка получения заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void getUserOrder(String email,
                         String pass, String nameUser){
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body);
        OrderRootResponseDto response = order.getUserOrderById(addOrder.order().id(), getToken.accessToken());
        assertThat(response).isNotNull();
        assertThat(response.order()).isNotNull();

        OrderDto order = response.order();

        assertThat(order.id())
                .as("ID заказа в ответе должен совпадать с запрашиваемым")
                .isEqualTo(addOrder.order().id());
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name ="Проверка удаления заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void deleteUserOrder(String email,
                             String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body);
        order.deleteOrderById(addOrder.order().id(),  getToken.accessToken()).statusCode(200);
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name ="Проверка отмены заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void cancelUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body);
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
    @ParameterizedTest(name ="Проверка смены статуса заказа пользователя {0}")
    @MethodSource("api.providers.OrderProvider#provideAddOrder")
    public void changeStatusUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = order.addOrderUser(getToken.accessToken(), body);
        Map<String, Object> changeStatus = Map.of(
                "fromStatus", addOrder.order().status(),
                "toStatus", "ORDER_STATUS_PAID"
        );
        OrderRootResponseDto response = order.statusOrderUser(getToken.accessToken(), addOrder.order().id(), changeStatus);

// 1. Верхнеуровневая проверка DTO-ответа
        assertThat(response).as("Ответ сервера не должен быть null").isNotNull();
        assertThat(response.order()).as("Объект order в ответе не должен быть null").isNotNull();

        var orderDto = response.order();

// 2. Ключевая бизнес-проверка перехода статуса
        assertThat(orderDto.status())
                .as("Статус заказа должен измениться на ORDER_STATUS_PAID")
                .isEqualTo("ORDER_STATUS_PAID");

// 3. Проверка идентификаторов (связка заказа и пользователя)
        assertThat(orderDto.id())
                .as("ID заказа в ответе должен совпадать с созданным ранее")
                .isEqualTo(addOrder.order().id());

        assertThat(orderDto.userId())
                .as("ID пользователя в заказе должен совпадать с зарегистрированным")
                .isEqualTo(createUser.user().id());

// 4. Проверка финансовых полей и состава заказа
        assertThat(orderDto.items())
                .as("Список товаров не должен измениться (в данном кейсе пустой)")
                .isEmpty();

        assertThat(orderDto.totalAmountCents())
                .as("Итоговая сумма в центах не должна измениться")
                .isEqualTo("0");

        assertThat(orderDto.deliveryFeeCents())
                .as("Стоимость доставки в центах не должна измениться")
                .isEqualTo("0");

// 5. Проверка параметров доставки
        assertThat(orderDto.deliveryMethod())
                .as("Метод доставки должен остаться DELIVERY_METHOD_PICKUP")
                .isEqualTo("DELIVERY_METHOD_PICKUP");

// 6. Глубокая проверка вложенного объекта deliveryInfo
        assertThat(orderDto.deliveryInfo())
                .as("Блок информации о доставке не должен быть null")
                .isNotNull();

        var deliveryInfo = orderDto.deliveryInfo();

        assertThat(deliveryInfo.city()).as("Город доставки должен быть Москва").isEqualTo("Москва");
        assertThat(deliveryInfo.pickupCode()).as("Код пункта выдачи должен быть MSK-001").isEqualTo("MSK-001");
        assertThat(deliveryInfo.pickupAddress()).as("Адрес пункта выдачи должен совпадать").isEqualTo("Москва, ул. Тверская, 12");
        assertThat(deliveryInfo.workHours()).as("Часы работы пункта выдачи должны совпадать").isEqualTo("10:00–22:00");

// 7. Проверка служебных полей (дата создания)
        assertThat(orderDto.createdAt())
                .as("Дата создания заказа не должна перезаписываться при смене статуса")
                .isEqualTo(addOrder.order().createdAt());

    }
}
