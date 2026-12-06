package api.tests;

import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserTests extends BaseTest{

    private User user;

    @BeforeEach
    public void setUpSteps() {
        // Инициализируем Степ-класс перед каждым тестом, передавая specs из BaseTest
        user = new User(reqSpec, resSpec200);
    }

    @DisplayName("Успешное создание пользователя")
    @ParameterizedTest(name = "Создание пользователя {2}")
    @MethodSource("api.providers.UserProvider#providerUserFromRegister")
    public void testAutorizationUser(String mail, String pass, String userName){
        UserResponseDto response = user.registerUser(mail, pass, userName);

        assertAll("Проверка полей профиля пользователя при создании",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешная проверка получения токена пользователя")
    @ParameterizedTest(name = "Токен пользователя")
    @MethodSource("api.providers.UserProvider#providerUserFromRegister")
    public void testGetTokenUser(String email, String password, String userName){

        user.registerUser(email, password, userName);
        TokenResponseDto response = user.getUserToken(email, password);

        assertAll("Проверка получения токена пользователя при создании",
                ()-> assertNotNull(response.accessToken(), "Ошибка данных, токена нет или действие закончилось"));
    }

    @DisplayName("Успешное получение пользоватля")
    @ParameterizedTest(name = "Получение профиля пользователя с ID: {0}")
    @MethodSource("api.providers.UserProvider#providerUserFromRegister")
    public void testGetPublicUserProfile(String email, String password, String userName) {
        UserResponseDto responseUser  = user.registerUser(email, password, userName);

        // 1. Вызываем шаг (RestAssured отрабатывает внутри, возвращая готовый объект)
        UserResponseDto response = user.getUserProfile(responseUser.user().id());

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей профиля пользователя",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешное удаление пользователя")
    @ParameterizedTest(name = "Удаление пользователя с email: {0}")
    @MethodSource("api.providers.UserProvider#providerUserFromRegister")
    public void testCreateAndDeleteUser(String email, String password, String userName) {
        UserResponseDto responseUser = user.registerUser(email, password, userName);
        TokenResponseDto response = user.getUserToken(email, password);
        user.deleteUser(responseUser.user().id(), response.accessToken()).statusCode(200);
    }
}
