package factory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import Utils.ConfigReader;
import java.time.Duration;

public class BaseClass {
    //driverclashing
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public static WebDriver init_driver() {
        if (tlDriver.get() == null) {
            // Trim and sanitize input to prevent accidental 'default' hits
            String browser = System.getProperty("browser", ConfigReader.get("browser")).toLowerCase().trim();
            boolean headless = Boolean.parseBoolean(System.getProperty("headless", ConfigReader.get("headless")));

            WebDriver driver;

            if (browser.equals("edge")) {
                EdgeOptions eOptions = new EdgeOptions();
                if (headless) eOptions.addArguments("--headless=new");
                driver = new EdgeDriver(eOptions);
            } else {
                // Defaulting to Chrome only if browser is NOT edge
                ChromeOptions cOptions = new ChromeOptions();
                if (headless) cOptions.addArguments("--headless=new");
                // Adding argument to resolve common parallel browser issues
                cOptions.addArguments("--remote-allow-origins=*");
                driver = new ChromeDriver(cOptions);
            }

            tlDriver.set(driver);

            getDriver().manage().window().maximize();
            getDriver().manage().deleteAllCookies(); // Clean session for parallel

            int wait = Integer.parseInt(ConfigReader.get("implicit.wait"));
            getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(wait));
            getDriver().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

            getDriver().get(ConfigReader.get("base.url"));
        }
        return getDriver();
    }

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public static void quitDriver() {
        if (tlDriver.get() != null) {
            tlDriver.get().quit();
            tlDriver.remove();
        }
    }
}