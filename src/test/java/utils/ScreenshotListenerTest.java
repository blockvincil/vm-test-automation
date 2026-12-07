package utils;

import com.qa.blocrecon.base.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.TestResult;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;

public class ScreenshotListenerTest {
    @Test
    public void attachesScreenshotBeforeAllureTestIsClosed() {
        AllureLifecycle previous = Allure.getLifecycle();
        AllureLifecycle lifecycle = new AllureLifecycle();
        Allure.setLifecycle(lifecycle);
        String id = UUID.randomUUID().toString();
        lifecycle.scheduleTestCase(new TestResult().setUuid(id).setName("failed test"));
        lifecycle.startTestCase(id);
        try {
            assertEquals(lifecycle.getCurrentTestCase().orElse("missing"), id);
            List<String> actions = new ArrayList<>();
            WebDriver driver = (WebDriver) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{WebDriver.class, TakesScreenshot.class, JavascriptExecutor.class}, (proxy, method, args) -> {
                        if (method.getName().equals("executeScript")) {
                            assertEquals(args[0], "document.body.style.zoom='100%'");
                            actions.add("zoom");
                        }
                        if (method.getName().equals("getScreenshotAs") && args[0] == OutputType.BYTES) {
                            actions.add("screenshot");
                            return new byte[]{1, 2, 3};
                        }
                        if (method.getName().equals("getCurrentUrl")) return "https://example.test";
                        return null;
                    });
            BaseTest instance = new BaseTest();
            instance.driver = driver;
            ITestResult result = (ITestResult) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{ITestResult.class}, (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "getStatus": return ITestResult.FAILURE;
                            case "getInstance": return instance;
                            case "getName": return "failed test";
                            case "getThrowable": return new AssertionError("failure");
                            default: return null;
                        }
                    });
            IInvokedMethod invoked = (IInvokedMethod) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{IInvokedMethod.class}, (proxy, method, args) ->
                            method.getName().equals("isTestMethod") ? true : null);

            ((IInvokedMethodListener) new TestListener()).afterInvocation(invoked, result);

            assertEquals(actions, Arrays.asList("zoom", "screenshot"));
            AtomicReference<TestResult> recorded = new AtomicReference<>();
            lifecycle.updateTestCase(id, recorded::set);
            assertEquals(recorded.get().getAttachments().stream()
                    .filter(a -> "Failure Screenshot".equals(a.getName()) && "image/png".equals(a.getType()))
                    .count(), 1L, "attachments=" + recorded.get().getAttachments() + " steps=" + recorded.get().getSteps().size());
        } finally {
            lifecycle.stopTestCase(id);
            Allure.setLifecycle(previous);
        }
    }

    @Test
    public void attachesScreenshotWhenZoomResetFails() {
        AllureLifecycle previous = Allure.getLifecycle();
        AllureLifecycle lifecycle = new AllureLifecycle();
        Allure.setLifecycle(lifecycle);
        String id = UUID.randomUUID().toString();
        lifecycle.scheduleTestCase(new TestResult().setUuid(id).setName("failed test"));
        lifecycle.startTestCase(id);
        try {
            WebDriver driver = (WebDriver) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{WebDriver.class, TakesScreenshot.class, JavascriptExecutor.class}, (proxy, method, args) -> {
                        if (method.getName().equals("executeScript")) throw new RuntimeException("reset failed");
                        if (method.getName().equals("getScreenshotAs")) return new byte[]{1, 2, 3};
                        return null;
                    });
            ScreenshotUtil.attachScreenshot(driver);
            AtomicReference<TestResult> recorded = new AtomicReference<>();
            lifecycle.updateTestCase(id, recorded::set);
            assertEquals(recorded.get().getAttachments().stream()
                    .filter(a -> "Failure Screenshot".equals(a.getName())).count(), 1L);
        } finally {
            lifecycle.stopTestCase(id);
            Allure.setLifecycle(previous);
        }
    }
}