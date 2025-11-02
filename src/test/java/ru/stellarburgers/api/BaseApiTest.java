package ru.stellarburgers.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.Before;

public class BaseApiTest {
    
    protected static final String BASE_URI = "https://stellarburgers.education-services.ru";
    
    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URI;
    }
    
    protected RequestSpecification getRequestSpec() {
        return io.restassured.RestAssured.given()
                .contentType(ContentType.JSON);
    }
}

