package stepDefinitions;

import PageObjects.UsedCarsPage;
import factory.BaseClass;
import io.cucumber.java.en.*;
import org.testng.Assert; // Switched to TestNG
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;

public class UsedCarsSteps {

    private static final Logger log = LogManager.getLogger(UsedCarsSteps.class);

    UsedCarsPage usedPage;

    // Helper method to ensure usedPage is never null during parallel runs
    private void initPage() {
        if (usedPage == null) {
            usedPage = new UsedCarsPage(BaseClass.getDriver());
        }
    }

    @When("the user goes to Used Cars and selects Chennai in the filter")
    public void navigate_and_filter() {
        initPage(); // Safe initialization
        log.info("Step: Navigating to Used Cars and filtering by Chennai.");
        usedPage.clickUsedCars();
        usedPage.filterByChennai();
    }

    @Then("the system should list all popular models")
    public void list_popular_models() {
        initPage(); // Ensure initialized if previous step failed or was skipped
        log.info("Step: Fetching the list of popular car models.");
        List<String> popularModels = usedPage.getPopularModelsList();

        if (popularModels.isEmpty()) {
            log.warn("No popular models were found in the list.");
        } else {
            log.info("Successfully retrieved " + popularModels.size() + " popular models.");
            popularModels.forEach(model -> log.info("Model Found: " + model));
        }

        // TestNG Assert: (Condition, Message)
        Assert.assertFalse(popularModels.isEmpty(), "Popular models list should not be empty");
    }

    @Then("display carnames and prices")
    public void display_carnames_and_prices() {
        initPage();
        log.info("Step: Scrolling and capturing car names and prices.");
        usedPage.scrollAndDisplayAllCars();
        log.info("Capture process finished.");
    }
}