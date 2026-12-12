package api.tests;

import api.model.adress.*;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Address;
import api.steps.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class AdressTests extends BaseTest{

    Address address;
    User user;

    @BeforeEach
    public void setUpSteps() {
        address = new Address(reqSpec, reqSpecBase, resSpec200);
        user = new User(reqSpec);
    }

    @DisplayName("Товары в корзине успешно получены")
    @ParameterizedTest(name = "Получение товаров пользователя с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerUserAddress")
    public void testGetAddress(String email, String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        Map<String, Object> allParams = Map.of(
                "title",  "Дом",
                "city", "Воркута",
                "street", "Воркутинская st",
                "building", "007",
                "apartment", "147",
                "recipientName", "Дэнни",
                "phone", "89001000191",
                "isDefault", true,
                "createdAt", "2026-12-04T00:49:20Z"
        );
        AddressResponseDto addressUser = address.postUserAddress(createUser.user().id(), getToken.accessToken(), allParams);
        AddressResponseDto response = address.getAddress(createUser.user().id(), addressUser.address().id(), getToken.accessToken());

        assertAll("Проверка полей адреса",
                () -> assertEquals(createUser.user().id(), response.address().userId(), "ID пользователя несовпадает"),
                () -> assertNotNull(response.address(), "Вложенный объект 'address' не должен быть null"),
                () -> assertEquals(addressUser.address().id(), response.address().id(), "Адрес не совпадает")
        );
    }

    @DisplayName("Адрес пользователя успешно получен")
    @ParameterizedTest(name = "Получение адресов")
    @MethodSource("api.providers.AddressProvider#providerUserAddresses")
    public void testGetAddressesUser(String email, String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        Map<String, Object> allParams = Map.of(
                "title",  "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", "Расти",
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        address.postUserAddress(createUser.user().id(), getToken.accessToken(), allParams);
        AddressesResponseDto responseDto = address.getAddresses(createUser.user().id(), getToken.accessToken());
        assertNotNull(responseDto.addresses(), "Список 'addresses' не должен быть null");
        assertFalse(responseDto.addresses().isEmpty(), "Список адресов не должен быть пустым");

       AddressDTO actualAddress = responseDto.addresses().stream()
                .filter(addr -> createUser.user().id().equals(addr.userId())) // ищем нужный объект в коллекции
                .findFirst()
                .orElseThrow(() -> new AssertionError("Адрес для пользователя с ID " + createUser.user().id() + " не найден в ответе"));

        assertAll("Проверка полей найденного адреса",
                () -> assertEquals(createUser.user().id(), actualAddress.userId(), "ID пользователя не совпадает"),
                () -> assertEquals(nameUser, actualAddress.recipientName(), "Имя пользователя в адресе не совпадает")
        );
    }

    @DisplayName("Адрес пользователя успешно создан ")
    @ParameterizedTest(name = "Создание адреса")
    @MethodSource("api.providers.AddressProvider#providerUserPostAddress")
    public void testCreateEmptyAddress(String email, String pass, String nameUser,
                                       String title,
                                       String city,
                                       String street,
                                       String building,
                                       String apartment,
                                       String recipientName,
                                       String phone,
                                       boolean isDefault,
                                       String createdAt) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> allParams = Map.of(
                "title", title,
                "city", city,
                "street", street,
                "building", building,
                "apartment", apartment,
                "recipientName", recipientName,
                "phone", phone,
                "isDefault", isDefault,
                "createdAt", createdAt
        );

      AddressResponseDto responseDto = address.postUserAddress(createUser.user().id(), getToken.accessToken(), allParams);
        assertEquals(createUser.user().id(), responseDto.address().userId(), "Айди юзера не совпадает");
    }

    @DisplayName("Успешное удаление адреса пользователя")
    @ParameterizedTest(name = "Удаление адреса пользователя")
    @MethodSource("api.providers.AddressProvider#providerUserPostAndDeleteAddress")
    public void testCreateAndDeleteAddress(String email, String pass, String nameUser,
                                           String title,
                                           String city,
                                           String street,
                                           String building,
                                           String apartment,
                                           String recipientName,
                                           String phone,
                                           boolean isDefault,
                                           String createdAt) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> allParams = Map.of(
                "title", title,
                "city", city,
                "street", street,
                "building", building,
                "apartment", apartment,
                "recipientName", recipientName,
                "phone", phone,
                "isDefault", isDefault,
                "createdAt", createdAt
        );
        AddressResponseDto addAddress = address.postUserAddress(createUser.user().id(), getToken.accessToken(), allParams);
        address.deleteAddress(addAddress.address().id(), createUser.user().id(), getToken.accessToken()).statusCode(200);
    }


    @DisplayName("Успешное изменение адреса пользователя")
    @ParameterizedTest(name = "Изменение адреса пользователя")
    @MethodSource("api.providers.AddressProvider#providerUserPatchAddress")
    public void shouldSuccessfullyPatchAddressStreet(String email, String pass, String nameUser,
                                                     String title,
                                                     String city,
                                                     String street,
                                                     String building,
                                                     String apartment,
                                                     String recipientName,
                                                     String phone,
                                                     boolean isDefault,
                                                     String createdAt,
                                                     String changeStreet,
                                                     String changeApartment) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        Map<String, Object> allParams = Map.of(
                "title", title,
                "city", city,
                "street", street,
                "building", building,
                "apartment", apartment,
                "recipientName", recipientName,
                "phone", phone,
                "isDefault", isDefault,
                "createdAt", createdAt
        );
        AddressResponseDto addAddress = address.postUserAddress(createUser.user().id(), getToken.accessToken(), allParams);
        Map<String, Object> changeParam = Map.of(
                "title", title,
                "city", city,
                "street", changeStreet,
                "building", building,
                "apartment", changeApartment,
                "recipientName", recipientName,
                "phone", phone,
                "isDefault", isDefault,
                "createdAt", createdAt
        );
        AddressResponseDto responseAfterChange = address.changeUserAddress(addAddress.address().id(), createUser.user().id(), getToken.accessToken(), changeParam);
        AddressDTO finalAddress = responseAfterChange.address();

        assertAll("Комплексная проверка PATCH-обновления адреса",
                () -> assertEquals(addAddress.address().id(), finalAddress.id(),
                        "ID адреса должен оставаться неизменным"),
                () -> assertEquals(changeStreet, finalAddress.street(),
                        "Поле 'street' не обновилось на новое значение"),
                () -> assertEquals(changeApartment, finalAddress.apartment(),
                        "Поле 'apartment' не обновилось на новое значение"),
                () -> assertEquals(title, finalAddress.title(),
                        "Поле 'title' было случайно изменено или затерто"),
                () -> assertEquals(city, finalAddress.city(),
                        "Поле 'city' было случайно изменено или затерто"),
                () -> assertEquals(building, finalAddress.building(),
                        "Поле 'building' было случайно изменено или затерто"),
                () -> assertEquals(recipientName, finalAddress.recipientName(),
                        "Поле 'recipientName' было случайно изменено или затерто"),
                () -> assertEquals(phone, finalAddress.phone(),
                        "Поле 'phone' было случайно изменено или затерто"),
                () -> assertEquals(isDefault, finalAddress.isDefault(),
                        "Флаг 'isDefault' был случайно изменен или затерто")
        );
    }

    @DisplayName("Адрес точки выдачи успешно получен")
    @ParameterizedTest(name = "Получение адреса точки выдачи с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerPickupPoint")
    public void testGetPickupPoint(String pickupId, String email, String pass, String nameUser) {
        user.registerUser(email, pass, nameUser, resSpec200);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        PickupPointResponseDto response = address.getPickupPoint(pickupId, getToken.accessToken());

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей адреса",
                () -> assertEquals(pickupId, response.pickupPoint().id(), "ID пункта выдачи не совпадает"),
                () -> assertNotNull(response.pickupPoint(), "Вложенный объект 'address' не должен быть null")
        );
    }


    @DisplayName("Адрес точки выдачи успешно получен")
    @ParameterizedTest(name = "Получение адресов точек выдачи с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerPickupPoints")
    public void testGetPickupPoints(String email, String pass, String nameUser) {
        user.registerUser(email, pass, nameUser, resSpec200);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        PickupPointsListResponseDto response = address.getPickupPoints(getToken.accessToken());
        List<PickupPointDto> points = response.pickupPoints();

        assertAll("Комплексная проверка коллекции пунктов выдачи",
                // 1. Базовые проверки на заполненность коллекции
                () -> assertNotNull(points, "Список пунктов выдачи не должен быть null"),
                () -> assertFalse(points.isEmpty(), "Список пунктов выдачи не должен быть пустым"),
                () -> assertEquals(5, points.size(), "Количество пунктов выдачи в ответе не совпадает с ожидаемым"),

                () -> {
                    long uniqueIdsCount = points.stream().map(PickupPointDto::id).distinct().count();
                    assertEquals(points.size(), uniqueIdsCount, "В списке присутствуют элементы с дублирующимися ID");
                },

                () -> points.forEach(point -> assertAll("Валидация полей отдельного пункта",
                        () -> assertNotNull(point.id(), "ID пункта не должен быть null"),
                        () -> assertNotNull(point.code(), "Код пункта не должен быть null"),
                        () -> assertFalse(point.city().isBlank(), "Город не должен быть пустым"),
                        () -> assertTrue(point.active(), "По умолчанию все возвращаемые пункты должны быть активны (active=true)")
                )),

                () -> {
                    PickupPointDto spbPoint = points.stream()
                            .filter(p -> "SPB-001".equals(p.code()))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Пункт выдачи с кодом SPB-001 не найден в ответе"));

                    assertAll("Проверка полей пункта SPB-001",
                            () -> assertEquals("Санкт-Петербург", spbPoint.city(), "Город для SPB-001 совпадает"),
                            () -> assertEquals("Невский пр-т, 28", spbPoint.address(), "Адрес для SPB-001 совпадает")
                    );
                },

                () -> {
                    boolean allCodesValid = points.stream()
                            .map(PickupPointDto::code)
                            .allMatch(code -> code.startsWith("MSK-") || code.startsWith("SPB-"));
                    assertTrue(allCodesValid, "Некоторые коды пунктов выдачи имеют неверный префикс");
                }
        );
    }

}
