package com.example.teamcity.api.steps;

import com.example.teamcity.api.models.BuildType;
import com.example.teamcity.api.models.UserResponse;
import com.example.teamcity.api.models.Project;
import com.example.teamcity.api.models.TestData;
import com.example.teamcity.api.requests.checked.CheckedRequests;
import com.example.teamcity.api.spec.RequestSpecs;
import lombok.Getter;


import static com.example.teamcity.api.enums.Endpoint.BUILD_TYPES;
import static com.example.teamcity.api.enums.Endpoint.PROJECT;
import static com.example.teamcity.api.generators.TestDataGenerator.generate;

@Getter
public class UserSteps {
    private TestData testData;
    private CheckedRequests userCheckedRequests;

    public UserSteps(TestData testData, UserResponse user){
        this.testData = testData;
        this.userCheckedRequests = new CheckedRequests(RequestSpecs.authSpec(user));
    }

    public void userCreatesBuildType(BuildType buildType){
        userCheckedRequests.getRequest(BUILD_TYPES).create(buildType);

    }
    public BuildType userReadsBuildType(BuildType buildType){
        var createdBuildType = userCheckedRequests.<BuildType>getRequest(BUILD_TYPES).read("id:" + buildType.getId());
        return createdBuildType;
    }
    public Project userCreatesProject(UserResponse user) {
        var project = userCheckedRequests.<Project>getRequest(PROJECT).create(testData.getProject());
        testData.getProject().setId(project.getId());
        return project;
    }
}
