package com.qa.blocrecon.pages;

import com.qa.blocrecon.constants.AppConstants;
import com.qa.blocrecon.utils.ElementsUtil;
import com.qa.blocrecon.utils.WaitUtil;
import io.qameta.allure.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class HomePage {
    WebDriver driver;
    JavascriptExecutor js;
    ElementsUtil eleUtil;
    WaitUtil waitUtil;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        this.eleUtil = new ElementsUtil(driver);
        this.waitUtil = new WaitUtil(driver);
    }

    /*****************************************************Static Locators**************************************************/

    private final By settingDropdown = By.id("settingDropdown");
    private final By responsiveSidebarSlider = By.xpath("//div[text()='Responsive Sidebar']/..//span");
    private final By processSetup = By.xpath("//span[text()='Process Setup']/..");
    private final By explorers = By.xpath("//span[text()='Explorers']/..");
    private final By cashReconMainDropdown = By.xpath("(//span[text()='Cash Recon']/..)[1]");
    private final By eventRuleHierarchies = By.xpath("//span[text()='Event Rule Hierarchies']/..");
    private final By reconConfiguration = By.xpath("//span[text()='Recon Configuration']/..");
    private final By reconSourceFieldMap = By.xpath("//span[text()='Recon Source Field Map']/..");
    private final By sourceExplorer = By.xpath("//span[text()='Source Explorer']/..");
    private final By fileExplorer = By.xpath("//span[text()='File Explorer']/..");
    private final By cashItems = By.xpath("//span[text()='Cash Items']/..");
    private final By signOff = By.xpath("//span[text()='Sign Off']/..");
    private final By signOffText = By.xpath("(//div[normalize-space()='Sign Off:'])[last()]");
    private final By cashReconDashboard = By.xpath("(//span[text()='Cash Recon']/..)[last()]");
    private final By cashBalances = By.xpath("//span[text()='Cash Balances']/..");
    private final By eventRuleHierarchiesList = By.xpath("//ul[@class='flex-nowrap px-0 nav flex-column nav-tabs']");
    private final By reconConfigurationList = By.xpath("//ul[@class='flex-nowrap px-0 nav flex-column nav-tabs']");
    private final By cashItemsDropdown = By.xpath("//select[@name='explorerName']");
    private final By selectSourceDropdown = By.tagName("select");
    private final By reportsSection = By.xpath("//h5[normalize-space()='Reports']/ancestor::div[@class='card-body']");
    private final By cashBalancesDropdown = By.xpath("//select[@name='explorerName']");


    private void clickResponsiveSidebarSlider() {
        eleUtil.doClick(responsiveSidebarSlider);
    }

    private void doClickSettingsDropdown() {
        eleUtil.doClick(settingDropdown, AppConstants.time60);
    }

    public void clickProcessSetup() {
        waitUtil.waitForElementToBeClickable(processSetup, AppConstants.time10).click();
        waitUtil.waitFor(2);
    }

    public void clickExplorers() {
        try {
            waitUtil.waitForElementToBeClickable(explorers, AppConstants.time3).click();
        } catch (Exception e) {
            clickProcessSetup();
            waitUtil.waitForElementToBeClickable(explorers, AppConstants.time10).click();
        }
        waitUtil.waitFor(2);
    }

    private void clickCashReconMainDropdown() {
        try {
            waitUtil.waitForElementToBeClickable(cashReconMainDropdown, AppConstants.time10).click();
        } catch (Exception e) {
            clickProcessSetup();
            waitUtil.waitForElementToBeClickable(cashReconMainDropdown, AppConstants.time10).click();
        }
    }

    private void clickCashItems() {
        waitUtil.waitForElementToBeClickable(cashItems, AppConstants.time10).click();
        waitUtil.waitForElementToBeClickable(cashItemsDropdown, AppConstants.time60);
    }

    private void clickSignOff() {
        waitUtil.waitForElementToBeClickable(signOff, AppConstants.time10).click();
        waitUtil.waitForElementVisible(signOffText, AppConstants.time60);
    }

    private void clickCashRecon() {
        waitUtil.waitForElementToBeClickable(cashReconDashboard, AppConstants.time10).click();
        waitUtil.waitForElementToBeClickable(cashItemsDropdown, AppConstants.time60);
    }

    private void clickEventRuleHierarchies() {
        waitUtil.waitForElementToBeClickable(eventRuleHierarchies, AppConstants.time10).click();
        waitUtil.waitForElementVisible(eventRuleHierarchiesList, AppConstants.time10);
    }

    private void clickReconConfiguration() {
        waitUtil.waitForElementToBeClickable(reconConfiguration, AppConstants.time10).click();
        waitUtil.waitForElementVisible(reconConfigurationList, AppConstants.time10);
    }


    private void clickSourceExplorer() {
        waitUtil.waitForElementToBeClickable(sourceExplorer, AppConstants.time10).click();
        waitUtil.waitForElementVisible(selectSourceDropdown, AppConstants.time20);
    }

    private void clickFileExplorer() {
        waitUtil.waitForElementToBeClickable(fileExplorer, AppConstants.time10).click();
        waitUtil.waitForElementVisible(reportsSection, AppConstants.time20);
    }

    private void clickCashBalances() {
        waitUtil.waitForElementToBeClickable(cashBalances, AppConstants.time10).click();
        waitUtil.waitForElementVisible(cashBalancesDropdown, AppConstants.time20);
    }

    private void clickReconSourceFieldMap() {
        waitUtil.waitForElementToBeClickable(reconSourceFieldMap, AppConstants.time10).click();
        waitUtil.waitForElementVisible(reconConfigurationList, AppConstants.time20);
    }

    /**
     Navigates to the Event Rule Hierarchies page.
     @return An instance of the EventRuleHierarchiesPage.
     @throws InterruptedException If the thread is interrupted during the wait.
     */
    public EventRuleHierarchiesPage goToEventRuleHierarchies() throws InterruptedException {
        Allure.step("Navigate to Event Rule Hierarchies dashboard");
        clickProcessSetup();
        waitUtil.waitFor(1);
        clickEventRuleHierarchies();
        waitUtil.waitFor(1);
        // clickProcessSetup();
        return new EventRuleHierarchiesPage(driver);
    }

    public ReconConfigurationPage goToReconConfiguration () throws InterruptedException {
        Allure.step("Navigate to Recon Configuration dashboard");
        clickProcessSetup();
        clickReconConfiguration();
        waitUtil.waitFor(1);
        waitUtil.waitForElementVisible(reconConfigurationList, AppConstants.time10);
        return new ReconConfigurationPage(driver);
    }

    public ReconSourceFieldMapPage goToReconSourceFieldMap() throws InterruptedException {
        Allure.step("Navigate to Recon Source Field Map dashboard");
        clickReconSourceFieldMap();
        waitUtil.waitFor(1);
        waitUtil.waitForElementVisible(reconConfigurationList, AppConstants.time10);
        return new ReconSourceFieldMapPage(driver);
    }

    /**
     Navigates to the Source Explorer page.
     @return An instance of the SourceExplorerPage.
     @throws InterruptedException If the thread is interrupted during the wait.
     */
    public SourceExplorerPage goToSourceExplorer() throws InterruptedException {
        Allure.step("Navigate to Source Explorer dashboard");
        clickExplorers();
        waitUtil.waitFor(1);
        clickSourceExplorer();
        waitUtil.waitFor(1);
        return new SourceExplorerPage(driver);
    }

    public FileExplorerPage goToFileExplorer() throws InterruptedException {
        Allure.step("Navigate to File Explorer dashboard");
        clickExplorers();
        waitUtil.waitFor(1);
        clickFileExplorer();
        waitUtil.waitFor(1);
        return new FileExplorerPage(driver);
    }

    public CashBalancesPage goToCashBalances() {
        try {
            waitUtil.waitFor(1);
            clickCashBalances();
        } catch (Exception e) {
            clickCashReconMainDropdown();
            waitUtil.waitFor(1);
            clickCashBalances();
            waitUtil.waitFor(1);
            return new CashBalancesPage(driver);
        }

        return new CashBalancesPage(driver);
    }

    /**
     Navigates to the Cash Items page.
     @return An instance of the CashItemsPage.
     */
    public CashItemsPage goToCashItems() {
        Allure.step("Navigate to Cash Items dashboard");
        clickCashReconMainDropdown();
        waitUtil.waitFor(1);
        clickCashItems();
        waitUtil.waitFor(1);
        return new CashItemsPage(driver);
    }

    public SignOffPage goToSignOff() {
        Allure.step("Navigate to Sign Off dashboard");
//        clickCashReconMainDropdown();
//        waitUtil.waitFor(1);
        clickSignOff();
        waitUtil.waitFor(1);
        return new SignOffPage(driver);
    }

    public CashReconPage goToCashRecon() {
        Allure.step("Navigate to Cash Recon dashboard");
        clickCashReconMainDropdown();
        waitUtil.waitFor(1);
        clickCashRecon();
        waitUtil.waitFor(1);
        return new CashReconPage(driver);
    }

    /**
     Disables the responsive sidebar.
     */
    public void disableResponsiveSidebar() {
        Allure.step("Disable responsive sidebar");
        doClickSettingsDropdown();
        clickResponsiveSidebarSlider();
        doClickSettingsDropdown();
        waitUtil.waitForElementToBeClickable(processSetup, AppConstants.time10);
    }
}
