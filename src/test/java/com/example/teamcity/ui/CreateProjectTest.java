package com.example.teamcity.ui;

import com.codeborne.selenide.Condition;
import com.example.teamcity.api.enums.Endpoint;
import com.example.teamcity.api.models.Project;
import com.example.teamcity.api.models.Projects;
import com.example.teamcity.api.models.UserResponse;
import com.example.teamcity.api.steps.AdminSteps;
import com.example.teamcity.ui.admin.CreateProjectPage;
import com.example.teamcity.ui.pages.LoginPage;
import com.example.teamcity.ui.pages.ProjectPage;
import com.example.teamcity.ui.pages.ProjectsPage;
import lombok.val;
import org.testng.annotations.Test;

import static io.qameta.allure.Allure.step;

@Test(groups = {"Regression"})

public class CreateProjectTest extends BaseUiTest{
    private static final String GIT_URL = "https://github.com/helgamuller/selenium_start";
    @Test(description = "User should be able to create a project", groups = {"Positive"})
    public void userCreatesProject(){
        //env preparation
        step("Login as user");
        loginAs(testData.getUserResponse());

        //interaction with UI
        step("Open 'Create project page' http://localhost:8111/admin/createObjectMenu.html");
        step("Send all project parameters(repository URL)");
        step("Click 'Proceed'");
        step("Fix Project name and Build Type name values");
        step("Click 'Proceed'");
        CreateProjectPage.open("_Root")
                .createForm(GIT_URL)
                .setupProject(testData.getProject().getName(), testData.getBuildType().getName());

        //API state check: project with the name, buildType for this project
        //We check that data was sent correctly UI -> API
        step("Check that all entities(project, build type) were created with correct data on API level");
        var createdProject =  superUserCheckedRequests.<Project>getRequest(Endpoint.PROJECT).read("name:"+ testData.getProject().getName());
        softly.assertNotNull(createdProject);

        //UI state check
        //We check that data was read by UI and reflected on UI side correctly
        step("Check that project is visible on Project page(http://localhost:8111/favorite/projects)");
        ProjectPage.open(createdProject.getId())
                .title.shouldHave(Condition.exactText(testData.getProject().getName()));
        var foundProjects = ProjectsPage.open()
                .getProjects().stream()
                .anyMatch(project -> project.getName().equals(testData.getProject().getName()));

        softly.assertTrue(foundProjects);

    }

    @Test(description = "User should not be able to create a projetc without a name", groups = {"Negative"})
     public void userCreatesProjectWithoutName(){
        //env preparation
        step("Login as user");



        step("Check the number of projects");

        //interaction with UI
        step("Open 'Create project page' http://localhost:8111/admin/createObjectMenu.html");
        step("Send all project parameters(repository URL)");
        step("Click 'Proceed'");
        step("Set Project name value is empty");
        step("Click 'Proceed'");

        //API state check: project with the empty name wasn't created
        //We check that data was sent correctly UI -> API
        step("Check that the number of projects hasn't been changed");

        //UI state check
        //We check that data was read by UI and reflected on UI side correctly
        step("Check that an error appears 'Project name must not be empty'");



    }
}
