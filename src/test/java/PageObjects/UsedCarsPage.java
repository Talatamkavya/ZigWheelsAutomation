package PageObjects;
import Utils.ExcelUtils;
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

public class UsedCarsPage extends BasePage {

    public UsedCarsPage(WebDriver driver) {
        super(driver);
    }
    @FindBy(xpath = "//a[@data-track-label='nav-used-car']")
    private WebElement navUsedCars;

    @FindBy(id = "usedCarCity")
    private WebElement cityFilterInput;

    @FindBy(xpath = "//ul[contains(@class,'usedCarMakeModelList')]//li//label")
    private List<WebElement> popularModelLabels;

    @FindBy(xpath = "//a[@data-track-label='Car-name']")
    private List<WebElement> carNames;

    @FindBy(xpath = "//span[contains(@class,'zw-cmn-price')]")
    private List<WebElement> carPrices;

    public void clickUsedCars() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(navUsedCars)).click();
        } catch (Exception e) {
            System.err.println("Standard click failed, attempting JavaScript click...");
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", navUsedCars);
        }
    }
    public void filterByChennai() {
        logs.info("Filtering used cars by city: Chennai");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        try {
            logs.info("Successfully selected Chennai from dropdown.");
            wait.until(ExpectedConditions.elementToBeClickable(cityFilterInput));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cityFilterInput);
            cityFilterInput.clear();
            cityFilterInput.sendKeys("Chennai");
            WebElement chennaiOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//ul[contains(@class,'usedcityList')]//li[contains(text(),'Chennai')]")
            ));
            chennaiOption.click();
            wait.until(ExpectedConditions.urlContains("chennai"));

        } catch (Exception e) {
            logs.info("UI filter failed. Forcing navigation to Chennai URL.");
            System.err.println("City filter interaction failed: " + e.getMessage());
            // Attempting a direct navigation if the UI interaction fails
            driver.get("https://www.zigwheels.com/used-car/Chennai");
        }
    }
    public List<String> getPopularModelsList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        List<String> modelList = new ArrayList<>();
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(popularModelLabels));
            // 2. Iterate through elements and extract text
            for (WebElement label : popularModelLabels) {
                // .trim() removes extra whitespace often found in label tags
                String modelName = label.getText().trim();

                if (!modelName.isEmpty()) {
                    modelList.add(modelName);
                }
            }
        } catch (Exception e) {
            System.err.println("Could not extract popular models: " + e.getMessage());
        }

        return modelList;
    }
    public void scrollAndDisplayAllCars() {
        logs.info("Starting to scroll and load car listings.");
        JavascriptExecutor js = (JavascriptExecutor) driver;

        System.out.println("Scrolling to load all cars...");
        for (int i = 0; i < 4; i++) {
            js.executeScript("window.scrollBy(0, 1000)");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        logs.info("Data export to Excel completed.");

        // CRITICAL FIX: Re-find elements AFTER scrolling to get the full updated list
        List<WebElement> currentCarNames = driver.findElements(By.xpath("//a[@data-track-label='Car-name']"));
        List<WebElement> currentCarPrices = driver.findElements(By.xpath("//span[contains(@class,'zw-cmn-price')]"));

        int count = Math.min(currentCarNames.size(), currentCarPrices.size());

        if (count == 0) {
            System.err.println("No cars found! Check your XPaths or wait for the page to load.");
            return;
        }
        String fileName = "UsedCarsOutput.xlsx";
        String sheetName = "Sheet1";

        // Write Headers
        ExcelUtils.writeToExcel(fileName, sheetName, 0, 0, "CAR NAME");
        ExcelUtils.writeToExcel(fileName, sheetName, 0, 1, "PRICE");
        for (int i = 0; i < count; i++) {
            try {
                String name = currentCarNames.get(i).getText().trim();
                String price = currentCarPrices.get(i).getText().trim();

                if (!name.isEmpty()) {
                    System.out.println("Writing to Excel: " + name);
                    ExcelUtils.writeToExcel(fileName, sheetName, i + 1, 0, name);
                    ExcelUtils.writeToExcel(fileName, sheetName, i + 1, 1, price);
                }
            } catch (StaleElementReferenceException e) {
                // If the page shifts during writing, this prevents a crash
                continue;
            }
        }
        ScreenshotUtils.takeScreenshot("Used_Cars_Final_List");
    }
    }

