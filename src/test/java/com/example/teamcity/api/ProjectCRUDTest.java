package com.example.teamcity.api;

import com.example.teamcity.api.generators.RandomData;
import com.example.teamcity.api.models.Project;
import com.example.teamcity.api.models.TestData;
import com.example.teamcity.api.requests.checked.CheckedRequests;
import com.example.teamcity.api.requests.unchecked.UncheckedBase;
import com.example.teamcity.api.spec.RequestSpecs;
import com.example.teamcity.api.spec.ResponseSpecs;
import com.example.teamcity.api.steps.UserSteps;
import org.apache.http.HttpStatus;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.example.teamcity.api.enums.Endpoint.*;
import static com.example.teamcity.api.generators.TestDataGenerator.generate;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.AssertJUnit.assertEquals;

@Test(groups = {"Regression"})
public class ProjectCRUDTest extends BaseApiTest{
    @Test(description = "User should be able to create a project with correct data", groups = {"Positive", "CRUD"})
    public void superUserCreatesProjectTest() {
        step("Create project by superUser");
        var project = steps.superUserCreatesProject();

        step("Check Project was created successfully with correct data");

        var createdProject = superUserCheckedRequests.<Project>getRequest(PROJECT).read("id:"+project.getId());
        assertThat(createdProject, equalTo(project));

    }
    @DataProvider(name = "forbiddenProjectRoles")
    public Object[][] forbiddenProjectRoles() {
        return new Object[][]{
                {"PROJECT_DEVELOPER"},
                {"PROJECT_VIEWER"}
        };
    }
    @Test(dataProvider = "forbiddenProjectRoles",
            description = "User with Project_Developer, Project_Viewer roles should not be able to create a project",
            groups = {"Negative", "CRUD"})
    public void userCanNotCreatesProjectTest(String role) {

        step("Create user");
        var user = steps.superUserCreatesUser();

        TestData userData = new TestData();
        userData.setUserResponse(user);
        UserSteps uSteps = new UserSteps(userData, user);
        step("Assign Project_Developer/Project_Viewer role");
        var createdProject = steps.superUserCreatesProject(); //create a project
        var project = testData.getProject();
        var roleToAssigned = steps.superUserGrantsRole(role, createdProject);
        steps.superUserAssignsRole(user, roleToAssigned);

        step("Create project by user and check it wasn't created");
        new UncheckedBase(RequestSpecs.authSpec(user), PROJECT)
                .create(project)
                .then().spec(ResponseSpecs.noSubprojectPermissions());

    }

    @Test(description = "User should not be able to create two projects with the same id", groups = {"Negative", "CRUD"})
    public void superUserCanNotCreatesTwoProjectsWithTheSameIdTest()
    {
        step("Create project1 by user");
        var project =  steps.superUserCreatesProject();
        step("Create project2 by user");
        var projectWithSameId = testData.getProject();
        projectWithSameId.setId(project.getId());
        projectWithSameId.setName(project.getName() + "2");

        step("Check project2 wasn't created");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(projectWithSameId)
                .then()
                .spec(ResponseSpecs.duplicateExternalId(testData.getProject().getId()));

    }

