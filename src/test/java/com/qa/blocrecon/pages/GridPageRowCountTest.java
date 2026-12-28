package com.qa.blocrecon.pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;

public class GridPageRowCountTest {
    private GridPage gridWithCount(String count) {
        WebElement element = (WebElement) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{WebElement.class}, (proxy, method, args) -> {
                    if (method.getName().equals("isDisplayed")) return true;
                    if (method.getName().equals("getText")) return count;
                    throw new UnsupportedOperationException(method.getName());
                });
        WebDriver driver = (WebDriver) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{WebDriver.class, JavascriptExecutor.class}, (proxy, method, args) -> {
                    if (method.getName().equals("findElement")) {
                        if (count == null) throw new NoSuchElementException("No count element");
                        return element;
                    }
                    if (method.getName().equals("toString")) return "test driver";
                    throw new UnsupportedOperationException(method.getName());
                });
        return new GridPage(driver);
    }

    @Test
    public void missingCountIsZero() {
        gridWithCount(null).verifyFilteredRowCount(0);
    }

    @Test
    public void missingCountFailsNonzeroExpectation() {
        AssertionError error = Assert.expectThrows(AssertionError.class,
                () -> gridWithCount(null).verifyFilteredRowCount(6));
        Assert.assertTrue(error.getMessage().contains("expected 6") || error.getMessage().contains("Expected 6"));
        Assert.assertTrue(error.getMessage().contains("found 0"));
    }

    @Test
    public void checksVisibleCount() {
        gridWithCount("1,234").verifyFilteredRowCount(1234);
        AssertionError error = Assert.expectThrows(AssertionError.class,
                () -> gridWithCount("2").verifyFilteredRowCount(0));
        Assert.assertTrue(error.getMessage().contains("found 2"));
        Assert.expectThrows(AssertionError.class, () -> gridWithCount("unknown").verifyFilteredRowCount(0));
    }
}