package ru.stellarburgers.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class IngredientClient extends BaseApiTest {

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get("/api/ingredients");
    }
}

