package api.tests;

import api.model.user.ErrorResponse;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Cart;
import api.steps.Order;
import api.steps.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.assertj.core.api.Assertions.assertThat;

public class UserTests extends BaseTest{

    private User user;
    private Cart cart;
    private Order order;

    @BeforeEach
    public void setUpSteps() {
        // Инициализируем Степ-класс перед каждым тестом, передавая specs из BaseTest
        user = new User(reqSpec);
        cart = new Cart(reqSpec, resSpec200);
        order = new Order(reqSpec, reqOrder, resSpec200);
    }

    @DisplayName("Успешное создание пользователя")
    @ParameterizedTest(name = "Создание пользователя {2}")
    @MethodSource("api.providers.UserProvider#providerUserFromRegister")
    public void testAutorizationUser(String mail, String pass, String userName){
        UserResponseDto response = user.registerUser(mail, pass, userName, resSpec200).extract()
                .as(UserResponseDto.class);
        assertAll("Проверка полей профиля пользователя при создании",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешная проверка получения токена пользователя")
    @ParameterizedTest(name = "Токен пользователя")
    @MethodSource("api.providers.UserProvider#providerGetUserToken")
    public void testGetTokenUser(String email, String password, String userName){
        user.registerUser(email, password, userName, resSpec200);
        TokenResponseDto response = user.getUserToken(email, password, resSpec200);
        assertAll("Проверка получения токена пользователя при создании",
                ()-> assertNotNull(response.accessToken(), "Ошибка данных, токена нет или действие закончилось"));
    }

    @DisplayName("Успешное получение пользоватля")
    @ParameterizedTest(name = "Получение профиля пользователя с ID: {0}")
    @MethodSource("api.providers.UserProvider#providerGetUserProfile")
    public void testGetPublicUserProfile(String email, String password, String userName) {
        UserResponseDto responseUser  = user.registerUser(email, password, userName, resSpec200).extract()
                .as(UserResponseDto.class);
        UserResponseDto response = user.getUserProfile(responseUser.user().id(), resSpec200);
        assertAll("Проверка полей профиля пользователя",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешное удаление пользователя")
    @ParameterizedTest(name = "Удаление пользователя с email: {0}")
    @MethodSource("api.providers.UserProvider#providerDeleteUser")
    public void testCreateAndDeleteUser(String email, String password, String userName) {
        UserResponseDto responseUser = user.registerUser(email, password, userName, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto response = user.getUserToken(email, password, resSpec200);
        user.deleteUser(responseUser.user().id(), response.accessToken(), resSpec200);
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Создание пользователя с невалидными значениями с email: {0}")
    @MethodSource("api.providers.UserProvider#providerNegativeRegister")
    public void negativeRegisterUser(String email, String password, String userName){
        ErrorResponse response = user.registerUser(email, password, userName, recSpec400).extract()
                .as(ErrorResponse.class);
        assertThat(response.message()).isEqualTo("protо: (line 1:10): invalid value for string field email: "+email+" \"");
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Создание пользователя с невалидными значениями с email: {0}")
    @MethodSource("api.providers.UserProvider#providerNegativeEmptyValues")
    public void registerWithEmptyValues(String email, String password, String userName){
        ErrorResponse response = user.registerUser(email, password, userName, recSpec400).extract()
                .as(ErrorResponse.class);
        assertThat(response.message()).isEqualTo("email и password обязательны");
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Удаление пользователя по непренадлежащему токену: {0}")
    @MethodSource("api.providers.UserProvider#providerNegativeDeleteAnotherUser")
    public void negativeDeleteAnotherUser(String emailUserOne, String passUserOne, String nameUserOne,
                                          String emailUserTwo, String passUserTwo, String nameUserTwo){
        UserResponseDto userOne = user.registerUser(emailUserOne, passUserOne, nameUserOne, resSpec200).extract()
                .as(UserResponseDto.class);
        user.registerUser(emailUserTwo, passUserTwo, nameUserTwo, resSpec200);
        TokenResponseDto tokenUserTwo = user.getUserToken(emailUserTwo, passUserTwo, resSpec200);
        ErrorResponse response = user.deleteUser(userOne.user().id(), tokenUserTwo.accessToken(), resSpec403).extract().as(ErrorResponse.class);
        assertThat(response.message()).isEqualTo("user_id не совпадает с токеном");
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "удаление пользователя с активным заказом с email: {0}")
    @MethodSource("api.providers.UserProvider#providerDeleteUserWithActiveOrder")
    public void deleteUserWithActiveOrder(String email, String password, String userName){
        UserResponseDto createUser = user.registerUser(email, password, userName, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, password, resSpec200);
        Map<String, Object> items = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440001",
                "quantity", 3
        );
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), items, resSpec200);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        order.addOrderUser(getToken.accessToken(), body, resSpec200);
        ErrorResponse response = user.deleteUser(createUser.user().id(), getToken.accessToken(), recSpec400).extract().as(ErrorResponse.class);
        assertThat(response.message()).isEqualTo("нельзя удалить пользователя с активными заказами");
    }


}