    @Test(description = "superUser should not be able to create two projects with the same name", groups = {"Negative", "CRUD"})
    public void userCreatesTwoProjectsWithTheSameNameTest()
    {   step("Create project1 by superUser");
        var project =  steps.superUserCreatesProject();

        step("Create project2 with the same name by superUser");
        var projectWithSameName = testData.getProject();
        projectWithSameName.setId(project.getId()); //set the same ID
        projectWithSameName.setName(project.getName()); //make name the same

        step("Check project2 wasn't created");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(projectWithSameName)
                .then()
                .assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);

    }
    @Test(description = "User with role PROJECT_ADMIN should be able to create a child project for their project", groups = {"Positive", "CRUD"})
    public void userCreatesChildProject()
    {
        step("Create user");
       var createdUser = steps.superUserCreatesUser();

        step("Create project by superUser");
       var createdProject = steps.superUserCreatesProject();

        step("superUser assigns Project_Admin role to the user");

        var root = Project.builder().id("_Root").build();
        var role = steps.superUserGrantsRole("PROJECT_ADMIN", root); // scope будет p:_Root
        steps.superUserAssignsRole(createdUser, role);

       step("Create child project by user");
        var childProject = new Project();
        childProject.setId("child_" + RandomData.getString());
        childProject.setName("child_" + RandomData.getString());
        childProject.setParentProjectId(createdProject.getId());


        CheckedRequests userRequests = new CheckedRequests(RequestSpecs.authSpec(createdUser));

        step("Check project2 was created");
        var createdChildProject =  userRequests.<Project>getRequest(PROJECT).create(childProject);

        assertEquals(createdChildProject.getId(), childProject.getId());
        assertEquals(createdChildProject.getName(), childProject.getName());
        assertEquals(createdChildProject.getParentProjectId(), "_Root");
        assertEquals(childProject.getParentProjectId(), createdProject.getId());

    }
    @Test(description = "User should NOT be able to create a copy of non existing project", groups = {"Negative", "CRUD"})
    public void userCreatesCopyOfNonExistProject()
    {
            step("Define id for a project which does not exist");
            //Project project = steps.superUserCreatesProject();
            String nonExistingProjectId = RandomData.getString();

            step("SuperUser creates copy of the project");
            Project copyProject = new Project();
            copyProject.setSourceProject(Project.builder().id(nonExistingProjectId).build());
            copyProject.setId("copy_" + RandomData.getString());
            copyProject.setName("copy_" + RandomData.getString());

            step("Check project2 was NOT created");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(copyProject)
                .then()
                .spec(ResponseSpecs.noLocatorFound());
    }

    @Test(description = "User should NOT be able to create a copy project with empty source", groups = {"Negative", "CRUD"})
    public void userCreatesCopyOfProjectWithEmptySource()
    {

        step("SuperUser creates copy of the project");
        Project copyProject = new Project();
        copyProject.setSourceProject(Project.builder().id("").build());
        copyProject.setId("copy_" + RandomData.getString());
        copyProject.setName("copy_" + RandomData.getString());

        step("Check project2 was NOT created");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(copyProject)
                .then()
                .spec(ResponseSpecs.noLocatorFound());
    }


    @DataProvider(name = "copySettingsAttributeValues")
    public Object[][] copySettingsAttributeValues() {
        return new Object[][]{
                {true},
                {false}
        };
    }
    @Test(dataProvider = "copySettingsAttributeValues",
            description = "User should be able to create a copy of existing project", groups = {"Positive", "CRUD"})
    public void userCreatesCopyOfProject(Boolean settings)
    {
        step("SuperUser creates a project");
        Project project = steps.superUserCreatesProject();

        step("SuperUser creates copy of the project");
        Project copyProject = new Project();
        copyProject.setCopyAllAssociatedSettings(settings);
        copyProject.setSourceProject(Project.builder().id(project.getId()).build());
        copyProject.setId("copy_" + RandomData.getString());
        copyProject.setName("copy_" + RandomData.getString());

        superUserCheckedRequests.getRequest(PROJECT).create(copyProject);

        step("Check project2 was created correctly");
        var createdCopyProject =  superUserCheckedRequests.<Project>getRequest(PROJECT).read("id:"+ copyProject.getId());

        assertEquals(createdCopyProject.getId(), copyProject.getId());
        assertEquals(createdCopyProject.getName(), copyProject.getName());

    }

    @DataProvider(name = "allowedProjectIdValues")
    public Object[][] allowedProjectIdValues() {
        return new Object[][]{
                {"aa"},
                {"a"},
                {"a_9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMAsbDqXKcEoZ9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMAsbDqXKcEoZ9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMA"}

        };
    }
    @Test(dataProvider = "allowedProjectIdValues",
            description = "superUser should be able to create a project with different valid id",
            groups = {"Positive", "CRUD"})

    public void superUserCreatesProjectWithValidId(String id){
        step("Create project by superUser");
        var project = testData.getProject();

        project.setId(id);
        superUserCheckedRequests.<Project>getRequest(PROJECT).create(project);

        step("Check the project was created successfully with correct data");
        var createdProject =  superUserCheckedRequests.<Project>getRequest(PROJECT).read("id:"+id);

        assertThat(createdProject.getId(), equalTo(project.getId()));
        assertThat(createdProject.getName(), equalTo(project.getName()));
    }

    @DataProvider(name = "allowedProjectNames")
    public Object[][] allowedProjectNames() {
        return new Object[][]{
                {"Проект Ольги"},
                {"aaaZ9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMAsbDqXKcEoZ9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMAsbDqXKcEoZ9B7xQm2LkP8R4N5C0T1H6VdJYF3WgUeSOrIhMA"},
        };
    }
    @Test(dataProvider = "allowedProjectNames",
            description = "superUser should be able to create a project with different valid names",
            groups = {"Positive", "CRUD"})
    public void superUserCreatesProjectWithValidName(String name){
        step("Create project by superUser");
        var project = testData.getProject();
        project.setName(name);
        superUserCheckedRequests.<Project>getRequest(PROJECT).create(project);

        step("Check the project was created successfully with correct data");
        var createdProject =  superUserCheckedRequests.<Project>getRequest(PROJECT).read("id:"+project.getId());

        assertThat(createdProject.getId(), equalTo(project.getId()));
        assertThat(createdProject.getName(), equalTo(project.getName()));
    }


    @DataProvider(name = "prohibitedProjectIdValues")
    public Object[][] prohibitedProjectIdValues() {
        return new Object[][]{
                {""},
                {"1a"},
                {RandomData.getString(226)},
                {"@"},
                {"#"},
                {"$"},
                {"%"},
                {"*"},
                {"!"},
                {"?"},
                {"/"},
                {"\""},
                {"."},
                {"Ольга"},
                {"_a"}

        };
    }
    @Test(dataProvider = "prohibitedProjectIdValues",
            description = "superUser should NOT be able to create a project with different valid id",
            groups = {"Negative", "CRUD"})

    public void superUserCanNotCreateProjectWithInvalidId(String id){
        step("Create project by superUser");
        var project = testData.getProject();
        project.setId(id);

        step("Check the project was NOT created successfully with correct data");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(project)
                .then()
                .spec(ResponseSpecs.projectNotCreated());
    }

    @DataProvider(name = "emptyNameValues")
    public Object[][] emptyNameValues() {
        return new Object[][]{
                {"a12", ""},
                {"", ""},
                {"-a", ""}

        };
    }
    @Test(dataProvider = "emptyNameValues",
            description = "superUser should NOT be able to create a project with empty name",
            groups = {"Positive", "CRUD"})

    public void superUserCanNotCreateProjectWithEmptyName(String id, String name){
        step("Create project by superUser");
        var project = testData.getProject();
        project.setId(id);
        project.setId(name);

        step("Check the project was NOT created");
        new UncheckedBase(RequestSpecs.superUserAuth(), PROJECT)
                .create(project)
                .then()
                .spec(ResponseSpecs.projectNotCreated());
    }
}









