package Runner;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "@target/failed_scenarios.txt", // Note the '@' symbol
        glue = "stepDefinitions",
        plugin = {
                "pretty",
                "html:target/rerun-reports.html",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class  FailedRunner extends AbstractTestNGCucumberTests {
}