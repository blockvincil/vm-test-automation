package com.qa.blocrecon.pages;

import com.qa.blocrecon.constants.AppConstants;
import com.qa.blocrecon.utils.ElementsUtil;
import com.qa.blocrecon.utils.WaitUtil;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.nio.file.Path;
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
    private final By addItemsToGroupAction = By.xpath("//span[normalize-space()='Add Items to Group']");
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
    private final By removeExceptionButton = By.xpath("//button[text()='Remove Exception']");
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
    private final By amountCell = By.cssSelector("[col-id='amount']");
    private final By dbCrCell = By.cssSelector("[col-id='db_cr']");
    private final By exceptionIdCell = By.cssSelector("[col-id='exception_id']");
    private final By exceptionNameCell = By.cssSelector("[col-id='exception_name']");
    private final By labelCell = By.cssSelector("[col-id='label']");
    private final By commentsCell = By.cssSelector("[col-id='comments']");
    private final By assignmentCell = By.cssSelector("[col-id='assignment']");
    private final By createExceptionAction = By.xpath("//span[normalize-space()='Create Exception']");
    private final By addToExceptionAction = By.xpath("//span[normalize-space()='Add to Exception']");
    private final By removeExceptionAction = By.xpath("//span[normalize-space()='Remove Exception']");
    private final By attachFiles = By.xpath("//span[normalize-space()='Attach Files']");
    private final By attachmentInput = By.xpath("//div[@role='dialog']//input[@type='file']");
    private final By attachmentNames = By.xpath("//div[@role='dialog']//div[@class='d-flex row']/div[@class='col-md-6']/span");
    private final By editOrRemoveExceptionAction = By.xpath("//span[normalize-space()='Edit/Remove Exception']");
    private final By exceptionNameInput = By.name("name");
    private final By exceptionAssignmentInput = By.name("assignment");
    private final By labelInput = By.name("label");
    private final By commentsInput = By.tagName("textarea");
    private final By closeDialogBox = By.xpath("//button[@aria-label='Close']");
    private final By normalizedSubmitButton = By.xpath("//button[normalize-space()='Submit']");
    private final By splitItemAction = By.xpath("//span[normalize-space()='Split Item']");
    private final By viewOrRemoveSplitAction = By.xpath("//span[normalize-space()='View/Remove Split']");
    private final By removeSplitButton = By.xpath("//button[normalize-space()='Remove Split']");
    private final By splitDescriptions = By.xpath("//input[starts-with(@name,'splits[') and contains(@name,'].description')]");
    private final By groupDescription = By.xpath("//input[@name='description']");
    private final By splitAmounts = By.xpath("//input[starts-with(@name,'splits[') and contains(@name,'].amount')]");
    private final By groupAssetId = By.xpath("//input[@name='asset_id']");
    private final By splitDirections = By.xpath("//input[starts-with(@name,'splits[') and contains(@name,'].db_cr')]/preceding-sibling::div[contains(@class,'-control')]");
    private final By creditOption = By.xpath("//*[contains(@class,'-option') and normalize-space()='CR']");

    /************************************************** Dynamic Locators **********************************************/

    /** Builds an exception option locator that also supports apostrophes in the name. */
    private By exceptionOption(String exceptionName) {
        String[] parts = exceptionName.split("'", -1);
        String literal = "'" + exceptionName + "'";
        // XPath 1.0 requires concat when a single-quoted literal contains an apostrophe.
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

    /****************************************************** Methods ***************************************************/

    /** Selects a reconciliation and waits for its dashboard data to load. */
    public void selectRecon(String reconName) {
        Allure.step("Select recon " + reconName + " on Cash Recon dashboard");
        eleUtil.doSelectByVisibleText(cashReconDropdown, reconName);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitFor(3);
    }

    /** Checks whether the cash items grid currently contains rows. */
    public boolean isCashReconDataPresent() {
        Allure.step("Check if some data is present in Cash Items dashboard");
        // eleUtil.waitForElementToDisappear(cashItemsDataLoader, AppConstants.time10);
        return eleUtil.getElementsCount(cashItemsDataRows) > 0;
    }

    /** Filters cash items by match status and returns the displayed row count. */
    private int filterByMatchStatus(String status) {
        Allure.step("Filter by match status='" + status + "'");
        eleUtil.doSendKeys(matchStatusFilterBox, status, AppConstants.time5);
        waitUtil.waitFor(3);
        return eleUtil.getElementsCount(cashItemsDataRows);
    }

    /** Filters cash items by asset ID and returns the displayed row count. */
    public int filterByAssetId(String assetId) {
        Allure.step("Filter by Asset Id contains " + assetId);
        eleUtil.doSendKeys(assetIdFilterBox, assetId, AppConstants.time5);
        waitUtil.waitFor(3);
        return eleUtil.getElementsCount(cashItemsDataRows);
    }

    /** Checks up to the requested number of available checkboxes. */
    public void checkMultipleCheckboxes(int count) {
        Allure.step("Check " + count + " checkboxes");
        var checkboxElements = eleUtil.getElements(checkboxes);
        for (int i = 0; i < count && i < checkboxElements.size(); i++) {
            checkboxElements.get(i).click();
        }
    }

    /** Clicks up to the requested number of group-member remove buttons. */
    private void removeRecordsFromGroup(int count) {
        Allure.step("Click " + count + " remove buttons with 1 second gap");
        var removeButtonElements = eleUtil.getElements(removeButtons);
        int buttonsToClick = Math.min(count, removeButtonElements.size());
        for (int i = 0; i < buttonsToClick; i++) {
            removeButtonElements.get(i).click();
            waitUtil.waitFor(1);
        }
    }

    /** Reads the current notification message. */
    private String getToastMessage() {
        Allure.step("Capture toast message");
        System.out.println("Searching for toast message");
        return eleUtil.doGetText(toastMessage, AppConstants.time10);
    }

    /** Opens the context menu on the element identified by the locator. */
    private void rightClick(By locator) {
        Allure.step("Right click based on locator");
        WebElement element = driver.findElement(locator);
        Actions actions = new Actions(driver);
        actions.contextClick(element).perform();
    }

    /** Groups available unmatched items and returns the resulting notification. */
    public String groupItems() {
        int unmatchedRecordsCount = filterByMatchStatus("UNMATCHED");

        if (unmatchedRecordsCount == 1) {
            Allure.step("Grouping not possible - only 1 unmatched record");
            return "Grouping not possible - only 1 unmatched record";
        }

        // Leave one record ungrouped when more than two records are available.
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

    /** Removes members from the first group, updates it and returns the notification. */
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
        // The update flow clicks two fewer remove buttons than the number displayed.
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

    /** Fails the current verification with the supplied message when a condition is false. */
    private void require(boolean condition, String message) {
        if (!condition) {
            Allure.step("Verification failed: " + message, () -> {
                throw new AssertionError(message);
            });
        }
    }

    /** Checks that right-clicking a group cannot ungroup a separately selected ordinary transaction. */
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

        // The selected row and context-clicked row intentionally differ in this regression.
        selectCashRecord(ungrouped);
        require(isCashRecordSelected(ungrouped), "Ungrouped transaction was not selected");
        rightClickCashRecord(grouped);
        require(isCashRecordSelected(ungrouped), "Right-click changed the selected transaction");
        openViewOrRemoveGroup();
        removeGroupIfAvailable();
        verifyUngroupingBlocked();
        verifyRecordsUnchangedAfterUngrouping(before, ungroupedId, groupId);
    }

    /** Creates a group and reloads the grid for the ungrouping regression. */
    @Step("Create a group and refresh the cash reconciliation grid")
    private void prepareGroupForUngroupingCheck() {
        require(groupItems().contains("Items Grouped Successfully"), "Grouping failed");
        refresh();
    }

    /** Selects a cash record by clicking its cell. */
    @Step("Select a cash record")
    public void selectCashRecord(WebElement targetCell) {
        targetCell.click();
    }

    /** Checks the selection state of the row containing a cash cell. */
    @Step("Check whether a cash record is selected")
    public boolean isCashRecordSelected(WebElement targetCell) {
        return "true".equals(targetCell.findElement(ancestorRow).getAttribute("aria-selected"));
    }

    /** Opens the context menu for a cash record. */
    @Step("Right-click a cash record")
    public void rightClickCashRecord(WebElement targetCell) {
        new Actions(driver).contextClick(targetCell).perform();
    }

    /** Opens the View/Remove Group action from the context menu. */
    @Step("Open View/Remove Group")
    public void openViewOrRemoveGroup() {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        uiWait.until(ExpectedConditions.elementToBeClickable(viewOrRemoveGroupAction)).click();
        waitUtil.waitFor(2);
    }

    /** Invokes Remove Group only when the action is visible and enabled. */
    @Step("Remove group if the action is available")
    public void removeGroupIfAvailable() {
        List<WebElement> removeGroup = driver.findElements(removeGroupAction);
        if (!removeGroup.isEmpty() && removeGroup.get(0).isDisplayed() && removeGroup.get(0).isEnabled()) {
            removeGroup.get(0).click();
            waitUtil.waitFor(2);
        }
    }

    /** Verifies that group editing and a successful removal notification are absent. */
    @Step("Verify group editing is blocked for an ordinary transaction")
    private void verifyUngroupingBlocked() {
        require(driver.findElements(groupEditingButtons)
                .stream().noneMatch(WebElement::isDisplayed), "Group editing remained available for an ordinary transaction");
        require(driver.findElements(itemsRemovedNotification).isEmpty(),
                "Ungrouping succeeded for an ordinary transaction");
    }

    /** Refreshes the grid and compares its asset IDs with the pre-action snapshot. */
    @Step("Refresh and verify group {groupId} and ungrouped transaction {ungroupedId} are unchanged")
    private void verifyRecordsUnchangedAfterUngrouping(List<String> before, String ungroupedId, String groupId) {
        refresh();
        List<String> after = driver.findElements(assetCells).stream().map(cell -> cell.getText().trim()).sorted().toList();
        require(after.contains(ungroupedId), "The selected ungrouped transaction was removed");
        require(after.contains(groupId), "The group was changed or removed");
        require(after.equals(before), "Cash reconciliation records changed despite the invalid selection");
    }

    /** Exercises the exception lifecycle on unmatched records containing apostrophes. */
    @Step("Verify exception processing for records with apostrophes")
    public void verifyExceptionProcessingForApostrophes(String attachmentPath) {
        filterByMatchStatus("UNMATCHED");
        List<WebElement> quotedCells = driver.findElements(quotedDescriptions);
        require(quotedCells.size() >= 2, "The event must provide at least two unmatched records with apostrophes");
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
        String assignment = "Apostrophe assignment";

        // Save asset IDs before refreshing because the original grid elements may be replaced.
        createException(quotedCells.get(0), exceptionName, label, comment, assignment);
        refresh();
        String exceptionId = assertExceptionRow(firstAssetId, exceptionName, label, comment);
        attachFile(findCashRowByAssetId(firstAssetId).findElement(descriptionCell), attachmentPath);
        WebElement secondCell = findCashRowByAssetId(secondAssetId).findElement(descriptionCell);
        require(secondCell.getText().contains("'"), "The second record must contain an apostrophe");
        addToException(secondCell, exceptionName);
        refresh();
        verifyExceptionOnBothRecords(firstAssetId, secondAssetId, exceptionId, exceptionName, label, comment);

        // An edit applies to both assets; the edited comment replaces the previous one.
        String editedName = exceptionName + " edited";
        String editedLabel = "Edited apostrophe label";
        String editedAssignment = "Edited apostrophe assignment";
        String addedComment = "Additional apostrophe comment";
        editException(findCashRowByAssetId(firstAssetId).findElement(descriptionCell),
                editedName, editedLabel, editedAssignment, addedComment);
        refresh();
        verifyEditedException(firstAssetId, exceptionId, editedName, editedLabel, editedAssignment, addedComment);
        verifyEditedException(secondAssetId, exceptionId, editedName, editedLabel, editedAssignment, addedComment);

        // Removing one asset must leave the shared exception on the other asset.
        removeRecordFromException(findCashRowByAssetId(secondAssetId).findElement(descriptionCell));
        refresh();
        verifyRecordHasNoException(secondAssetId);
        verifyEditedException(firstAssetId, exceptionId, editedName, editedLabel, editedAssignment, addedComment);

        deleteException(findCashRowByAssetId(firstAssetId).findElement(descriptionCell));
        refresh();
        verifyRecordHasNoException(firstAssetId);
        verifyRecordHasNoException(secondAssetId);
    }

    /** Splits one unmatched credit asset into two records and returns the original and split IDs. */
    @Step("Split asset with description {description} into two credit records")
    public List<String> splitCashItem(String description, String originalAmount, String firstDescription, String firstAmount,
                              String secondDescription, String secondAmount) {
        filterByMatchStatus("UNMATCHED");
        List<WebElement> rows = findRowsByDescription(description);
        require(rows.size() == 1, "Expected one original record with description: " + description);
        WebElement original = rows.get(0);
        String originalId = original.findElement(assetIdCell).getText().trim();
        require(!originalId.isEmpty(), "Original split record has no asset ID");
        verifyRowAmountAndDirection(original, originalAmount, "CR");
        require(!firstDescription.equals(secondDescription), "Split descriptions must be distinct");
//        require(firstDescription.contains("'") && secondDescription.contains("'"),
//                "Both split descriptions must contain an apostrophe");
        openExceptionAction(original.findElement(descriptionCell), splitItemAction);
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // Pair fields by their form-row order only after both split rows are present.
        uiWait.until(ExpectedConditions.numberOfElementsToBeMoreThan(splitDescriptions, 1));
        List<WebElement> descriptions = driver.findElements(splitDescriptions);
        List<WebElement> amounts = driver.findElements(splitAmounts);
        List<WebElement> directions = driver.findElements(splitDirections);
        require(descriptions.size() == 2 && amounts.size() == 2 && directions.size() == 2,
                "Expected exactly two split rows in the form");
        replaceInput(descriptions.get(0), firstDescription);
        replaceInput(descriptions.get(1), secondDescription);
        replaceInput(amounts.get(0), firstAmount);
        replaceInput(amounts.get(1), secondAmount);
        for (WebElement direction : directions) {
            direction.click();
            uiWait.until(ExpectedConditions.elementToBeClickable(creditOption)).click();
        }
        uiWait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
        refresh();
        List<String> splitIds = verifySplitResults(originalId, description, firstDescription, firstAmount, secondDescription, secondAmount);
        // Callers use this order to remove the split and verify the original asset is restored.
        return List.of(originalId, splitIds.get(0), splitIds.get(1));
    }

    /** Verifies the original is replaced by two distinct split assets and returns their IDs. */
    @Step("Verify split records replaced asset {originalId}")
    public List<String> verifySplitResults(String originalId, String originalDescription, String firstDescription,
                                   String firstAmount, String secondDescription, String secondAmount) {
        require(driver.findElements(cashRows).stream().noneMatch(row ->
                        row.findElement(assetIdCell).getText().trim().equals(originalId)),
                "Original asset remains after splitting: " + originalId);
        require(findRowsByDescription(originalDescription).isEmpty(), "Original description remains after splitting");
        String firstId = verifySplitRow(firstDescription, firstAmount);
        String secondId = verifySplitRow(secondDescription, secondAmount);
        require(!firstId.equals(secondId) && !firstId.equals(originalId) && !secondId.equals(originalId),
                "Split asset IDs must be distinct from each other and the original asset ID");
        return List.of(firstId, secondId);
    }

    /** Verifies a split record's amount and direction and returns its asset ID. */
    @Step("Verify split record {description} has amount {amount} CR")
    public String verifySplitRow(String description, String amount) {
        List<WebElement> rows = findRowsByDescription(description);
        require(rows.size() == 1, "Expected one split record with description: " + description);
        verifyRowAmountAndDirection(rows.get(0), amount, "CR");
        String assetId = rows.get(0).findElement(assetIdCell).getText().trim();
        require(!assetId.isEmpty(), "Split record has no asset ID: " + description);
        return assetId;
    }

    /** Removes the split containing the specified split asset. */
    @Step("Remove split for asset {splitAssetId}")
    public void removeSplit(String splitAssetId) {
        openExceptionAction(findCashRowByAssetId(splitAssetId).findElement(descriptionCell), viewOrRemoveSplitAction);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(removeSplitButton)).click();
    }

    /** Checks that the original asset is restored and both split assets are absent from displayed rows. */
    @Step("Verify original asset {originalId} is restored and split assets {firstId} and {secondId} are absent")
    public void verifySplitRemoved(String originalId, String firstId, String secondId) {
        List<String> ids = driver.findElements(cashRows).stream()
                .map(row -> row.findElement(assetIdCell).getText().trim()).toList();
        require(ids.stream().filter(originalId::equals).count() == 1,
                "Expected exactly one restored original asset: " + originalId);
        require(!ids.contains(firstId), "First split asset remains after removal: " + firstId);
        require(!ids.contains(secondId), "Second split asset remains after removal: " + secondId);
    }

    /** Collects distinct nonempty asset IDs for displayed rows with the given description. */
    @Step("Capture {expectedCount} asset IDs with description {description}")
    public List<String> captureAssetIds(String description, int expectedCount) {
        List<String> ids = findRowsByDescription(description).stream()
                .map(row -> row.findElement(assetIdCell).getText().trim()).toList();
        require(ids.size() == expectedCount, "Expected " + expectedCount + " records with description: " + description);
        require(ids.stream().noneMatch(String::isEmpty) && ids.stream().distinct().count() == expectedCount,
                "Asset IDs must be nonempty and distinct for: " + description);
        return ids;
    }

    /** Selects the requested assets and verifies the displayed selection. */
    @Step("Select cash assets {assetIds}")
    public void selectCashAssets(List<String> assetIds) {
        require(!assetIds.isEmpty(), "At least one asset must be selected");
        // A normal click starts a fresh selection; control-clicks add the remaining assets.
        WebElement first = visibleCashDescriptionCell(assetIds.get(0));
        first.click();
        for (int i = 1; i < assetIds.size(); i++) {
            WebElement cell = visibleCashDescriptionCell(assetIds.get(i));
            new Actions(driver).keyDown(Keys.CONTROL).click(cell).keyUp(Keys.CONTROL).perform();
        }
        for (String id : assetIds) {
            require("true".equals(findCashRowByAssetId(id).getAttribute("aria-selected")),
                    "Asset was not selected: " + id);
        }
        require(driver.findElements(cashRows).stream()
                        .filter(row -> "true".equals(row.getAttribute("aria-selected"))).count() == assetIds.size(),
                "Unexpected cash assets are selected");
    }

    /** Scrolls an asset's description cell into view before it is clicked. */
    private WebElement visibleCashDescriptionCell(String assetId) {
        WebElement cell = findCashRowByAssetId(assetId).findElement(descriptionCell);
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", cell);
        return cell;
    }

    /** Creates a group for the selected assets and returns its generated asset ID. */
    @Step("Group assets {assetIds} with description {description}")
    public String createCashGroup(List<String> assetIds, String description) {
        selectCashAssets(assetIds);
        rightClickCashRecord(visibleCashDescriptionCell(assetIds.get(0)));
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        uiWait.until(ExpectedConditions.elementToBeClickable(groupItemsButton)).click();
        replaceInput(uiWait.until(ExpectedConditions.visibilityOfElementLocated(groupDescription)), description);
        String groupId = uiWait.until(ExpectedConditions.visibilityOfElementLocated(groupAssetId)).getAttribute("value").trim();
        require(!groupId.isEmpty() && !assetIds.contains(groupId), "Group must have a distinct asset ID");
        uiWait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
        return groupId;
    }

    /** Adds the specified assets to an existing cash group. */
    @Step("Add assets {assetIds} to group {groupId}")
    public void addCashAssetsToGroup(String groupId, List<String> assetIds) {
        List<String> selection = new java.util.ArrayList<>();
        selection.add(groupId);
        selection.addAll(assetIds);
        selectCashAssets(selection);
        rightClickCashRecord(visibleCashDescriptionCell(groupId));
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        uiWait.until(ExpectedConditions.elementToBeClickable(addItemsToGroupAction)).click();
        uiWait.until(ExpectedConditions.elementToBeClickable(updateGroupButton)).click();
    }

    /** Removes the specified cash group through its group dialog. */
    @Step("Remove cash group {groupId}")
    public void removeCashGroup(String groupId) {
        selectCashAssets(List.of(groupId));
        rightClickCashRecord(visibleCashDescriptionCell(groupId));
        openViewOrRemoveGroup();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(removeGroupAction)).click();
    }

    /** Checks presence and absence of asset IDs among the currently rendered grid rows. */
    @Step("Verify present assets {presentIds} and absent assets {absentIds}")
    public void verifyCashAssetPresence(List<String> presentIds, List<String> absentIds) {
        List<String> ids = driver.findElements(cashRows).stream()
                .map(row -> row.findElement(assetIdCell).getText().trim()).toList();
        for (String id : presentIds) {
            require(ids.stream().filter(id::equals).count() == 1, "Expected exactly one asset: " + id);
        }
        for (String id : absentIds) {
            require(!ids.contains(id), "Asset should not be present: " + id);
        }
    }

    /** Finds rendered cash rows whose description exactly matches the supplied text. */
    private List<WebElement> findRowsByDescription(String description) {
        return driver.findElements(cashRows).stream()
                .filter(row -> row.findElement(descriptionCell).getText().trim().equals(description)).toList();
    }

    /** Verifies a cash row's numeric amount and debit/credit direction. */
    private void verifyRowAmountAndDirection(WebElement row, String amount, String direction) {
        String displayedAmount = row.findElement(amountCell).getText().trim().replace(",", "").replace(" ", "");
        // Compare numeric values rather than display formatting or decimal scale.
        try {
            require(new BigDecimal(displayedAmount).compareTo(new BigDecimal(amount)) == 0,
                    "Expected amount " + amount + " but found " + displayedAmount);
        } catch (NumberFormatException e) {
            throw new AssertionError("Invalid displayed amount: " + displayedAmount, e);
        }
        require(row.findElement(dbCrCell).getText().trim().equalsIgnoreCase(direction),
                "Expected direction " + direction);
    }

    /** Uploads a file to a cash record and verifies its name in the attachment dialog. */
    @Step("Attach file name with apostrophe and verify it appears in the attachments list")
    public void attachFile(WebElement targetCell, String filePath) {
        Path path = Path.of(filePath).toAbsolutePath().normalize();
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        openExceptionAction(targetCell, attachFiles);
        uiWait.until(ExpectedConditions.presenceOfElementLocated(attachmentInput)).sendKeys(path.toString());
        uiWait.until(ExpectedConditions.elementToBeClickable(normalizedSubmitButton)).click();
        waitUtil.waitFor(5);
        String fileName = path.getFileName().toString();
        require(driver.findElements(attachmentNames).stream()
                        .anyMatch(element -> element.getText().trim().equals(fileName)),
                "Attachment not found: " + fileName);
        uiWait.until(ExpectedConditions.elementToBeClickable(closeDialogBox)).click();
        waitUtil.waitFor(3);
    }

    /** Creates an exception on a cash record with the supplied details. */
    @Step("Create exception {exceptionName} with assignment, label and comment")
    public void createException(WebElement targetCell, String exceptionName, String label, String comment, String assignment) {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        targetCell.click();
        new Actions(driver).contextClick(targetCell).perform();
        uiWait.until(ExpectedConditions.elementToBeClickable(createExceptionAction)).click();
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(exceptionNameInput)).sendKeys(exceptionName);
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(exceptionAssignmentInput)).sendKeys(assignment);
        driver.findElement(labelInput).sendKeys(label);
        driver.findElement(addCommentsPlusIcon).click();
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(commentsInput)).sendKeys(comment);
        uiWait.until(ExpectedConditions.elementToBeClickable(normalizedSubmitButton)).click();
    }

    /** Adds a cash record to an existing exception selected by name. */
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

    /** Updates the exception name, assignment, label and comment for a cash record. */
    @Step("Edit exception to {exceptionName} with assignment, label and comment")
    public void editException(WebElement targetCell, String exceptionName, String label, String assignment, String comment) {
        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        openExceptionAction(targetCell, editOrRemoveExceptionAction);
        replaceInput(uiWait.until(ExpectedConditions.visibilityOfElementLocated(exceptionNameInput)), exceptionName);
        replaceInput(uiWait.until(ExpectedConditions.visibilityOfElementLocated(exceptionAssignmentInput)), assignment);
        replaceInput(uiWait.until(ExpectedConditions.visibilityOfElementLocated(labelInput)), label);
        uiWait.until(ExpectedConditions.elementToBeClickable(addCommentsPlusIcon)).click();
        uiWait.until(ExpectedConditions.visibilityOfElementLocated(commentsInput)).sendKeys(comment);
        uiWait.until(ExpectedConditions.elementToBeClickable(normalizedSubmitButton)).click();
    }

    /** Removes a cash record from its exception without deleting the exception itself. */
    @Step("Remove a record from its exception")
    public void removeRecordFromException(WebElement targetCell) {
        openExceptionAction(targetCell, removeExceptionAction);
    }

    /** Deletes the exception associated with a cash record through the edit dialog. */
    @Step("Delete the exception for a record")
    public void deleteException(WebElement targetCell) {
        openExceptionAction(targetCell, editOrRemoveExceptionAction);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(removeExceptionButton)).click();
    }

    /** Selects a cash cell and invokes the specified context-menu action. */
    private void openExceptionAction(WebElement targetCell, By action) {
        targetCell.click();
        new Actions(driver).contextClick(targetCell).perform();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(action)).click();
    }

    /** Replaces the current input value using select-all and typing. */
    private void replaceInput(WebElement input, String value) {
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
    }

    /** Verifies the edited exception details and unchanged exception ID for an asset. */
    @Step("Verify edited exception {exceptionId} and comment for asset {assetId}")
    public void verifyEditedException(String assetId, String exceptionId, String name, String label,
                                      String assignment, String editedComment) {
        require(assertExceptionRow(assetId, name, label, editedComment).equals(exceptionId),
                "Exception ID changed for asset " + assetId);
        WebElement row = findCashRowByAssetId(assetId);
        require(row.findElement(assignmentCell).getText().trim().equals(assignment),
                "Assignment does not match for asset " + assetId);
    }

    /** Verifies that an asset's exception ID is blank. */
    @Step("Verify asset {assetId} has no exception")
    public void verifyRecordHasNoException(String assetId) {
        require(findCashRowByAssetId(assetId).findElement(exceptionIdCell).getText().trim().isEmpty(),
                "Asset " + assetId + " still has an exception");
    }

    /** Verifies that both assets share the expected exception and details. */
    @Step("Verify records {firstAssetId} and {secondAssetId} retain exception {exceptionId} and its details")
    private void verifyExceptionOnBothRecords(String firstAssetId, String secondAssetId, String exceptionId,
                                              String exceptionName, String label, String comment) {
        require(assertExceptionRow(firstAssetId, exceptionName, label, comment).equals(exceptionId),
                "The original record's exception changed after adding another record");
        require(assertExceptionRow(secondAssetId, exceptionName, label, comment).equals(exceptionId),
                "The second record was not added to the created exception");
    }

    /** Finds the unique rendered cash row for an asset ID. */
    private WebElement findCashRowByAssetId(String assetId) {
        List<WebElement> rows = driver.findElements(cashRows)
                .stream().filter(row -> row.findElement(assetIdCell).getText().trim().equals(assetId))
                .toList();
        require(rows.size() == 1, "Expected one cash record for asset ID " + assetId);
        return rows.get(0);
    }

    /** Verifies an asset's exception details and returns its nonempty exception ID. */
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

    /** Refreshes the cash reconciliation grid and waits for its loaders to disappear. */
    public void refresh() {
        Allure.step("Manual refresh on Cash Recon page");
        eleUtil.doClick(refreshButton, AppConstants.time10);
        waitUtil.waitFor(1);
        eleUtil.waitForElementToDisappear(pageLoader, AppConstants.time3, AppConstants.time10);
        eleUtil.waitForElementToDisappear(cashReconDataLoader, AppConstants.time3, AppConstants.time10);
        waitUtil.waitFor(1);

    }

}
