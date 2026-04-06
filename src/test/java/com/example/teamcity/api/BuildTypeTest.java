package com.example.teamcity.api;

import com.example.teamcity.api.models.*;
import com.example.teamcity.api.requests.unchecked.UncheckedBase;
import com.example.teamcity.api.spec.RequestSpecs;
import com.example.teamcity.api.spec.ResponseSpecs;
import com.example.teamcity.api.steps.UserSteps;
import org.apache.http.HttpStatus;
import org.testng.annotations.Test;

import java.util.Arrays;

import static com.example.teamcity.api.enums.Endpoint.*;
import static com.example.teamcity.api.generators.TestDataGenerator.generate;


    @Test(groups = {"Regression"})
    public class BuildTypeTest extends BaseApiTest {
        @Test(description = "User should be able to create build type", groups = {"Positive", "CRUD"})
        public void userCreatesBuildTypeTest() {
            steps.superUserCreatesProject();
            var buildType = steps.superUserCreatesBuildType();

            var createdBuildType = superUserCheckedRequests.<BuildType>getRequest(BUILD_TYPES).read("id:" +buildType.getId());
            softly.assertEquals(buildType.getName(), createdBuildType.getName(), "Build type NAME is incorrect");
            softly.assertEquals(buildType.getId(), createdBuildType.getId(), "Build Type ID is incorrect");
            softly.assertEquals(buildType.getProject().getId(), createdBuildType.getProject().getId(), "Build Type ProjectID is incorrect");
        }

        @Test(description = "User should NOT be able to create two build types with the same id", groups = {"Negative", "CRUD"})
        public void userCreatesTwoBuildTypesWithTheSameIdTest() {
            steps.superUserCreatesProject();
            var buildType = steps.superUserCreatesBuildType();
            var buildTypeWithSameId = generate(Arrays.asList(testData.getProject()), BuildType.class, buildType.getId());

            new UncheckedBase(RequestSpecs.superUserAuth(), BUILD_TYPES)
                    .create(buildTypeWithSameId)
                    .then()
                    .spec(ResponseSpecs.duplicateExternalId(testData.getBuildType().getId()));
        }

        @Test(description = "Project admin should be able to create build type for their project", groups = {"Positive", "Roles"})
        public void projectAdminCreatesBuildTypeTest() {
            //create a user
            var createdUser = steps.superUserCreatesUser();

            //create a project
            var createdProject = steps.superUserCreatesProject();

            //compose a Project_Admin role for a created project

            var role = steps.superUserGrantsRole("PROJECT_ADMIN", createdProject);

            //grant the role to the user
            steps.superUserAssignsRole(createdUser, role);

            //create UserSteps object
            UserSteps uSteps = new UserSteps(testData, createdUser);

            //step("Create buildType for project by user (PROJECT_ADMIN)");
            var buildType = generate(Arrays.asList(testData.getProject()), BuildType.class);

            uSteps.userCreatesBuildType(buildType);

            //step("Check buildType was created successfully");
            var createdBuildType = uSteps.userReadsBuildType(buildType); //get buildType created earlier and compare their attributes
            softly.assertEquals(createdBuildType.getId(), buildType.getId());
            softly.assertEquals(createdBuildType.getName(), buildType.getName());
            softly.assertEquals(createdBuildType.getProject().getId(), buildType.getProject().getId());
        }

        @Test(description = "Project admin should not be able to create build type for not their project", groups = {"Negative", "Roles"})
        public void projectAdminCreatesBuildTypeForAnotherUserProjectTest() {
            var createdUser1 = steps.superUserCreatesUser();

            //create a project1
            var createdProject1 = steps.superUserCreatesProject();

            //step("Grant user1 PROJECT_ADMIN role in project1");
            var role1 = Role.builder()
                    .roleId("PROJECT_ADMIN")
                    .scope("p:" + createdProject1.getId())
                    .build();

            steps.superUserAssignsRole(createdUser1, role1);

            //step("Create user2");
            var user2 = generate(UserRequest.class);
            var createdUser2 = superUserCheckedRequests.<UserResponse>getRequest(USERS).create(user2);
            createdUser2.setId(createdUser2.getId());


            //create a project
            var project2 = generate(Project.class);
            var createdProject2 = superUserCheckedRequests.<Project>getRequest(PROJECT).create(project2);
            createdProject2.setId(createdProject2.getId());

            //step("Grant user PROJECT_ADMIN role in project");
            var role2 = Role.builder()
                    .roleId("PROJECT_ADMIN")
                    .scope("p:" + createdProject2.getId())
                    .build();

            steps.superUserAssignsRole(createdUser2, role2);

            //step("Create buildType for project2 by user1");
            var notCreatedBuildType = generate(Arrays.asList(createdProject2), BuildType.class);

            new UncheckedBase(RequestSpecs.authSpec(createdUser1), BUILD_TYPES)
                    .create(notCreatedBuildType)
                    .then().assertThat().statusCode(HttpStatus.SC_FORBIDDEN);


        }
    }


