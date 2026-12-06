package com.qa.blocrecon.pages;

import com.qa.blocrecon.constants.AppConstants;
import com.qa.blocrecon.utils.ElementsUtil;
import com.qa.blocrecon.utils.WaitUtil;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;

public class CashBalancesPage {
    WebDriver driver;
    JavascriptExecutor js;
    ElementsUtil eleUtil;
    WaitUtil waitUtil;

    public CashBalancesPage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        this.eleUtil = new ElementsUtil(driver);
        this.waitUtil = new WaitUtil(driver);
    }


    /**************************************************** Static Locators *************************************************/

    private final By pageLoader = By.xpath("//div[contains(@class, 'spinner')]");
    private final By cashBalancesDataLoader = By.xpath("//div[contains(@class, 'ag-row-loading')]");
    private final By cashBalancesDropdown = By.xpath("(//select[@name='explorerName'])[last()]");
    private final By dateFilter = By.xpath("//select[@name='dateFilter']");
    private final By cashBalancesDataList = By.xpath("//div[@role='treegrid']");
    private final By cashBalancesDataRows = By.xpath("//div[@class='ag-center-cols-container']//div[@role='row']");

    /******************************************************** Methods *****************************************************/


    public void selectRecon(String reconName) {
        Allure.step("Select recon " + reconName + " in Cash Balances dashboard");
        waitUtil.waitFor(3);
        waitUtil.waitForElementToBeReady(cashBalancesDropdown, AppConstants.time10);
        waitUtil.waitFor(3);
        eleUtil.doSelectByValue(cashBalancesDropdown, reconName);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashBalancesDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitForElementVisible(cashBalancesDataList, AppConstants.time10);
        waitUtil.waitFor(3);
    }

    public boolean isCashBalancesDataPresent() {
        Allure.step("Check if some data is present in the balance table");
        // eleUtil.waitForElementToDisappear(sourceDataLoader, AppConstants.time10);
        return eleUtil.getElementsCount(cashBalancesDataRows) > 0;
    }

    @Step("Select date filter {dateFilterName} in Cash Balances dashboard")
    public void selectDateFilter(String dateFilterName) {
        eleUtil.doSelectByVisibleText(dateFilter, dateFilterName);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashBalancesDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitFor(1);
    }

}