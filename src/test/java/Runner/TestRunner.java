package Runner;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "Features", // Adjust if you move the folder to src/test/resources
        glue = "stepDefinitions", // Must match your package name exactly
        plugin = {
                "pretty",
                "html:target/cucumber-reports.html",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "rerun:target/failed_scenarios.txt" // This generates the rerun file
        },
        monochrome = true
) public class TestRunner extends AbstractTestNGCucumberTests {
    // This class remains empty
}