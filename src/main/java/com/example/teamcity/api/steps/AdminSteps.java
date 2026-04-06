package com.example.teamcity.api.steps;

import com.example.teamcity.api.models.*;
import com.example.teamcity.api.requests.checked.CheckedRequests;
import com.example.teamcity.api.requests.unchecked.UserRoleRequest;
import com.example.teamcity.api.spec.RequestSpecs;
import org.apache.http.HttpStatus;

import static com.example.teamcity.api.enums.Endpoint.*;
import static com.example.teamcity.api.spec.RequestSpecs.superUserAuth;

public class AdminSteps {
    private TestData testData;
    private CheckedRequests superUserCheckedRequests;
    public AdminSteps(TestData testData){
        this.testData = testData;
        this.superUserCheckedRequests = new CheckedRequests(RequestSpecs.superUserAuth());
    }
    public UserResponse superUserCreatesUser(){
        var user1 = testData.getUserRequest();
        var createdUser1 =  superUserCheckedRequests.<UserResponse>getRequest(USERS).create(user1);
        createdUser1.setId(createdUser1.getId());
        createdUser1.setPassword(user1.getPassword());
        return createdUser1;
    }
    public Project superUserCreatesProject(){
        var project = superUserCheckedRequests.<Project>getRequest(PROJECT).create(testData.getProject());
        testData.getProject().setId(project.getId());
        return project;
    }

    public BuildType superUserCreatesBuildType(){
        var buildType =  superUserCheckedRequests.<BuildType>getRequest(BUILD_TYPES).create(testData.getBuildType());
        return buildType;
    }

    public Role superUserGrantsRole(String role, Project project){
          return Role.builder()
                .roleId(role)
                .scope("p:" + project.getId()) //assign role to the project
                .build();
    }
    public Role superUserCreatesRole(String role){
        return Role.builder()
                .roleId(role)
                .build();
    }
    public void superUserAssignsRole(UserResponse user, Role role){
        new UserRoleRequest(superUserAuth())
                .assignRole(String.valueOf(user.getId()), role)
                .then()
                .statusCode(HttpStatus.SC_OK);
    }
}
