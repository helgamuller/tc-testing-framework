package com.example.teamcity;

import com.example.teamcity.api.generators.TestDataStorage;
import com.example.teamcity.api.models.TestData;
import com.example.teamcity.api.requests.checked.CheckedRequests;
import com.example.teamcity.api.spec.RequestSpecs;
import com.example.teamcity.api.steps.AdminSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;

import static com.example.teamcity.api.generators.TestDataGenerator.generate;

public class BaseTest {
    protected SoftAssert softly;
    protected TestData testData;
    protected CheckedRequests superUserCheckedRequests = new CheckedRequests(RequestSpecs.superUserAuth());
    protected AdminSteps steps;


    @BeforeMethod(alwaysRun = true)
    public void beforeTest(){
        softly = new SoftAssert();
        testData = generate();
        steps=new AdminSteps(testData);
    }

    @AfterMethod(alwaysRun = true)
    public void afterTest(){
        softly.assertAll();
        TestDataStorage.getStorage().deleteCreatedEntities();
    }
}
