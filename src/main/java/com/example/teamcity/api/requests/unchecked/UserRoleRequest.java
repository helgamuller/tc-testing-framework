package com.example.teamcity.api.requests.unchecked;

import com.example.teamcity.api.models.Role;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class UserRoleRequest {
    private final RequestSpecification spec;
    public UserRoleRequest(RequestSpecification spec){
        this.spec = spec;
    }
    public Response assignRole(String id, Role role){
        return RestAssured
                .given()
                .spec(spec)
                .body(role)
                .post("/app/rest/users/id:"+ id+"/roles");
    }

}
