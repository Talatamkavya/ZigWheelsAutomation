package PageObjects;
import Utils.ScreenshotUtils;
import Utils.logs;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
public class ZigWheels extends BasePage {
    public ZigWheels(WebDriver driver) {
        super(driver);
    }

    @FindBy(xpath = "//span[contains(text(),'NEW BIKES')]")
    private WebElement navNewBikes;

    @FindBy(xpath = "//a[@title='Upcoming Bikes']")
    private WebElement optUpcomingBikes;

    @FindBy(xpath = "//ul[contains(@class,'gscr_carousel')]//a[contains(@title,'Bajaj')]")
    private WebElement brandBajaj;

    @FindBy(xpath = "//ul[@id='modelList']/li[contains(@class,'modelItem')]")
    private List<WebElement> bajajBikeList;

    public void hoverNewBikes() {
        logs.info("Hovering over 'New Bikes' menu.");
        Actions act = new Actions(driver);
        act.moveToElement(navNewBikes).perform();
        ScreenshotUtils.takeScreenshot("ZigWheels_NewBikes_Hover");
    }

    public void clickUpcoming() {
        optUpcomingBikes.click();
        ScreenshotUtils.takeScreenshot("ZigWheels_UpcomingBikes_Page");
    }
    public void selectBajajBrand() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            js.executeScript("window.scrollBy(0, 800);");
            WebElement bajaj = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//ul[contains(@class,'gscr_carousel')]//a[contains(@title,'Bajaj')]")
            ));
            js.executeScript("arguments[0].click();", bajaj);
            ScreenshotUtils.takeScreenshot("ZigWheels_Bajaj_Selected");
            System.out.println("Bajaj brand selected successfully.");
        } catch (Exception e) {
            System.err.println("Could not select Bajaj: " + e.getMessage());
        }
    }
    public List<String> getBikesAboveFourLakhs() {
        logs.info("Extracting bikes priced below 4 Lakhs.");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("modelList")));
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 500);");

        List<WebElement> bikes = driver.findElements(By.xpath("//ul[@id='modelList']/li[contains(@class,'modelItem')]"));
        List<String> expensiveBikes = new ArrayList<>();

        String fileName = "ZigWheelsOutput.xlsx";
        String sheetName = "Sheet1";
        Utils.ExcelUtils.writeToExcel(fileName, sheetName, 0, 0, "BIKE NAME");
        Utils.ExcelUtils.writeToExcel(fileName, sheetName, 0, 1, "PRICE");
        Utils.ExcelUtils.writeToExcel(fileName, sheetName, 0, 2, "EXPECTED LAUNCH");

        int currentRow = 1;
        for (WebElement bike : bikes) {
            try {
                // Use a more reliable way to get price if data-price is missing
                String priceAttr = bike.getAttribute("data-price");
                if (priceAttr == null || priceAttr.isEmpty()) continue;

                int priceValue = Integer.parseInt(priceAttr);

                // LOGIC CHECK: Change to > 400000 if you want "Above 4 Lakhs"
                if (priceValue < 400000) {

                    String name = bike.findElement(By.xpath(".//strong")).getText(); // Often more reliable than title attribute
                    String launchDate = bike.findElement(By.xpath(".//div[contains(text(),'Expected Launch')]")).getText();
                    logs.info("Added bike to list: " + name + " (Price: " + priceValue + ")");

                    String details = String.format("Name: %s | Price: %s | %s", name, priceAttr, launchDate);
                    expensiveBikes.add(details);
                    Utils.ExcelUtils.writeToExcel(fileName, sheetName, currentRow, 0, name);
                    Utils.ExcelUtils.writeToExcel(fileName, sheetName, currentRow, 1, priceAttr);
                    Utils.ExcelUtils.writeToExcel(fileName, sheetName, currentRow, 2, launchDate);

                    currentRow++;
                }
            } catch (Exception e) {
                // Log the error for this specific bike but continue the loop
                System.out.println("Skipping a bike due to error: " + e.getMessage());
            }
        }
        ScreenshotUtils.takeScreenshot("ZigWheels_Final_Results");
        return expensiveBikes;
    }
}

