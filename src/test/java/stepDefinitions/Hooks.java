package stepDefinitions;

import factory.BaseClass;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
public class Hooks {

    @Before
    public void setup() {
        // This MUST initialize a fresh driver for EVERY scenario
        BaseClass.init_driver();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = BaseClass.getDriver();

        if (driver != null) {
            try { // Take screenshot BEFORE quitting
                    final byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                    scenario.attach(screenshot, "image/png", "Failed_Screenshot");
            } finally {
                // Ensure quit happens even if screenshot fails
                BaseClass.quitDriver();
            }
        }
    }
}