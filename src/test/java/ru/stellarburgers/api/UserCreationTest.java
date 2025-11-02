package ru.stellarburgers.api;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertTrue;

@DisplayName("Тесты создания пользователя")
public class UserCreationTest extends BaseApiTest {

    private UserClient userClient;
    private String accessToken;

    @Before
    public void setUp() {
        super.setUp();
        userClient = new UserClient();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void testCreateUniqueUser() {
        User user = new User(
                "unique_user_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "TestUser"
        );

        Response response = userClient.createUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = response.then().extract().path("accessToken");
        assertTrue("Access token должен быть получен", accessToken != null && !accessToken.isEmpty());
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void testCreateDuplicateUser() {
        User user = new User(
                "duplicate_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "TestUser"
        );

        // Создаем пользователя первый раз
        Response firstResponse = userClient.createUser(user);
        accessToken = firstResponse.then().extract().path("accessToken");

        // Пытаемся создать того же пользователя второй раз
        Response secondResponse = userClient.createUser(user);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля email")
    public void testCreateUserWithoutEmail() {
        User user = new User(
                null,
                "password123",
                "TestUser"
        );

        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля password")
    public void testCreateUserWithoutPassword() {
        User user = new User(
                "user_" + System.currentTimeMillis() + "@test.com",
                null,
                "TestUser"
        );

        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля name")
    public void testCreateUserWithoutName() {
        User user = new User(
                "user_" + System.currentTimeMillis() + "@test.com",
                "password123",
                null
        );

        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false));
    }
}

