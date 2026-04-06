package com.example.teamcity.ui.admin;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.example.teamcity.ui.pages.ProjectsPage;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.page;

public class CreateProjectPage extends CreateBasePage{
        private static final String PROJECT_SHOW_MODE = "createProjectMenu";
        private SelenideElement projectNameInput = $("#projectName");


        public static CreateProjectPage open(String projectId){

            String cameFrom = Configuration.baseUrl + "/favorite/projects?mode=builds";
            String encodedCameFrom = URLEncoder.encode(cameFrom, StandardCharsets.UTF_8);
            String finalUrl = CREATE_URL.formatted(projectId, PROJECT_SHOW_MODE, encodedCameFrom);

//            System.out.println("baseUrl = " + Configuration.baseUrl);
//            System.out.println("cameFrom = " + cameFrom);
//            System.out.println("encodedCameFrom = " + encodedCameFrom);
//            System.out.println("finalUrl = " + finalUrl);

            CreateProjectPage page = Selenide.open(finalUrl, CreateProjectPage.class);

            System.out.println("actualUrlAfterOpen = " + WebDriverRunner.url());
            return page;

//            return Selenide.open(
//                    CREATE_URL.formatted(projectId, PROJECT_SHOW_MODE, encodedCameFrom), CreateProjectPage.class);

        }

    public CreateProjectPage createForm(String url){
            baseCreateForm(url);
            return this;
    }

    public ProjectsPage setupProject(String projectName, String buildTypeName){
        projectNameInput.val(projectName);
        buildTypeNameInput.val(buildTypeName);
        submitButton.click();
        return page(ProjectsPage.class);

    }

}
