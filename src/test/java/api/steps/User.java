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
    private final ResponseSpecification resSpec200;

    // Конструктор принимает спецификации из BaseTest
    public User(RequestSpecification reqSpec, ResponseSpecification resSpec200) {
        this.reqSpec = reqSpec;
        this.resSpec200 = resSpec200;
    }

    @Step("Регистрация нового пользователя: {name} ({email})")
    public UserResponseDto registerUser(String email, String password, String name) {
        return given()
                .spec(reqSpec)
                .body(new RegisterRequestDto(email, password, name))
                .when()
                .post("register")
                .then()
                .spec(resSpec200)
                .extract()
                .as(UserResponseDto.class);
    }

    @Step("Отправляем запрос для получения токена пользователя {email}")
    public TokenResponseDto getUserToken(String email, String password){
        return given()
                .spec(reqSpec)
                .body(new LoginRequestDto(email, password))
                .when()
                .post("login")
                .then()
                .spec(resSpec200)
                .extract()
                .as(TokenResponseDto.class);
    }


    @Step("Отправка API запроса для получения профиля пользователя с ID: {userId}")
    public UserResponseDto getUserProfile(String userId) {
       return given()
                .spec(reqSpec)                 // Базовые настройки (URL, JSON заголовки)
                .pathParam("user_id", userId)  // Подстановка ID в URL
                .when()
                .get("{user_id}")    // Выполнение GET запроса
                .then()
                .spec(resSpec200)              // Проверка, что статус строго 200 ОК
                .extract()                     // Извлечение данных
                .as(UserResponseDto.class);    // Превращение JSON в Java-объект (Record)
    }

    @Step("Удаление пользователя с ID: {userId}")
    public ValidatableResponse deleteUser(String userId, String token) {
        return given()
                .spec(reqSpec)
                .header("Authorization", "Bearer " + token)
                .pathParam("id", userId)
                .when()
                .delete("{id}")
                .then();
    }
}
