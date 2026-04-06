package com.example.teamcity.ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.example.teamcity.api.models.UserResponse;

import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends  BasePage {
    private static final String LOGIN_URL = "/login.html";

    private SelenideElement inputUsername = $("#username");
    private SelenideElement inputPassword = $("#password");
    private SelenideElement inputLoginButton =$("[name='submitLogin']");


    public static LoginPage open() {
        return Selenide.open(LOGIN_URL, LoginPage.class);

    }

    public ProjectsPage login(UserResponse user) {
        //val==clear() + senKeys();
        inputUsername.val(user.getUsername());
        inputPassword.val(user.getPassword());
        inputLoginButton.click();

            return Selenide.page(ProjectsPage.class);
    }

    public ProjectsPage loginAsSuperUser() {
        //val==clear() + senKeys();
        inputUsername.val("");
        inputPassword.val("1595308347911993624");
        inputLoginButton.click();
        $("body").shouldNotHave(Condition.attribute("id", "loginPage"));

        return Selenide.page(ProjectsPage.class);
    }
}