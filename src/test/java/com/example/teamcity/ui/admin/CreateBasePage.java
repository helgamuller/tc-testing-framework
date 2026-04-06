package com.example.teamcity.ui.admin;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.example.teamcity.ui.pages.BasePage;

import static com.codeborne.selenide.Selenide.$;

public abstract class CreateBasePage extends BasePage {
    protected  static  final String CREATE_URL = "/admin/createObjectMenu.html?projectId=%s&showMode=%s&cameFromUrl=%s#createFromUrl";

    protected SelenideElement urlInput =$("#url");
    protected SelenideElement submitButton = $(Selectors.byAttribute("value", "Proceed"));
    protected SelenideElement buildTypeNameInput  = $("#buildTypeName");
    protected SelenideElement connectionSuccessfulMessage = $(".connectionSuccessful");


    protected void baseCreateForm(String url){
        urlInput.should(Condition.appear, BASE_WAITING);
        urlInput.val(url);
        submitButton.click();
        connectionSuccessfulMessage.should(Condition.appear, BASE_WAITING);
    }

}

