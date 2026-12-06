package api.steps;

import api.model.adress.AddressResponseDto;
import api.model.adress.AddressesResponseDto;
import api.model.adress.PickupPointResponseDto;
import api.model.adress.PickupPointsListResponseDto;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class Address {

    private final RequestSpecification specUsers;

    private final RequestSpecification RequestSpecBase;
    private final ResponseSpecification resSpec200;

    public Address(RequestSpecification specUsers,RequestSpecification RequestSpecBase, ResponseSpecification resSpec200) {
        this.specUsers = specUsers;
        this.RequestSpecBase = RequestSpecBase;
        this.resSpec200 = resSpec200;
    }

    @Step("Выплняем запрос на поиск определнного адреса пользователя по ID {addressId}")
    public AddressResponseDto getAddress(String userId, String addressId, String token){
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("userId", userId)
                .pathParam("addressId", addressId)
                .when()
                .get("/{userId}/addresses/{addressId}")
                .then()
                .spec(resSpec200)
                .extract()
                .as(AddressResponseDto.class);
    }

    @Step("Выплняем запрос на поиск адресов пользователя")
    public AddressesResponseDto getAddresses(String userId, String token){
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("userId", userId)
                .when()
                .get("/{userId}/addresses")
                .then()
                .spec(resSpec200)
                .extract()
                .as(AddressesResponseDto.class);
    }

    @Step("Отправляем запрос для добавления нового адреса пользователя")
    public AddressResponseDto postUserAddress(String userId,String token, Map<String, Object> fields) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .body(fields) // Передаем DTO напрямую
                .when()
                .post("/{user_id}/addresses") // Заменил эндпоинт "login" на более логичный для адресов
                .then()
                .spec(resSpec200)
                .extract()
                .as(AddressResponseDto.class);
    }

    @Step("Удаление адреса пользователя с ID: {userId}")
    public ValidatableResponse deleteAddress(String addressId,String userId, String token) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .pathParam("address_id", addressId)
                .when()
                .delete("/{user_id}/addresses/{address_id}")
                .then();
    }

    @Step("Отправляем PATCH запрос для частичного обновления адреса")
    public AddressResponseDto changeUserAddress(String addressId,String userId, String token, Map<String, Object> fields) {
        return given()
                .spec(specUsers)
                .header("Authorization", "Bearer " + token)
                .pathParam("user_id", userId)
                .pathParam("address_id", addressId)
                .body(fields)
                .when()
                .patch("/{user_id}/addresses/{address_id}")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(AddressResponseDto.class);
    }

    @Step("Отправляем GET запрос для  получения информации об одном пункте выдачи с id {pickupId}")
    public PickupPointResponseDto getPickupPoint(String pickupId, String token) {
        return given()
                .spec(RequestSpecBase)
                .header("Authorization", "Bearer " + token)
                .pathParam("pickup_point_id", pickupId)
                .when()
                .get("/pickup-points/{pickup_point_id}")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(PickupPointResponseDto.class);
    }

    @Step("Отправляем GET запрос для  получения пунктов выдачи")
    public PickupPointsListResponseDto getPickupPoints(String token) {
        return given()
                .spec(RequestSpecBase)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/pickup-points")
                .then()
                .log().all()
                .spec(resSpec200)
                .extract()
                .as(PickupPointsListResponseDto.class);
    }
}
