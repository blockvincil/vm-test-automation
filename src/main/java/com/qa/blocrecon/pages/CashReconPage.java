package com.qa.blocrecon.pages;

import com.qa.blocrecon.constants.AppConstants;
import com.qa.blocrecon.utils.ElementsUtil;
import com.qa.blocrecon.utils.WaitUtil;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class CashReconPage {
    WebDriver driver;
    JavascriptExecutor js;
    ElementsUtil eleUtil;
    WaitUtil waitUtil;

    public CashReconPage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        this.eleUtil = new ElementsUtil(driver);
        this.waitUtil = new WaitUtil(driver);
    }

    /************************************************ Static Locators *************************************************/

    private final By pageLoader = By.xpath("//div[contains(@class, 'spinner')]");
    private final By toastMessage = By.xpath("//div[@class='notification-message']");
    private final By rightClickActionsList = By.xpath("(//div[@role='tree'])[last()]");
    private final By cashReconDropdown = By.xpath("//select[@name='explorerName']");
    private final By cashReconDataLoader = By.xpath("//div[contains(@class, 'ag-row-loading')]");
    private final By cashItemsDataRows = By.xpath("//div[@class='ag-center-cols-container']//div[@role='row']");
    private final By matchStatusFilterBox = By.xpath("//input[@aria-label='MATCH STATUS Filter Input']");
    private final By assetIdFilterBox = By.xpath("//input[@aria-label='ASSET ID Filter Input']");
    private final By checkboxes = By.xpath("//div[@ref='eCheckbox']//input");
    private final By groupItemsButton = By.xpath("//span[text()='Group Items']");
    private final By viewOrRemoveGroupButton = By.xpath("//span[text()='View/Remove Group']");
    private final By createException = By.xpath("//span[text()='Create Exception']");
    private final By addToException = By.xpath("//span[text()='Add to Exception']");
    private final By exceptionNameTextBox = By.xpath("//input[@name='name']");
    private final By rowContainingQuotes = By.xpath("//div[@role='row']//div[@col-id='description' and contains(text(), \"'\")]");
    private final By labelTextBox = By.xpath("//input[@name='label']");
    private final By addCommentsPlusIcon = By.xpath("//button[@title='add comments']");
    private final By commentsTextBox = By.xpath("//textarea");
    private final By addToExceptionDropdown = By.xpath("//div[text()='Select Exception']");
    private final By submitButton = By.xpath("//button[text()='Submit']");
    private final By updateGroupButton = By.xpath("//button[text()='Update Group']");
    private final By firstCheckedRecord = By.xpath("(//div[@aria-selected='true'])[1]");
    private final By firstGroupedRecord = By.xpath("//*[contains(text(),'|group')]");
    private final By removeButtons = By.xpath("//button[text()='Remove']");
    private final By refreshButton = By.xpath("//button[@title='refresh']");
    private final By assetCells = By.xpath("//div[@class='ag-center-cols-container']//div[@role='row']//div[@col-id='asset_id']");
    private final By ancestorRow = By.xpath("ancestor::div[@role='row'][1]");
    private final By viewOrRemoveGroupAction = By.xpath("//span[normalize-space()='View/Remove Group']");
    private final By removeGroupAction = By.xpath("//*[self::button or self::span][normalize-space()='Remove Group']");
    private final By groupEditingButtons = By.xpath("//button[normalize-space()='Update Group' or normalize-space()='Remove']");
    private final By itemsRemovedNotification = By.xpath("//div[@class='notification-message' and contains(.,'Items Removed Successfully')]");
    private final By quotedDescriptions = By.xpath("//div[contains(@class,'ag-center-cols-container')]//div[@role='row']"
            + "//div[@col-id='description' and contains(., \"'\")]");
    private final By cashRows = By.xpath("//div[contains(@class,'ag-center-cols-container')]//div[@role='row']");
    private final By assetIdCell = By.cssSelector("[col-id='asset_id']");
    private final By descriptionCell = By.cssSelector("[col-id='description']");
    private final By exceptionIdCell = By.cssSelector("[col-id='exception_id']");
    private final By exceptionNameCell = By.cssSelector("[col-id='exception_name']");
    private final By labelCell = By.cssSelector("[col-id='label']");
    private final By commentsCell = By.cssSelector("[col-id='comments']");
    private final By createExceptionAction = By.xpath("//span[normalize-space()='Create Exception']");
    private final By addToExceptionAction = By.xpath("//span[normalize-space()='Add to Exception']");
    private final By exceptionNameInput = By.name("name");
    private final By labelInput = By.name("label");
    private final By commentsInput = By.tagName("textarea");
    private final By normalizedSubmitButton = By.xpath("//button[normalize-space()='Submit']");

    /************************************************** Dynamic Locators **********************************************/

    private By exceptionOption(String exceptionName) {
        String[] parts = exceptionName.split("'", -1);
        String literal = "'" + exceptionName + "'";
        if (parts.length > 1) {
            StringBuilder builder = new StringBuilder("concat(");
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) {
                    builder.append(", \"'\", ");
                }
                builder.append("'").append(parts[i]).append("'");
            }
            literal = builder.append(")").toString();
        }
        return By.xpath("//div[contains(@class, 'MenuList')]//div[contains(text(), " + literal + ")]");
    }

    // //div[contains(@class, 'MenuList')]//div[contains(text(), 'Apostrophe')]

    /****************************************************** Methods ***************************************************/

    public void selectRecon(String reconName) {
        Allure.step("Select recon " + reconName + " on Cash Recon dashboard");
        eleUtil.doSelectByVisibleText(cashReconDropdown, reconName);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitFor(3);
    }

    public boolean isCashReconDataPresent() {
        Allure.step("Check if some data is present in Cash Items dashboard");
        // eleUtil.waitForElementToDisappear(cashItemsDataLoader, AppConstants.time10);
        return eleUtil.getElementsCount(cashItemsDataRows) > 0;
    }

    private int filterByMatchStatus(String status) {
        Allure.step("Filter by match status='" + status + "'");
        eleUtil.doSendKeys(matchStatusFilterBox, status, AppConstants.time5);
        waitUtil.waitFor(3);
        return eleUtil.getElementsCount(cashItemsDataRows);
    }

    public int filterByAssetId(String assetId) {
        Allure.step("Filter by Asset Id contains " + assetId);
        eleUtil.doSendKeys(assetIdFilterBox, assetId, AppConstants.time5);
        waitUtil.waitFor(3);
        return eleUtil.getElementsCount(cashItemsDataRows);
    }

    public void checkMultipleCheckboxes(int count) {
        Allure.step("Check " + count + " checkboxes");
        var checkboxElements = eleUtil.getElements(checkboxes);
        for (int i = 0; i < count && i < checkboxElements.size(); i++) {
            checkboxElements.get(i).click();
        }
    }

    private void removeRecordsFromGroup(int count) {
        Allure.step("Click " + count + " remove buttons with 1 second gap");
        var removeButtonElements = eleUtil.getElements(removeButtons);
        int buttonsToClick = Math.min(count, removeButtonElements.size());
        for (int i = 0; i < buttonsToClick; i++) {
            removeButtonElements.get(i).click();
            waitUtil.waitFor(1);
        }
    }

    private String getToastMessage() {
        Allure.step("Capture toast message");
        System.out.println("Searching for toast message");
        return eleUtil.doGetText(toastMessage, AppConstants.time10);
    }

    private void rightClick(By locator) {
        Allure.step("Right click based on locator");
        WebElement element = driver.findElement(locator);
        Actions actions = new Actions(driver);
        actions.contextClick(element).perform();
    }

    public String groupItems() {
        int unmatchedRecordsCount = filterByMatchStatus("UNMATCHED");

        if (unmatchedRecordsCount == 1) {
            Allure.step("Grouping not possible - only 1 unmatched record");
            return "Grouping not possible - only 1 unmatched record";
        }

        int checkboxesToCheck;
        if (unmatchedRecordsCount == 2) {
            checkboxesToCheck = 2;
        } else {
            checkboxesToCheck = unmatchedRecordsCount - 1;
        }

        checkMultipleCheckboxes(checkboxesToCheck);
        rightClick(firstCheckedRecord);
        Allure.step("Group items");
        eleUtil.doClick(groupItemsButton);
        eleUtil.doClick(submitButton, AppConstants.time5);
//        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
//        System.out.println("Page loader disappeared");
//        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
//        System.out.println("Cash recon data loader disappeared");
        waitUtil.waitFor(1);
        String toastMessage = getToastMessage();
        System.out.println(toastMessage);
        return toastMessage;
    }

    public String viewOrRemoveGroup() {
        waitUtil.waitFor(2);
        eleUtil.doClick(firstGroupedRecord);
        rightClick(firstGroupedRecord);
        eleUtil.doClick(viewOrRemoveGroupButton);
        waitUtil.waitFor(1);
        int removeButtonsCount = eleUtil.getElements(removeButtons).size();
        if (removeButtonsCount == 0) {
            return "Application Crash Detected!";
        }
//        eleUtil.doClick(viewOrRemoveGroupButton);
        Allure.step("Removing all records from group view and update group");
        removeRecordsFromGroup(removeButtonsCount-2);
        eleUtil.doClick(updateGroupButton, AppConstants.time5);
//        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
//        System.out.println("Page loader disappeared");
//        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
//        System.out.println("Cash recon data loader disappeared");
        waitUtil.waitFor(1);
        String toastMessage = getToastMessage();
        System.out.println(toastMessage);
        return toastMessage;
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @Step("Verify ungrouping is blocked when an ungrouped transaction is selected")
    public void verifyUngroupingBlockedForSelectedTransaction() {
        prepareGroupForUngroupingCheck();
        List<WebElement> cells = driver.findElements(assetCells);
        WebElement ungrouped = cells.stream().filter(cell -> !cell.getText().trim().isEmpty()
                && !cell.getText().contains("|group")).findFirst()
                .orElseThrow(() -> new AssertionError("Test requires an ungrouped transaction alongside the group"));
        WebElement grouped = cells.stream().filter(cell -> cell.getText().contains("|group")).findFirst()
                .orElseThrow(() -> new AssertionError("Test requires a grouped transaction"));
        List<String> before = cells.stream().map(cell -> cell.getText().trim()).sorted().toList();
        String ungroupedId = ungrouped.getText().trim();
        String groupId = grouped.getText().trim();

        selectCashRecord(ungrouped);
        require(isCashRecordSelected(ungrouped), "Ungrouped transaction was not selected");
        rightClickCashRecord(grouped);
        require(isCashRecordSelected(ungrouped), "Right-click changed the selected transaction");
        openViewOrRemoveGroup();
        removeGroupIfAvailable();
        verifyUngroupingBlocked();
        verifyRecordsUnchangedAfterUngrouping(before, ungroupedId, groupId);
    }

    @Step("Create a group and refresh the cash reconciliation grid")
    private void prepareGroupForUngroupingCheck() {
        require(groupItems().contains("Items Grouped Successfully"), "Grouping failed");
        refresh();
    }

    @Step("Select a cash record")
    public void selectCashRecord(WebElement targetCell) {
        targetCell.click();
    }

    @Step("Check whether a cash record is selected")
    public boolean isCashRecordSelected(WebElement targetCell) {
        return "true".equals(targetCell.findElement(ancestorRow).getAttribute("aria-selected"));
    }

    @Step("Right-click a cash record")
    public void rightClickCashRecord(WebElement targetCell) {
        new Actions(driver).contextClick(targetCell).perform();
    }

    @Step("Open View/Remove Group")
    public void openViewOrRemoveGroup() {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        uiWait.until(ExpectedConditions.elementToBeClickable(viewOrRemoveGroupAction)).click();
        waitUtil.waitFor(2);
    }

    @Step("Remove group if the action is available")
    public void removeGroupIfAvailable() {
        List<WebElement> removeGroup = driver.findElements(removeGroupAction);
        if (!removeGroup.isEmpty() && removeGroup.get(0).isDisplayed() && removeGroup.get(0).isEnabled()) {
            removeGroup.get(0).click();
            waitUtil.waitFor(2);
        }
    }

    @Step("Verify group editing is blocked for an ordinary transaction")
    private void verifyUngroupingBlocked() {
        require(driver.findElements(groupEditingButtons)
                .stream().noneMatch(WebElement::isDisplayed), "Group editing remained available for an ordinary transaction");
        require(driver.findElements(itemsRemovedNotification).isEmpty(),
                "Ungrouping succeeded for an ordinary transaction");
    }

    @Step("Refresh and verify group {groupId} and ungrouped transaction {ungroupedId} are unchanged")
    private void verifyRecordsUnchangedAfterUngrouping(List<String> before, String ungroupedId, String groupId) {
        refresh();
        List<String> after = driver.findElements(assetCells).stream().map(cell -> cell.getText().trim()).sorted().toList();
        require(after.contains(ungroupedId), "The selected ungrouped transaction was removed");
        require(after.contains(groupId), "The group was changed or removed");
        require(after.equals(before), "Cash reconciliation records changed despite the invalid selection");
    }

    @Step("Verify exception processing for records with apostrophes")
    public void verifyExceptionProcessingForApostrophes() {
        List<WebElement> quotedCells = driver.findElements(quotedDescriptions);
        require(quotedCells.size() >= 2, "The event must provide at least two records with apostrophes");
        String firstAssetId = quotedCells.get(0).findElement(ancestorRow)
                .findElement(assetIdCell).getText().trim();
        String secondAssetId = quotedCells.get(1).findElement(ancestorRow)
                .findElement(assetIdCell).getText().trim();
        require(!firstAssetId.isEmpty(), "The first record has no asset ID");
        require(!secondAssetId.isEmpty(), "The second record has no asset ID");
        require(!firstAssetId.equals(secondAssetId), "The records must have distinct asset IDs");
        String exceptionName = "Apostrophe exception " + UUID.randomUUID();
        String label = "Apostrophe label";
        String comment = "Apostrophe comment";

        createException(quotedCells.get(0), exceptionName, label, comment);
        refresh();
        String exceptionId = assertExceptionRow(firstAssetId, exceptionName, label, comment);
        WebElement secondCell = findCashRowByAssetId(secondAssetId).findElement(descriptionCell);
        require(secondCell.getText().contains("'"), "The second record must contain an apostrophe");
        addToException(secondCell, exceptionName);
        refresh();
        verifyExceptionOnBothRecords(firstAssetId, secondAssetId, exceptionId, exceptionName, label, comment);
    }

    @Step("Create exception {exceptionName} with label and comment")
    public void createException(WebElement targetCell, String exceptionName, String label, String comment) {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        targetCell.click();
        new Actions(driver).contextClick(targetCell).perform();
        uiWait.until(ExpectedConditions.elementToBeClickable(createExceptionAction)).click();
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(exceptionNameInput)).sendKeys(exceptionName);
        driver.findElement(labelInput).sendKeys(label);
        driver.findElement(addCommentsPlusIcon).click();
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(commentsInput)).sendKeys(comment);
        uiWait.until(ExpectedConditions.elementToBeClickable(normalizedSubmitButton)).click();
    }

    @Step("Add a record to exception {exceptionName}")
    public void addToException(WebElement targetCell, String exceptionName) {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        targetCell.click();
        new Actions(driver).contextClick(targetCell).perform();
        uiWait.until(ExpectedConditions.elementToBeClickable(addToExceptionAction)).click();
        uiWait.until(ExpectedConditions.elementToBeClickable(addToExceptionDropdown)).click();
        uiWait.until(ExpectedConditions.elementToBeClickable(exceptionOption(exceptionName))).click();
        uiWait.until(ExpectedConditions.elementToBeClickable(normalizedSubmitButton)).click();
    }

    @Step("Verify records {firstAssetId} and {secondAssetId} retain exception {exceptionId} and its details")
    private void verifyExceptionOnBothRecords(String firstAssetId, String secondAssetId, String exceptionId,
                                              String exceptionName, String label, String comment) {
        require(assertExceptionRow(firstAssetId, exceptionName, label, comment).equals(exceptionId),
                "The original record's exception changed after adding another record");
        require(assertExceptionRow(secondAssetId, exceptionName, label, comment).equals(exceptionId),
                "The second record was not added to the created exception");
    }

    private WebElement findCashRowByAssetId(String assetId) {
        List<WebElement> rows = driver.findElements(cashRows)
                .stream().filter(row -> row.findElement(assetIdCell).getText().trim().equals(assetId))
                .toList();
        require(rows.size() == 1, "Expected one cash record for asset ID " + assetId);
        return rows.get(0);
    }

    @Step("Verify exception ID, name, label and comment for asset {assetId}")
    private String assertExceptionRow(String assetId, String exceptionName, String label, String comment) {
        WebElement row = findCashRowByAssetId(assetId);
        String exceptionId = row.findElement(exceptionIdCell).getText().trim();
        require(!exceptionId.isEmpty(), "Exception ID is blank");
        require(row.findElement(exceptionNameCell).getText().trim().equals(exceptionName), "Exception name does not match");
        require(row.findElement(labelCell).getText().contains(label), "Label is missing");
        require(row.findElement(commentsCell).getText().contains(comment), "Comment is missing");
        return exceptionId;
    }

    public void refresh() {
        Allure.step("Manual refresh on Cash Recon page");
        eleUtil.doClick(refreshButton, AppConstants.time10);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitFor(2);

    }

}
