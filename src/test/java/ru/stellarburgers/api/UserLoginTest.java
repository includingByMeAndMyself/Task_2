package ru.stellarburgers.api;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.junit4.AllureJunit4;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Тесты логина пользователя")
public class UserLoginTest extends BaseApiTest {

    private UserClient userClient;
    private String accessToken;
    private User testUser;

    @Before
    public void setUp() {
        super.setUp();
        userClient = new UserClient();
        
        // Создаем пользователя для тестов
        testUser = new User(
                "login_test_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "LoginTestUser"
        );
        
        Response createResponse = userClient.createUser(testUser);
        accessToken = createResponse.then().extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void testLoginWithExistingUser() {
        Response response = userClient.loginUser(testUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        String token = response.then().extract().path("accessToken");
        assert token != null && !token.isEmpty();
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void testLoginWithWrongEmail() {
        User wrongUser = new User(
                "wrong_email@test.com",
                testUser.getPassword(),
                testUser.getName()
        );

        Response response = userClient.loginUser(wrongUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void testLoginWithWrongPassword() {
        User wrongUser = new User(
                testUser.getEmail(),
                "wrong_password",
                testUser.getName()
        );

        Response response = userClient.loginUser(wrongUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}

