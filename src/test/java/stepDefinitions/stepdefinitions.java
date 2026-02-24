package stepDefinitions;

import io.cucumber.java.en.*;
import factory.BaseClass;
import PageObjects.ZigWheels;
import org.testng.Assert; // Switched to TestNG Assert for compatibility with your pom.xml
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;

public class stepdefinitions {

    private static final Logger log = LogManager.getLogger(stepdefinitions.class);

    // 1. Declare the object but DO NOT initialize it here
    ZigWheels zigPage;

    @Given("the user is on the ZigWheels home page")
    public void the_user_is_on_the_zig_wheels_home_page() {
        // 2. Initialize the page object NOW, because the Hook has already started the driver
        zigPage = new ZigWheels(BaseClass.getDriver());

        log.info("Step: Verifying if user is on ZigWheels home page.");
        String currentUrl = BaseClass.getDriver().getCurrentUrl();
        log.debug("Current Browser URL: " + currentUrl);

        // Use TestNG Assert (Actual, Expected)
        Assert.assertTrue(currentUrl.contains("zigwheels"), "URL does not contain zigwheels");
    }

    @When("the user hovers over {string} and selects {string}")
    public void the_user_hovers_over_and_selects(String menu, String option) {
        // Ensure zigPage is ready (safety check for background steps)
        if(zigPage == null) zigPage = new ZigWheels(BaseClass.getDriver());

        log.info("Step: Hovering over " + menu + " and selecting " + option);
        zigPage.hoverNewBikes();
        zigPage.clickUpcoming();
    }

    @When("the user scrolls down and selects the upcoming bike by brand bajaj")
    public void the_user_scrolls_down_and_selects_the_upcoming_bike_by_brand_bajaj() {
        log.info("Step: Selecting Bajaj brand from the upcoming bikes section.");
        zigPage.selectBajajBrand();
    }

    @Then("the system should display name, price, and expected launch date for bikes under {int}")
    public void the_system_should_display_name_price_and_expected_launch_date_for_bikes_under(Integer priceLimit) {
        log.info("Step: Extracting bikes under the price limit: " + priceLimit);

        List<String> results = zigPage.getBikesAboveFourLakhs();

        if(results.isEmpty()) {
            log.warn("No Bajaj bikes were found below " + priceLimit + " Lakhs.");
        } else {
            log.info("Successfully found " + results.size() + " bikes.");
            results.forEach(bike -> log.info("Bike Data: " + bike));
        }
    }
}
