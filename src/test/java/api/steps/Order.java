package api.steps;

import api.model.order.OrderRootResponseDto;
import api.model.order.OrdersCollectionResponseDto;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class Order {

    private final RequestSpecification specUsers;

    private final ResponseSpecification resSpec200;

    private final RequestSpecification specOrder;

    public Order(RequestSpecification specUsers,RequestSpecification specOrder, ResponseSpecification resSpec200) {
        this.specUsers = specUsers;
        this.specOrder = specOrder;
        this.resSpec200 = resSpec200;
    }

    @Step("Отправка запроса создания заказа пользователем")
    public OrderRootResponseDto addOrderUser(String token, Map<String, Object> fields) {
        return given()
                .spec(specOrder)
                .header("Authorization", "Bearer " + token)
                .body(fields)
                .when()
                .post("")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(OrderRootResponseDto.class);
    }

    @Step("Отправка запроса получения всех заказов одного пользователя {userId}")
    public OrdersCollectionResponseDto getUserOrders(String userId, String token) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .when()
                .get("{user_id}/orders")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(OrdersCollectionResponseDto.class);
    }

    @Step("Отправка запроса получения определенного заказа пользователя")
    public OrderRootResponseDto getUserOrderById(String orderId, String token) {
        return given()
                .spec(specOrder)
                .header("Authorization", "Bearer " + token)
                .pathParam("order_id", orderId)
                .when()
                .get("{order_id}")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(OrderRootResponseDto.class);
    }

    @Step("Удаление заказа пользователя")
    public ValidatableResponse deleteOrderById(String orderId, String token) {
        return given()
                .spec(specOrder)
                .header("Authorization", "Bearer " + token)
                .pathParam("order_id", orderId)
                .when()
                .delete("{order_id}")
                .then();
    }

    @Step("Отправка запроса отмены заказа пользователем")
    public OrderRootResponseDto cancelOrderUser(String token, String orderId) {
        return given()
                .spec(specOrder)
                .header("Authorization", "Bearer " + token)
                .pathParam("order_id", orderId)
                .when()
                .post("{order_id}/cancel")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(OrderRootResponseDto.class);
    }

    @Step("Отправка запроса смены статуса заказа пользователем")
    public OrderRootResponseDto statusOrderUser(String token, String orderId, Map<String, Object> fields) {
        return given()
                .spec(specOrder)
                .header("Authorization", "Bearer " + token)
                .pathParam("order_id", orderId)
                .body(fields)
                .when()
                .post("{order_id}/status")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(OrderRootResponseDto.class);
    }
}
