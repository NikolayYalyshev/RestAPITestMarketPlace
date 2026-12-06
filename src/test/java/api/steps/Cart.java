package api.steps;

import api.model.Cart.CartResponseDto;
import io.qameta.allure.Step;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class Cart {

    private final RequestSpecification specUsers;

    private final ResponseSpecification resSpec200;

    public Cart(RequestSpecification specUsers, ResponseSpecification resSpec200) {
        this.specUsers = specUsers;
        this.resSpec200 = resSpec200;
    }

    @Step("Отправка API запроса для получения товар пользователя добавленных в карзину")
    public CartResponseDto getOrders(String userId, String token) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .when()
                .get("{user_id}/cart")
                .then()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для добавления товара пользователя в карзину")
    public CartResponseDto addItemInCart(String userId, String token, Map<String, Object> fields) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("{user_id}/cart/items")
                .then()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для удаления товара {productId} пользователя из корзины")
    public CartResponseDto deleteItem(String userId, String token, String productId) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .pathParam("product_id", productId)
                .when()
                .delete("{user_id}/cart/items/{product_id}")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для удаления всех товаров пользователя из корзины")
    public CartResponseDto deleteItems(String userId, String token) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .when()
                .delete("{user_id}/cart")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для добавления промокода к товарам")
    public CartResponseDto addPromoInCart(String userId, String token, Map<String, Object> fields) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("{user_id}/cart/promocode")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для удаления промокода из корзины")
    public CartResponseDto deletePromoInCart(String userId, String token) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .when()
                .delete("{user_id}/cart/promocode")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(CartResponseDto.class);
    }
}
