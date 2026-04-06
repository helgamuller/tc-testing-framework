package com.example.teamcity.api.spec;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;

public class ResponseSpecs {
    private ResponseSpecs() {
    }

    private static ResponseSpecBuilder defaultResponseBuilder() {
        return new ResponseSpecBuilder();
    }

    //201
    public static ResponseSpecification entityWasCreated() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_CREATED)
                .build();
    }

    //200
    public static ResponseSpecification requestReturnsOk() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .build();
    }

    public static ResponseSpecification duplicateExternalId(String externalId) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectHeader("Content-Type", Matchers.containsString("text/plain"))
                .expectBody(Matchers.allOf(
                        Matchers.containsString("DuplicateExternalIdException"),
                        Matchers.containsString("already used"),
                        Matchers.containsString("\"" + externalId + "\"")
                ))
                .build();
    }

    public static ResponseSpecification noSubprojectPermissions() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_FORBIDDEN)
                .expectHeader("Content-Type", Matchers.containsString("text/plain"))
                .expectBody(Matchers.allOf(
                        Matchers.containsString("AccessDeniedException"),
                        Matchers.containsString("Create subproject"),
                        Matchers.containsString("_Root")
                ))
                .build();
    }

    public static ResponseSpecification noLocatorFound() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_NOT_FOUND)
                .expectHeader("Content-Type", Matchers.containsString("text/plain"))
                .expectBody(Matchers.allOf(
                        Matchers.containsString("NotFoundException"),
                        Matchers.containsString("No project found by locator"),
                        Matchers.containsString("Could not find the entity requested")
                ))
                .build();
    }

    public static ResponseSpecification projectNotCreated() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .expectHeader("Content-Type", Matchers.containsString("text/plain"))
                .expectBody(Matchers.allOf(
                        Matchers.containsString("InvalidIdentifierException")
                ))
                .build();
    }
    public static ResponseSpecification projectNotFound() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .expectHeader("Content-Type", Matchers.containsString("application/json"))
                .expectBody(Matchers.allOf(
                        Matchers.containsString("\"count\":0")
                ))
                .build();
    }
}


