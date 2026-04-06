package com.example.teamcity.ui;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.example.teamcity.BaseTest;
import com.example.teamcity.api.config.Config;
import com.example.teamcity.api.enums.Endpoint;
import com.example.teamcity.api.models.UserResponse;
import com.example.teamcity.ui.pages.LoginPage;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.util.Map;

import static io.qameta.allure.Allure.step;

public class BaseUiTest extends BaseTest {
    @BeforeSuite(alwaysRun = true)
    public void setupUiTest(){
        Configuration.browser = Config.getProperty("browser");
        Configuration.baseUrl = "http://"+ Config.getProperty("host");
        Configuration.browserSize = Config.getProperty("browserSize");
    }

    @AfterSuite(alwaysRun = true)
    public void closeWebDriver(){
        Selenide.closeWebDriver();
    }

//    protected void loginAs(UserResponse user){
//        superUserCheckedRequests.getRequest(Endpoint.USERS).create(testData.getUserRequest());
//        LoginPage.open().login(user);
//    }
protected void loginAs(UserResponse user){
        LoginPage.open().loginAsSuperUser();
    System.out.println("actualUrlAfterLogin = " + WebDriverRunner.url());

}
}
