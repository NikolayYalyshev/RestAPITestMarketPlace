package api.tests;

import api.model.adress.*;
import api.steps.Address;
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

    @BeforeEach
    public void setUpSteps() {
        address = new Address(reqSpec, reqSpecBase, resSpec200);
    }

    @DisplayName("Товары в корзине успешно получены")
    @ParameterizedTest(name = "Получение товаров пользователя с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerUserAddress")
    public void testGetAddress(String userId, String addressId, String token) {
        AddressResponseDto responseDto = address.getAddress(userId, addressId, token);

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей адреса",
                () -> assertEquals(userId, responseDto.address().userId(), "ID пользователя несовпадает"),
                () -> assertNotNull(responseDto.address(), "Вложенный объект 'address' не должен быть null"),
                () -> assertEquals(addressId, responseDto.address().id(), "Адрес не совпадает")
        );
    }

    @DisplayName("Адрес пользователя успешно получен")
    @ParameterizedTest(name = "Получение адресов")
    @MethodSource("api.providers.AddressProvider#providerUserAddresses")
    public void testGetAddressesUser(String userId, String nameUser, String token) {
        AddressesResponseDto responseDto = address.getAddresses(userId, token);

        // 2. Делаем assertions (проверки) над полями Java-объекта
        // 1. Проверяем, что список вообще пришел
        assertNotNull(responseDto.addresses(), "Список 'addresses' не должен быть null");
        assertFalse(responseDto.addresses().isEmpty(), "Список адресов не должен быть пустым");

// 2. Находим в списке конкретный адрес по его ID (или ID пользователя, если структура иная)
       AddressDTO actualAddress = responseDto.addresses().stream()
                .filter(addr -> userId.equals(addr.userId())) // ищем нужный объект в коллекции
                .findFirst()
                .orElseThrow(() -> new AssertionError("Адрес для пользователя с ID " + userId + " не найден в ответе"));

// 3. Атомарно проверяем все поля найденного адреса
        assertAll("Проверка полей найденного адреса",
                () -> assertEquals(userId, actualAddress.userId(), "ID пользователя не совпадает"),
                () -> assertEquals(nameUser, actualAddress.recipientName(), "Имя пользователя в адресе не совпадает")
        );
    }

    @DisplayName("Адрес пользователя успешно создан ")
    @ParameterizedTest(name = "Создание адреса")
    @MethodSource("api.providers.AddressProvider#providerUserPostAddress")
    public void testCreateEmptyAddress(String userId, String token, String title,
                                       String city,
                                       String street,
                                       String building,
                                       String apartment,
                                       String recipientName,
                                       String phone,
                                       boolean isDefault,
                                       String createdAt) {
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

      AddressResponseDto responseDto = address.postUserAddress(userId,token, allParams);
        assertEquals(userId, responseDto.address().userId(), "Айди юзера не совпадает");
    }

    @DisplayName("Успешное удаление адреса пользователя")
    @ParameterizedTest(name = "Удаление адреса пользователя")
    @MethodSource("api.providers.AddressProvider#providerUserPostAndDeleteAddress")
    public void testCreateAndDeleteAddress(String userId, String token, String title,
                                           String city,
                                           String street,
                                           String building,
                                           String apartment,
                                           String recipientName,
                                           String phone,
                                           boolean isDefault,
                                           String createdAt) {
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
        AddressResponseDto responseDTO = address.postUserAddress(userId,token, allParams);
        address.deleteAddress(responseDTO.address().id(), userId, token).statusCode(200);
    }


    @DisplayName("Успешное удаление адреса пользователя")
    @ParameterizedTest(name = "Удаление адреса пользователя")
    @MethodSource("api.providers.AddressProvider#providerUserPatchAddress")
    public void shouldSuccessfullyPatchAddressStreet(String userId, String token, String title,
                                                     String city,
                                                     String street,
                                                     String building,
                                                     String apartment,
                                                     String recipientName,
                                                     String phone,
                                                     boolean isDefault,
                                                     String createdAt, String changeStreet, String changeApartment) {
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
        AddressResponseDto responseDto = address.postUserAddress(userId,token, allParams);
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
        AddressResponseDto responseAfterChange = address.changeUserAddress(responseDto.address().id(), userId, token, changeParam);
        AddressDTO finalAddress = responseAfterChange.address();

        assertAll("Комплексная проверка PATCH-обновления адреса",
                () -> assertEquals(responseDto.address().id(), finalAddress.id(),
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

    @DisplayName("Адрес пользователя успешно получен")
    @ParameterizedTest(name = "Получение адреса с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerPickupPoint")
    public void testGetPickupPoint(String pickupId, String token) {
        PickupPointResponseDto responseDto = address.getPickupPoint(pickupId, token);

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей адреса",
                () -> assertEquals(pickupId, responseDto.pickupPoint().id(), "ID пункта выдачи не совпадает"),
                () -> assertNotNull(responseDto.pickupPoint(), "Вложенный объект 'address' не должен быть null")
        );
    }


    @DisplayName("Адрес пользователя успешно получен")
    @ParameterizedTest(name = "Получение адреса с ID: {0}")
    @MethodSource("api.providers.AddressProvider#providerPickupPoints")
    public void testGetPickupPoints(String token) {
        PickupPointsListResponseDto responseDto = address.getPickupPoints(token);
        // Извлекаем список для удобства
        List<PickupPointDto> points = responseDto.pickupPoints();

        assertAll("Комплексная проверка коллекции пунктов выдачи",
                // 1. Базовые проверки на заполненность коллекции
                () -> assertNotNull(points, "Список пунктов выдачи не должен быть null"),
                () -> assertFalse(points.isEmpty(), "Список пунктов выдачи не должен быть пустым"),
                () -> assertEquals(5, points.size(), "Количество пунктов выдачи в ответе не совпадает с ожидаемым"),

                // 2. Проверка уникальности (что бэкенд не продублировал элементы)
                () -> {
                    long uniqueIdsCount = points.stream().map(PickupPointDto::id).distinct().count();
                    assertEquals(points.size(), uniqueIdsCount, "В списке присутствуют элементы с дублирующимися ID");
                },

                // 3. Сквозная валидация каждого элемента в списке (бизнес-логика)
                () -> points.forEach(point -> assertAll("Валидация полей отдельного пункта",
                        () -> assertNotNull(point.id(), "ID пункта не должен быть null"),
                        () -> assertNotNull(point.code(), "Код пункта не должен быть null"),
                        () -> assertFalse(point.city().isBlank(), "Город не должен быть пустым"),
                        () -> assertTrue(point.active(), "По умолчанию все возвращаемые пункты должны быть активны (active=true)")
                )),

                // 4. Точечная проверка конкретного (известного) элемента из тестовых данных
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

                // 5. Проверка соответствия формату или правилам (например, все коды должны начинаться на MSK или SPB)
                () -> {
                    boolean allCodesValid = points.stream()
                            .map(PickupPointDto::code)
                            .allMatch(code -> code.startsWith("MSK-") || code.startsWith("SPB-"));
                    assertTrue(allCodesValid, "Некоторые коды пунктов выдачи имеют неверный префикс");
                }
        );
    }

}
