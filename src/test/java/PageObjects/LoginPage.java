package PageObjects;

import Utils.ScreenshotUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.Set;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @FindBy(xpath = "//div[@id='des_lIcon']")
    private WebElement loginIcon;

    @FindBy(xpath = "//span[contains(text(),'Google')]")
    private WebElement googleLoginBtn;

    @FindBy(id = "identifierId")
    private WebElement emailInput;

    @FindBy(xpath = "//div[@class='o699twce'] | //div[contains(text(),'Could not find your Google Account')]")
    private WebElement errorMessage;

    public void clickLoginIcon() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(loginIcon)).click();
    }

    public void selectGoogleLogin() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(googleLoginBtn)).click();
    }

    public String enterInvalidEmail(String email) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        String mainWindow = driver.getWindowHandle();

        // 1. Robust window detection with retry logic
        try {
            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        } catch (TimeoutException e) {
            // If the window didn't open, try clicking the button again via JavaScript
            System.out.println("Popup didn't open in time, retrying click...");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", googleLoginBtn);
            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        }

        Set<String> allWindows = driver.getWindowHandles();
        for (String handle : allWindows) {
            if (!handle.equals(mainWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        try {
            WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(By.id("identifierId")));
            emailField.clear();
            emailField.sendKeys(email + Keys.ENTER);

            // 4. Improved Error Capture with multiple fallback XPaths
            String errorXpath = "//div[contains(@class,'o699twce')] | " +
                    "//*[contains(text(),'Could not find your Google Account')] | " +
                    "//*[contains(text(),'Enter a valid email')]";

            WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(errorXpath)));
            String errorText = errorElement.getText();
            ScreenshotUtils.takeScreenshot("Google_Login_Error");

            // 5. Cleanup: Close popup and return to main window
            driver.close();
            driver.switchTo().window(mainWindow);
            return errorText;

        } catch (Exception e) {
            // If we switched windows but can't find the error, check if Google blocked the bot
            String currentTitle = driver.getTitle();
            ScreenshotUtils.takeScreenshot("Login_Failure_Debug");
            driver.close();
            driver.switchTo().window(mainWindow);
            return "Automation detected or Error not found. Page Title: " + currentTitle;
        }
    }
}