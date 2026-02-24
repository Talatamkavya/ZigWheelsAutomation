package stepDefinitions;

import PageObjects.LoginPage;
import factory.BaseClass;
import io.cucumber.java.en.*;
import org.testng.Assert; // Switched to TestNG for better parallel support
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);

    // 1. Declare the Page Object but DO NOT initialize it here
    LoginPage loginPage;

    @When("the user clicks on the login icon")
    public void user_clicks_login() {
        // 2. Lazy Initialization: Initialize only when the step actually runs
        if (loginPage == null) {
            loginPage = new LoginPage(BaseClass.getDriver());
        }
        loginPage.clickLoginIcon();
    }

    @And("selects login with Google")
    public void user_selects_google() {
        // Safety check to ensure loginPage is not null if this is the first step
        if (loginPage == null) loginPage = new LoginPage(BaseClass.getDriver());
        loginPage.selectGoogleLogin();
    }

    @Then("the user enters invalid email {string} and captures the error")
    public void enter_invalid_details(String email) {
        if (loginPage == null) loginPage = new LoginPage(BaseClass.getDriver());

        log.info("Step: Attempting to capture error for email: " + email);
        String capturedError = loginPage.enterInvalidEmail(email);

        if (capturedError.equals("FAILED_TO_CAPTURE")) {
            log.error("The error message could not be captured.");
            Assert.fail("Test failed: Google popup error state was not reached.");
        } else {
            log.info("Test Passed! Captured: " + capturedError);
            // TestNG uses (Condition, Message)
            Assert.assertTrue(capturedError.length() > 0, "Error message should be displayed");
        }
    }
}