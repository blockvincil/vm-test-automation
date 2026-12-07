package utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;

public class ScreenshotUtil {

    public static void attachScreenshot(WebDriver driver) {
        try {
            if (driver == null) {
                System.err.println("Driver is null, cannot capture screenshot");
                return;
            }

            try {
                ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='100%'");
            } catch (Exception e) {
                System.err.println("Failed to reset zoom before screenshot: " + e.getMessage());
            }
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Failure Screenshot", "image/png", new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }
}

