package api.steps;

import api.model.user.LoginRequestDto;
import api.model.user.RegisterRequestDto;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;

public class User {

    private final RequestSpecification reqSpec;

    // Конструктор принимает спецификации из BaseTest
    public User(RequestSpecification reqSpec) {
        this.reqSpec = reqSpec;
    }

    @Step("Регистрация нового пользователя: {name} ({email})")
    public ValidatableResponse registerUser(String email, String password, String name, ResponseSpecification resSpec) {
        return given()
                .spec(reqSpec)
                .body(new RegisterRequestDto(email, password, name))
                .when()
                .post("register")
                .then()
                .spec(resSpec);
    }

    @Step("Отправляем запрос для получения токена пользователя {email}")
    public TokenResponseDto getUserToken(String email, String password, ResponseSpecification resSpec){
        return given()
                .spec(reqSpec)
                .body(new LoginRequestDto(email, password))
                .when()
                .post("login")
                .then()
                .spec(resSpec)
                .extract()
                .as(TokenResponseDto.class);
    }


    @Step("Отправка API запроса для получения профиля пользователя с ID: {userId}")
    public UserResponseDto getUserProfile(String userId, ResponseSpecification resSpec) {
       return given()
                .spec(reqSpec)                 // Базовые настройки (URL, JSON заголовки)
                .pathParam("user_id", userId)  // Подстановка ID в URL
                .when()
                .get("{user_id}")    // Выполнение GET запроса
                .then()
                .spec(resSpec)              // Проверка, что статус строго 200 ОК
                .extract()                     // Извлечение данных
                .as(UserResponseDto.class);    // Превращение JSON в Java-объект (Record)
    }

    @Step("Удаление пользователя с ID: {userId}")
    public ValidatableResponse deleteUser(String userId, String token, ResponseSpecification resSpec) {
        return given()
                .spec(reqSpec)
                .header("Authorization", "Bearer " + token)
                .pathParam("id", userId)
                .when()
                .delete("{id}")
                .then()
                .spec(resSpec);
    }
}
