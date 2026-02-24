package Utils;
import factory.BaseClass;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import java.io.File;
public class ScreenshotUtils extends BaseClass {
    public static void takeScreenshot(String fileName) {
        try {
            File source = ((TakesScreenshot) BaseClass.getDriver()).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(source, new File("./Screenshots/" + fileName + ".png"));

        } catch (Exception e) {
            e.printStackTrace();

        }

    }

}
