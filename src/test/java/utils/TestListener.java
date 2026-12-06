package utils;

import com.qa.blocrecon.base.BaseTest;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener, IInvokedMethodListener {

    // Attach Excel whenever the test starts
    @Override
    public void onTestStart(ITestResult result) {

        System.out.println("TEST STARTED: " + result.getName());

        try {
            FileAttachmentUtil.attachExcel(
                    "src/test/resources/testdata/CashItems.xlsx"
            );
        } catch (Exception e) {
            System.out.println("Unable to attach Excel file: " + e.getMessage());
        }
    }

    private void capture(ITestResult result) {

        System.out.println("LISTENER TRIGGERED");

        if (!(result.getInstance() instanceof BaseTest)) {
            return;
        }
        BaseTest testClass = (BaseTest) result.getInstance();
        WebDriver driver = testClass.getDriver();

        if (driver != null) {

            // Screenshot
            ScreenshotUtil.attachScreenshot(driver);

            // Page URL
            try {
                Allure.addAttachment("Page URL", driver.getCurrentUrl());
            } catch (Exception e) {
                System.err.println("Failed to capture page URL: " + e.getMessage());
            }

            // Test Name
            Allure.addAttachment("Test Name", result.getName());

            // Exception
            if (result.getThrowable() != null) {
                Allure.addAttachment(
                        "Exception",
                        result.getThrowable().toString()
                );
            }
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE) {
            capture(result);
        }
    }
}