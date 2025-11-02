package ru.stellarburgers.api;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.junit4.AllureJunit4;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertNotEquals;

@DisplayName("Тесты изменения данных пользователя")
public class UserUpdateTest extends BaseApiTest {

    private UserClient userClient;
    private String accessToken;
    private User originalUser;

    @Before
    public void setUp() {
        super.setUp();
        userClient = new UserClient();
        
        // Создаем пользователя для тестов
        originalUser = new User(
                "update_test_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "OriginalUser"
        );
        
        Response createResponse = userClient.createUser(originalUser);
        accessToken = createResponse.then().extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email с авторизацией")
    public void testUpdateEmailWithAuth() {
        User updatedUser = new User(
                "updated_" + System.currentTimeMillis() + "@test.com",
                originalUser.getPassword(),
                originalUser.getName()
        );

        Response response = userClient.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        String newEmail = response.then().extract().path("user.email");
        assertNotEquals("Email должен быть изменен", originalUser.getEmail(), newEmail);
    }

    @Test
    @DisplayName("Изменение password с авторизацией")
    public void testUpdatePasswordWithAuth() {
        User updatedUser = new User(
                originalUser.getEmail(),
                "newpassword123",
                originalUser.getName()
        );

        Response response = userClient.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Изменение name с авторизацией")
    public void testUpdateNameWithAuth() {
        User updatedUser = new User(
                originalUser.getEmail(),
                originalUser.getPassword(),
                "UpdatedName"
        );

        Response response = userClient.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        String newName = response.then().extract().path("user.name");
        assertNotEquals("Name должен быть изменен", originalUser.getName(), newName);
        assert newName.equals("UpdatedName");
    }

    @Test
    @DisplayName("Изменение данных без авторизации")
    public void testUpdateUserWithoutAuth() {
        User updatedUser = new User(
                "updated_" + System.currentTimeMillis() + "@test.com",
                "newpassword123",
                "UpdatedName"
        );

        Response response = userClient.updateUserWithoutAuth(updatedUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}

