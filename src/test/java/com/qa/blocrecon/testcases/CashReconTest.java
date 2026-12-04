package com.qa.blocrecon.testcases;

import com.qa.blocrecon.base.BaseTest;
import com.qa.blocrecon.factory.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import utils.FileAttachmentUtil;
import utils.TestListener;
import com.qa.blocrecon.pages.*;
import com.qa.blocrecon.records.EventRuleHierarchiesPageDTO;
import com.qa.blocrecon.queries.queries;
import com.qa.blocrecon.utils.*;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Listeners(TestListener.class)
public class CashReconTest extends BaseTest {

    private LoginPage loginPage;
    private GridPage gridPage;
    private HomePage homePage;
    private EventRuleHierarchiesPage eventRuleHierarchiesPage;
    private SourceExplorerPage sourceExplorerPage;
    private CashItemsPage cashItemsPage;
    private ReconConfigurationPage reconConfigurationPage;
    private CashReconPage cashReconPage;
    private CashBalancesPage cashBalancesPage;
    private SignOffPage signOffPage;
    private EventRuleHierarchiesPageDTO eventRuleHierarchiesPageDTO;

    @BeforeClass
    public void loadTestData() {
        eventRuleHierarchiesPageDTO = JsonDataReader.getEventRuleHierarchiesPageData();
        System.out.println(eventRuleHierarchiesPageDTO);
    }

    @BeforeMethod
    public void loginToApp() {
        loginPage = new LoginPage(driver);
        homePage = loginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username"), prop.getProperty("password"));
        homePage.disableResponsiveSidebar();
    }

    private final Map<String, String> cashDashboardsColumnKeyMapping = Map.ofEntries(
            Map.entry("account", "Account"),
            Map.entry("status", "Status"),
            Map.entry("subaccount", "Sub Account"),
            Map.entry("currency", "Currency"),
            Map.entry("baseamount", "Base Amount"),
            Map.entry("basecurrency", "Base Currency"),
            Map.entry("db_cr", "DB/CR"),
            Map.entry("amount", "Amount"),
            Map.entry("fund", "Fund"),
            Map.entry("fundgroup", "Fund Group"),
            Map.entry("openingbalance", "Opening Balance"),
            Map.entry("openingbalance_dbcr", "Opening Balance DB/CR"),
            Map.entry("closingbalance", "Closing Balance"),
            Map.entry("closingbalance_dbcr", "Closing Balance DB/CR"),
            Map.entry("itemdate", "Item Date"),
            Map.entry("openingbalancedate", "Opening Balance Date"),
            Map.entry("closingbalancedate", "Closing Balance Date"),
            Map.entry("description", "Description"),
            Map.entry("expected_description", "Description"),
            Map.entry("status_details", "Status Details"),
            Map.entry("batch_id", "Batch ID"),
            Map.entry("source_batch_id", "Source Batch ID")
    );

    private final Map<String, String> sourceColumnKeyMapping = Map.ofEntries(
            Map.entry("account", "Account"),
            Map.entry("status", "Status"),
            Map.entry("subaccount", "Sub Account"),
            Map.entry("currency", "Currency"),
            Map.entry("baseamount", "Base Amount"),
            Map.entry("basecurrency", "Base Currency"),
            Map.entry("dbcr_4", "DB/CR"),
            Map.entry("amount", "Amount"),
            Map.entry("datefield", "dateField"),
            Map.entry("datetimefield", "dateTimeField"),
            Map.entry("booleanfield", "booleanField"),
            Map.entry("fund", "Fund"),
            Map.entry("fundgroup", "Fund Group"),
            Map.entry("openingbalance", "Opening Balance"),
            Map.entry("openingbalancedbcr_5", "Opening Balance DB/CR"),
            Map.entry("closingbalance", "Closing Balance"),
            Map.entry("closingbalancedbcr_7", "Closing Balance DB/CR"),
            Map.entry("itemdate", "Item Date"),
            Map.entry("openingbalancedate", "Opening Balance Date"),
            Map.entry("closingbalancedate", "Closing Balance Date"),
            Map.entry("cashbalanceclosingbalancedate", "CLOSINGBALANCEDATE"),
            Map.entry("description", "Description"),
            Map.entry("status_details", "Status Details"),
            Map.entry("batch_id", "Batch ID"),
            Map.entry("source_batch_id", "Source Batch ID")
    );

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing valid data")
    @Test(priority = 1, groups = "Cash Items", description = "1a - Check if data is present in source")
    public void _1a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "dbcr_4", "openingbalance",
                "openingbalancedbcr_5", "closingbalance", "closingbalancedbcr_7", "itemdate", "openingbalancedate",
                "closingbalancedate");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getImportData()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to source explorer and select source
        sourceExplorerPage = homePage.goToSourceExplorer();
        sourceExplorerPage.selectSource("auto1");

        // 4. Check if source table is not empty
        Assert.assertTrue(sourceExplorerPage.isSourcesDataPresent(), "Source table is empty but event is completed");

        // 5. Fetch data from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", sourceColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 6. Fetch required data from source through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> sourceGridData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : sourceGridData)
//            System.out.println(row);

        // 7. Compare Excel data with source data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, sourceGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Source data validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing valid data")
    @Test(priority = 2, groups = "Cash Items", description = "1b - Check if data is present with Validated status in cash items")
    public void _1b() throws Exception {

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getImportData()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumns);
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 7. Compare Excel data with cash items data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, cashItemsGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing valid data")
    @Test(priority = 3, groups = "Cash Items", description = "1c - Check if entries are recorded properly in cash balances")
    public void _1c() throws Exception {

        /*  Assumptions:
            1. Test data is properly imported to the source
               (This test case does not perform source vs test data validation)

            2. Test data has flown into cash items after validations
               (This test case does not perform cash items vs enriched source data validation)
         */

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumnsFromCashItems = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "batch_id", "source_batch_id");

        List<String> requiredColumnsFromCashBalances = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "balance_id");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getImportData()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 4. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 5. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumnsFromCashItems, "cashItems_balancesValidation");
//      Debug print
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 6. Navigate to cash balances and select recon
        cashBalancesPage = homePage.goToCashBalances();
        cashBalancesPage.selectRecon(prop.getProperty("recon_name"));

        Assert.assertTrue(cashBalancesPage.isCashBalancesDataPresent(), "Cash balances table is empty but event is completed");

        // 7. Fetch required data from Cash Balances through UI
        List<Map<String, String>> cashBalancesData = gridPage.getGridRawData(requiredColumnsFromCashBalances, "cashBalances");
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashBalancesData)
//            System.out.println(row);

        // 8. Compare Cash Items data with Cash Balances data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(cashItemsGridData, cashBalancesData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items vs Cash Balances validation failed:\n"
                        + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 4, groups = "Cash Items", description = "2a - Check if data is present in the source")
    public void _2a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "dbcr_4", "openingbalance",
                "openingbalancedbcr_5", "closingbalance", "closingbalancedbcr_7", "itemdate", "openingbalancedate",
                "closingbalancedate");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to source explorer and select source
        sourceExplorerPage = homePage.goToSourceExplorer();
        sourceExplorerPage.selectSource("auto1");

        // 4. Check if source table is not empty
        Assert.assertTrue(sourceExplorerPage.isSourcesDataPresent(), "Source table is empty but event is completed");

        // 5. Fetch data from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", sourceColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 6. Fetch required data from source through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> sourceGridData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : sourceGridData)
//            System.out.println(row);

        // 7. Compare Excel data with source data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, sourceGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Source data validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 5, groups = "Cash Items", description = "2b - Verify that no entries are recorded in cash balances for the failed subaccounts")
    public void _2b() throws Exception {

        /*  Assumptions:
            1. Test data is properly imported to the source
               (This test case does not perform source vs test data validation)

            2. Test data has flown into cash items after validations
               (This test case does not perform cash items vs enriched source data validation)
         */

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumnsFromCashItems = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "batch_id", "source_batch_id");

        List<String> requiredColumnsFromCashBalances = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "balance_id");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 4. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 5. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumnsFromCashItems, "cashItems_balancesValidation");
//      Debug print
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 6. Navigate to cash balances and select recon
        cashBalancesPage = homePage.goToCashBalances();
        cashBalancesPage.selectRecon(prop.getProperty("recon_name"));

        Assert.assertTrue(cashBalancesPage.isCashBalancesDataPresent(), "Cash balances table is empty but event is completed");

        // 7. Fetch required data from Cash Balances through UI
        List<Map<String, String>> cashBalancesData = gridPage.getGridRawData(requiredColumnsFromCashBalances, "cashBalances");
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashBalancesData)
//            System.out.println(row);

        // 8. Compare Cash Items data with Cash Balances data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(cashItemsGridData, cashBalancesData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items vs Cash Balances validation failed:\n"
                        + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 6, groups = "Cash Items", description = "2c - Opening/Closing balance inconsistent")
    public void _2c() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 7, groups = "Cash Items", description = "2d - Balance missing or inconsistent")
    public void _2d() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 8, groups = "Cash Items", description = "2e - Missing mandatory fields")
    public void _2e() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/missingMandatoryFieldsWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_missingMandatoryFields()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/missingMandatoryFieldsWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 9, groups = "Cash Items", description = "2f - Account mapping not found")
    public void _2f() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/accountMappingNotFoundWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_accountMappingNotFound()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/accountMappingNotFoundWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from single batch")
    @Test(priority = 10, groups = "Cash Items", description = "2g - Failed in transformation")
    public void _2g() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/failedInTransformationWithStatus.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_failedInTransformation()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventFailedOrCompletedWithError(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/failedInTransformationWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 11, groups = "Cash Items", description = "3a - Check if data is present in the source")
    public void _3a() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "dbcr_4", "openingbalance",
                "openingbalancedbcr_5", "closingbalance", "closingbalancedbcr_7", "itemdate", "openingbalancedate",
                "closingbalancedate");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to source explorer and select source
        sourceExplorerPage = homePage.goToSourceExplorer();
        sourceExplorerPage.selectSource("auto1");

        // 4. Check if source table is not empty
        Assert.assertTrue(sourceExplorerPage.isSourcesDataPresent(), "Source table is empty but event is completed");

        // 5. Fetch data from CSV
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        sourceColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        sourceColumnKeyMapping,
                        requiredColumns
                );

        // Append
        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> row : twoBatchesCombinedCsvData)
//            System.out.println(row);

        // 6. Fetch required data from source through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> sourceGridData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : sourceGridData)
//            System.out.println(row);

        // 7. Compare Excel data with source data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, sourceGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Source data validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 12, groups = "Cash Items", description = "3b - Verify that no entries are recorded in cash balances for the failed subaccounts")
    public void _3b() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        /*  Assumptions:
            1. Test data is properly imported to the source
               (This test case does not perform source vs test data validation)

            2. Test data has flown into cash items after validations
               (This test case does not perform cash items vs enriched source data validation)
         */

        boolean isBugStillPresent = false;

        if (isBugStillPresent) {
            throw new SkipException("Skipping due to known bug");
        }

        // 0. Define the list of required columns required for validation
        List<String> requiredColumnsFromCashItems = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "batch_id", "source_batch_id");

        List<String> requiredColumnsFromCashBalances = Arrays.asList("account", "fund", "subaccount", "currency", "closingbalance",
                "closingbalance_dbcr", "balance_id");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 4. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 5. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumnsFromCashItems, "cashItems_balancesValidation");

//      Debug print
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 6. Navigate to cash balances and select recon
        cashBalancesPage = homePage.goToCashBalances();
        cashBalancesPage.selectRecon(prop.getProperty("recon_name"));

        Assert.assertTrue(cashBalancesPage.isCashBalancesDataPresent(), "Cash balances table is empty but event is completed");

        // 7. Fetch required data from Cash Balances through UI
        List<Map<String, String>> cashBalancesData = gridPage.getGridRawData(requiredColumnsFromCashBalances, "cashBalances");
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashBalancesData)
//            System.out.println(row);

        // 8. Compare Cash Items data with Cash Balances data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(cashItemsGridData, cashBalancesData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items vs Cash Balances validation failed:\n"
                        + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 13, groups = "Cash Items", description = "3c - Opening/Closing balance inconsistent")
    public void _3c() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 14, groups = "Cash Items", description = "3d - Opening balance inconsistent with last closing balance")
    public void _3d() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingInconsistentWithLastClosing()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 15, groups = "Cash Items", description = "3e - Balance missing or inconsistent")
    public void _3e() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/balanceMissingOrInconsistentWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/balanceMissingOrInconsistentWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/balanceMissingOrInconsistentWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/balanceMissingOrInconsistentWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from 2 batches")
    @Test(priority = 16, groups = "Cash Items", description = "3f - Missing mandatory fields")
    public void _3f() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/missingMandatoryFieldsWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/missingMandatoryFieldsWithStatus2.csv");
        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_missingMandatoryFields()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/missingMandatoryFieldsWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/missingMandatoryFieldsWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from two batches")
    @Test(priority = 17, groups = "Cash Items", description = "3g - Account mapping not found")
    public void _3g() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/accountMappingNotFoundWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/accountMappingNotFoundWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_accountMappingNotFound()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/accountMappingNotFoundWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/accountMappingNotFoundWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from two batches")
    @Test(priority = 18, groups = "Cash Items", description = "3h - Failed in transformation")
    public void _3h() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/failedInTransformationWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/failedInTransformationWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_failedInTransformation()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventFailedOrCompletedWithError(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/failedInTransformationWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/failedInTransformationWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : secondBatchCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Importing invalid data from two batches")
    @Test(priority = 19, groups = "Cash Items", description = "3i (Expected failure) - Duplicate batches identified")
    public void _3i() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/duplicateBatchIdentifiedWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/duplicateBatchIdentifiedWithStatus2.csv");

        boolean isBugStillPresent = false;

        if (isBugStillPresent) {
            throw new SkipException("Skipping due to known bug");
        }

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_duplicateBatchIdentified()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/duplicateBatchIdentifiedWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/duplicateBatchIdentifiedWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Have calculations and check citems dashboard")
    @Test(priority = 20, groups = "Cash Items", description = "4a - Calculation on Description field & data with Validated status. Check whether calculation is applied properly and the status remains unchanged")
    public void _4a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case4/4a_AfterCalculation.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_4a()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/case4/4a_AfterCalculation.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumns);
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 7. Compare Excel data with cash items data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, cashItemsGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Have calculations and check citems dashboard")
    @Test(priority = 21, groups = "Cash Items", description = "4b - Calculation on DB/CR field such that status changes to Failed and data with Validated status. Check if calculation is applied properly and the status and status details is changed as expected (Opening/Closing balance inconsistent)")
    public void _4b() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case4/4b_AfterCalculation.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_4b()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/case4/4b_AfterCalculation.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumns);
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 7. Compare Excel data with cash items data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, cashItemsGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Have calculations and check citems dashboard")
    @Test(priority = 22, groups = "Cash Items", description = "4d - Calculation on DB/CR field such that status changes to Failed and data with Validated status. Check if calculation is applied properly and the status and status details is changed as expected (Balance missing or Inconsistent)")
    public void _4d() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case4/4d_AfterCalculation.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_4d()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/case4/4d_AfterCalculation.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumns);
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 7. Compare Excel data with cash items data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, cashItemsGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Have calculations and check citems dashboard")
    @Test(priority = 23, groups = "Cash Items", description = "4e - Calculation on Account/Sub Account field such that status changes to Failed and data with Validated status. Check if calculation is applied properly and the status and status details is changed as expected (Account Mapping not found)")
    public void _4e() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case4/4e_AfterCalculation.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_4e()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/case4/4e_AfterCalculation.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Fetch required data from Cash Items through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> cashItemsGridData = gridPage.getGridRawData(requiredColumns);
//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : cashItemsGridData)
//            System.out.println(row);

        // 7. Compare Excel data with cash items data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, cashItemsGridData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 24, groups = "Cash Items", description = "7a - Ignore Item")
    public void _7a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        String firstFailedAssetId = cashItemsPage.getAssetIdForFirstFailedRecord();
        System.out.println(firstFailedAssetId);

        cashItemsPage.ignoreItem();

        Assert.assertEquals(cashItemsPage.getStatusBasedOnAssetId(cashItemsPage.getStatusBasedOnAssetId(firstFailedAssetId)), "Ignored", "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 25, groups = "Cash Items", description = "7b - Ignore Batch")
    public void _7b() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        cashItemsPage.ignoreBatch();

        List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(cashItemsPage.getBatchIdForFirstFailedRecord());
        boolean allIgnored = statusListFromUi.stream()
                .allMatch(status -> status.equals("Ignored"));
        Assert.assertTrue(allIgnored, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 26, groups = "Cash Items", description = "7c - Ignore File")
    public void _7c() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        cashItemsPage.ignoreFile();

        List<String> statusListFromUi = cashItemsPage.getStatusBasedOnFileName("balanceMissingOrInconsistentWithStatus.xlsx");
//        System.out.println(statusListFromUi);
        boolean allIgnored = statusListFromUi.stream()
                .allMatch(status -> status.equals("Ignored"));
        Assert.assertTrue(allIgnored, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
        @Test(priority = 27, groups = "Cash Items", description = "7f - Add Item to Batch")
    public void _7f() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case7/7f_file1.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/case7/7f_file2.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_7f()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );
        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.addItemToBatch();

        List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);
        boolean allValidated = statusListFromUi.stream()
                .allMatch(status -> status.equals("Validated"));
        Assert.assertTrue(allValidated, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 26, groups = "Cash Items", description = "7g - Update Batch Balances")
    public void _7g() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.updateBatchBalances(4500);

        List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);
        boolean allValidated = statusListFromUi.stream()
                .allMatch(status -> status.equals("Validated"));
        Assert.assertTrue(allValidated, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 27, groups = "Cash Items", description = "7h - Add batch")
    public void _7h() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingInconsistentWithLastClosing()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.addBatchAndReprocess();

        List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);
        boolean allValidated = statusListFromUi.stream()
                .allMatch(status -> status.equals("Validated"));
        Assert.assertTrue(allValidated, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions on cash items dashboard without maker checker")
    @Test(priority = 27, groups = "Cash Items", description = "7i - Approve Duplicates")
    public void _7i() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_7i()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.approveDuplicates();

        List<String> statusListFromUi = cashItemsPage.getStatusDetailsBasedOnBatchId(batchIdForFirstFailedRecord);
        boolean statusCheck = statusListFromUi.stream()
                .allMatch(status -> status.equals("Duplicate Batch Identified"));
        Assert.assertFalse(statusCheck, "Wrong status");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 28, groups = "Cash Items", description = "6a - Ignore Item")
    public void _6a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // Store the Chrome driver instance for switching back later
        WebDriver chromeDriver = driver;

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));


        gridPage.adjustZoom(15);
        String firstFailedAssetId = cashItemsPage.getAssetIdForFirstFailedRecord();
        System.out.println(firstFailedAssetId);

        cashItemsPage.ignoreItem();

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            // Perform validation in Chrome
            Assert.assertEquals(cashItemsPage.getStatusBasedOnAssetId(firstFailedAssetId), "Ignored", "Wrong status");

        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 29, groups = "Cash Items", description = "6b - Ignore Batch")
    public void _6b() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        WebDriver chromeDriver = driver;

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        cashItemsPage.ignoreBatch();

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(cashItemsPage.getBatchIdForFirstFailedRecord());
            boolean allIgnored = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Ignored"));
            Assert.assertTrue(allIgnored, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 30, groups = "Cash Items", description = "6c - Ignore File")
    public void _6c() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        WebDriver chromeDriver = driver;

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        cashItemsPage.ignoreFile();

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusBasedOnFileName("balanceMissingOrInconsistentWithStatus.xlsx");
//        System.out.println(statusListFromUi);
            boolean allIgnored = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Ignored"));
            Assert.assertTrue(allIgnored, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();

        }

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 31, groups = "Cash Items", description = "6f - Add Item to Batch")
    public void _6f() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/case7/7f_file1.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/case7/7f_file2.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        WebDriver chromeDriver = driver;

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getCase_7f()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );
        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.addItemToBatch();

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);
            boolean allValidated = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Validated"));
            Assert.assertTrue(allValidated, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 32, groups = "Cash Items", description = "6g - Update Batch Balances")
    public void _6g() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        WebDriver chromeDriver = driver;

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Cash Items validation failed:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.updateBatchBalances(4500);

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);
            boolean allValidated = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Validated"));
            Assert.assertTrue(allValidated, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 33, groups = "Cash Items", description = "6h - Add Batch")
    public void _6h() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");
        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "db_cr", "amount", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        WebDriver chromeDriver = driver;

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingInconsistentWithLastClosing()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Read the required columns from the CSV file
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus1.csv");

        List<Map<String, String>> twoBatchesCombinedCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is1,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        InputStream is2 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/csvFiles/openingInconsistentWithLastClosingWithStatus2.csv");

        List<Map<String, String>> secondBatchCsvData =
                CsvUtil.readCsvNormalizedWithRequiredHeaders(
                        is2,
                        cashDashboardsColumnKeyMapping,
                        requiredColumns
                );

        twoBatchesCombinedCsvData.addAll(secondBatchCsvData);

//      Debug print
//        for (Map<String, String> excelDatum : twoBatchesCombinedCsvData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(twoBatchesCombinedCsvData, rawData);

        Assert.assertTrue(comparisonErrors.isEmpty(),
                "Data mismatch in Cash Items:\n" + String.join("\n", comparisonErrors));

        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.addBatch();

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.reprocess();
//            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusBasedOnBatchId(batchIdForFirstFailedRecord);

//          // Debug print
//          System.out.println("\n");
//          System.out.println(statusListFromUi);

            boolean allValidated = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Validated"));
            Assert.assertTrue(allValidated, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Right click actions with maker checker enabled")
    @Test(priority = 34, groups = "Cash Items", description = "6i - Approve Duplicates")
    public void _6i() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details");

        WebDriver chromeDriver = driver;

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("mc_recon_name"),
                eventRuleHierarchiesPageDTO.getCase_7i()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("mc_recon_id")
        );

        // 3. Fetch data with status and status details from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/correctAutomationWithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        String batchIdForFirstFailedRecord = cashItemsPage.getBatchIdForFirstFailedRecord();

        cashItemsPage.approveDuplicates();

        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();

            CashItemsPage edgeCashItemsPage = edgeHomePage.goToCashItems();
            edgeCashItemsPage.selectRecon(prop.getProperty("mc_recon_name"));

            GridPage edgeGridPage = new GridPage(edgeDriver);
            edgeGridPage.adjustZoom(15);
            edgeCashItemsPage.approve();
            edgeGridPage.adjustZoom(100);

            // Switch back to Chrome for validation
            driver = chromeDriver;
            cashItemsPage.refresh();

            List<String> statusListFromUi = cashItemsPage.getStatusDetailsBasedOnBatchId(batchIdForFirstFailedRecord);
            boolean statusCheck = statusListFromUi.stream()
                    .allMatch(status -> status.equals("Duplicate Batch Identified"));
            Assert.assertFalse(statusCheck, "Wrong status");
        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Check right click actions for certain failure messages")
    @Test(priority = 35, groups = "Cash Items", description = "8a - Opening/Closing Balance Inconsistent- Add Item to Batch, Update Batch Balances")
    public void _8a() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/openingClosingInconsistentWithStatus.xlsx");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_openingClosingInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        cashItemsPage.rightClickFirstFailedRecord();

        //System.out.println(cashItemsPage.getRightClickActionsList());

        List<String> expectedRightClickOptions = List.of("Ignore Item", "Ignore Batch", "Ignore File", "Add Item to Batch", "Update Batch Balances");
        List<String> unexpectedRightClickOptions = List.of("Add Batch");
        List<String> actualRightClickOptions = List.of(cashItemsPage.getRightClickActionsList().get(0).split("\\R"));

//        System.out.println(expectedRightClickOptions);
//        System.out.println(actualRightClickOptions);

        softAssert.assertTrue(actualRightClickOptions.containsAll(expectedRightClickOptions), "Expected right click action not found");
        softAssert.assertTrue(!actualRightClickOptions.containsAll(unexpectedRightClickOptions), "Unexpected right click action found");
        softAssert.assertAll();

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Check right click actions for certain failure messages")
    @Test(priority = 36, groups = "Cash Items", description = "8b - Opening balance inconsistent with last closing balance - Add Batch, Update Batch Balances")
    public void _8b() throws Exception {

        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus1.csv");
        FileAttachmentUtil.attachCsv("dataFiles/csvFiles/openingClosingInconsistentWithStatus2.csv");

        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB2_openingInconsistentWithLastClosing()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        cashItemsPage.rightClickFirstFailedRecord();

        //System.out.println(cashItemsPage.getRightClickActionsList());

        List<String> expectedRightClickOptions = List.of("Ignore Item", "Ignore Batch", "Ignore File", "Add Batch", "Update Batch Balances");
        List<String> unexpectedRightClickOptions = List.of("Add Item to Batch");
        List<String> actualRightClickOptions = List.of(cashItemsPage.getRightClickActionsList().get(0).split("\\R"));

//        System.out.println(expectedRightClickOptions);
//        System.out.println(actualRightClickOptions);

        softAssert.assertTrue(actualRightClickOptions.containsAll(expectedRightClickOptions), "Expected right click action not found");
        softAssert.assertTrue(!actualRightClickOptions.containsAll(unexpectedRightClickOptions), "Unexpected right click action found");
        softAssert.assertAll();

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Check right click actions for certain failure messages")
    @Test(priority = 37, groups = "Cash Items", description = "8c - Balance missing or inconsistent - Update Batch Balances")
    public void _8c() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/balanceMissingOrInconsistentWithStatus.xlsx");

        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getB1_balanceMissingOrInconsistent()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        cashItemsPage.rightClickFirstFailedRecord();

        //System.out.println(cashItemsPage.getRightClickActionsList());

        List<String> expectedRightClickOptions = List.of("Ignore Item", "Ignore Batch", "Ignore File", "Update Batch Balances");
        List<String> unexpectedRightClickOptions = List.of("Add Item to Batch", "Add batch");
        List<String> actualRightClickOptions = List.of(cashItemsPage.getRightClickActionsList().get(0).split("\\R"));

//        System.out.println(expectedRightClickOptions);
//        System.out.println(actualRightClickOptions);

        softAssert.assertTrue(actualRightClickOptions.containsAll(expectedRightClickOptions), "Expected right click action not found");
        softAssert.assertTrue(!actualRightClickOptions.containsAll(unexpectedRightClickOptions), "Unexpected right click action found");
        softAssert.assertAll();

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Check right click actions for certain failure messages")
    @Test(priority = 38, groups = "Cash Items", description = "8d - When there is no Fund and Fund Group, Add Item to Batch should not be allowed")
    public void _8d() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case8/8d.xlsx");

        String setFundToNull = "update cr_accounts set fund=null where account='AUTO4';";

        queries dbQueries = new queries(dbUtil);
        dbQueries.executeQuery(setFundToNull, "Setting fund to null for a subaccount using DB query");

        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_8d()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        cashItemsPage.addItemToBatchWithoutWaits();
        String toastMessage = cashItemsPage.getToastMessage();

        String setFundValue = "update cr_accounts set fund='F4' where account='AUTO4';";
        dbQueries.executeQuery(setFundValue, "Repopulate fund for the subaccount using DB query");

        Assert.assertTrue(toastMessage.contains("Add Item To Batch Failed"), "Add item to batch should not be allowed, but was allowed");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("Cash Items")
    @Story("Check right click actions for certain failure messages")
    @Test(priority = 39, groups = "Cash Items", description = "8e - When there is no Fund and Fund Group, Add Batch should not be allowed")
    public void _8e() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/case8/8e_1.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/case8/8e_2.xlsx");

        String setFundToNull = "update cr_accounts set fund=null where account='AUTO4';";

        queries dbQueries = new queries(dbUtil);
        dbQueries.executeQuery(setFundToNull, "Setting fund to null for a subaccount using DB query");

        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCase_8e()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        cashItemsPage.addBatchWithoutWaits();
        String toastMessage = cashItemsPage.getToastMessage();
        System.out.println(toastMessage);

        String setFundValue = "update cr_accounts set fund='F4' where account='AUTO4';";
        dbQueries.executeQuery(setFundValue, "Repopulate fund for the subaccount using DB query");

        Assert.assertTrue(toastMessage.contains("Add Item To Batch Failed"), "Add item to batch should not be allowed, but was allowed");
    }
    /********************************************** Production Issues *************************************************/

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD11 - Fund and fund group lookup after reprocess")
    @Test(priority = 40, groups = "Prod Issues", description = "PROD11 - Fund and fund group lookup after reprocess")
    public void _PROD1() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/prod1.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/prod1_after.xlsx");

        /*
          Assumptions:
          1. Test data is properly imported to the source
             (This test case does not perform source vs test data validation)
        */

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "currency", "amount", "db_cr", "openingbalance",
                "openingbalance_dbcr", "closingbalance", "closingbalance_dbcr", "itemdate", "openingbalancedate",
                "closingbalancedate", "status", "status_details", "fund", "fundgroup");

        String changeCurrencyToAED = "update cr_accounts_map set currency='AED' where account='AUTO1';";

        queries dbQueries = new queries(dbUtil);
        dbQueries.executeQuery(changeCurrencyToAED, "Modify currency to unmap the subaccount using DB query");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getProd1()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/prod1.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrorsBeforeReprocess =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrorsBeforeReprocess.isEmpty(),
                "Data mismatch before reprocess:\n" + String.join("\n", comparisonErrorsBeforeReprocess));

        String changeCurrencyToINR = "update cr_accounts_map set currency='INR' where account='AUTO1';";
        dbQueries.executeQuery(changeCurrencyToINR, "Rollback currency to properly remap the subaccount using DB query");

        cashItemsPage.waitFor(5);

        cashItemsPage.reprocess();

        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/prod1_after.xlsx");

        List<Map<String, String>> excelDataAfterReprocess =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is1, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//        gridPage = new GridPage(driver);
        List<Map<String, String>> rawDataAfterReprocess = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrorsAfterReprocess =
                ListUtil.compare2DMapsWithDetails(excelDataAfterReprocess, rawDataAfterReprocess);

        softAssert.assertTrue(comparisonErrorsAfterReprocess.isEmpty(),
                "Data mismatch after reprocess:\n" + String.join("\n", comparisonErrorsAfterReprocess));
        softAssert.assertAll();
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD15 - Transformation errors in API Import - Event & Citems statuses")
    @Test(priority = 41, groups = "Prod Issues", description = "PROD15 - Transformation errors in API Import - Event & citems statuses")
    public void _PROD2() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/le_51_records.xlsx");

        List<String> requiredColumns = Arrays.asList("status", "status_details");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getLe_import()
        );

//         2. Backend verification (Event status validation)
        try {
            eventService.assertLatestEventFailedOrCompletedWithError(
                    prop.getProperty("recon_id")
            );
        } catch (AssertionError e) {
            softAssert.fail(e.getMessage());
        }

        // 3. Read the required columns from the excel file
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/le_51_records.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> excelDatum : excelData)
//            System.out.println(excelDatum);

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Items table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Status mismatch:\n" + String.join("\n", comparisonErrors));

        softAssert.assertAll();

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD24 - Group exists after grouped items removed")
    @Test(priority = 42, groups = "Prod Issues", description = "PROD24 - Group exists after grouped items removed")
    public void _PROD3() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/prod3.xlsx");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getprod_group_issue()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashReconPage = homePage.goToCashRecon();
        cashReconPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashReconPage.isCashReconDataPresent(), "Cash Recon table is empty but event is completed");

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        Assert.assertTrue(cashReconPage.groupItems().contains("Items Grouped Successfully"), "Grouping failed");
        String viewOrRemoveGroupToastMessage = cashReconPage.viewOrRemoveGroup();
        if (viewOrRemoveGroupToastMessage.equals("Application Crash Detected!")) {
            Assert.fail(viewOrRemoveGroupToastMessage);
        }
        Assert.assertTrue(viewOrRemoveGroupToastMessage.contains("Items Removed Successfully"), "View/Remove Group failed");
        cashReconPage.refresh();
        Assert.assertEquals(cashReconPage.filterByAssetId("|group"), 1, "Group not removed");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("Ungrouping is blocked when the selected record is not a group")
    @Test(groups = "Prod Issues", description = "Right-clicking a group must not ungroup a selected ordinary transaction")
    public void ungroupingIsBlockedForSelectedUngroupedTransaction() throws Exception {
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();
        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"), eventRuleHierarchiesPageDTO.getprod_group_issue());
        eventService.assertLatestEventCompleted(prop.getProperty("recon_id"));

        cashReconPage = homePage.goToCashRecon();
        cashReconPage.selectRecon(prop.getProperty("recon_name"));
        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);
        Assert.assertTrue(cashReconPage.groupItems().contains("Items Grouped Successfully"), "Grouping failed");
        cashReconPage.refresh();

        By assetCells = By.xpath("//div[@class='ag-center-cols-container']//div[@role='row']//div[@col-id='asset_id']");
        List<WebElement> cells = driver.findElements(assetCells);
        WebElement ungrouped = cells.stream().filter(cell -> !cell.getText().trim().isEmpty()
                && !cell.getText().contains("|group")).findFirst()
                .orElseThrow(() -> new AssertionError("Test requires an ungrouped transaction alongside the group"));
        WebElement grouped = cells.stream().filter(cell -> cell.getText().contains("|group")).findFirst()
                .orElseThrow(() -> new AssertionError("Test requires a grouped transaction"));
        List<String> before = cells.stream().map(cell -> cell.getText().trim()).sorted().toList();
        String ungroupedId = ungrouped.getText().trim();
        String groupId = grouped.getText().trim();

        ungrouped.click();
        Assert.assertEquals(ungrouped.findElement(By.xpath("ancestor::div[@role='row'][1]"))
                .getAttribute("aria-selected"), "true", "Ungrouped transaction was not selected");
        new Actions(driver).contextClick(grouped).perform();
        Assert.assertEquals(ungrouped.findElement(By.xpath("ancestor::div[@role='row'][1]"))
                .getAttribute("aria-selected"), "true", "Right-click changed the selected transaction");

        WebDriverWait uiWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        uiWait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[normalize-space()='View/Remove Group']"))).click();
        wait.waitFor(2);
        List<WebElement> removeGroup = driver.findElements(By.xpath("//*[self::button or self::span][normalize-space()='Remove Group']"));
        if (!removeGroup.isEmpty() && removeGroup.get(0).isDisplayed() && removeGroup.get(0).isEnabled()) {
            removeGroup.get(0).click();
            wait.waitFor(2);
        }
        Assert.assertTrue(driver.findElements(By.xpath("//button[normalize-space()='Update Group' or normalize-space()='Remove']"))
                        .stream().noneMatch(WebElement::isDisplayed),
                "Group editing remained available for an ordinary transaction");
        Assert.assertTrue(driver.findElements(By.xpath("//div[@class='notification-message' and contains(.,'Items Removed Successfully')]")).isEmpty(),
                "Ungrouping succeeded for an ordinary transaction");
        cashReconPage.refresh();
        List<String> after = driver.findElements(assetCells).stream().map(cell -> cell.getText().trim()).sorted().toList();
        Assert.assertTrue(after.contains(ungroupedId), "The selected ungrouped transaction was removed");
        Assert.assertTrue(after.contains(groupId), "The group was changed or removed");
        Assert.assertEquals(after, before, "Cash reconciliation records changed despite the invalid selection");
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD9 - Date filter issue in cash balances and sign off")
    @Test(priority = 43, groups = "Prod Issues", description = "PROD9 - Date filter issue in cash balances and sign off")
    public void _PROD4() {

        String insertRecordIntoBalanceTable =
                "INSERT INTO public.br_cbalances_autoRecon " +
                        "(closingbalancedate, balance_id, subaccount, account, currency, " +
                        "closingbalance, closingbalance_dbcr, balance_created_date, status, " +
                        "side_name, source_batch_id, bloc_recon_file_sequence_id, fund) " +
                        "VALUES (CURRENT_DATE, 'autoSub1_INR_BAT20260831365985697_BAT20260831365985697', " +
                        "'autoSub1', 'AUTO1', 'INR', 3600, 'CR', CURRENT_TIMESTAMP, 'Approved', " +
                        "'they', 'BAT20260831365985697', 'FILE20260831365985697_0', 'autoFund1');";

        String snapshotId = "SP0000" + ThreadLocalRandom.current().nextInt(10000, 100000);

        String insertSignOffRecord =
                "INSERT INTO public.st_rec_sign_off " +
                        "(recon_name, recon_type, sign_off_type, sign_off_date, created_date, " +
                        "created_by, approved_date, approved_by, snapshot_status, snapshot_id, " +
                        "status, recon_id, last_modified_date, last_modified_by, fund, " +
                        "error_description, is_override, validated_by) " +
                        "VALUES ('autoRecon', 'Cash Recon', 'End Of Day', CURRENT_DATE, " +
                        "CURRENT_TIMESTAMP, 'teamindia@recon.com', CURRENT_TIMESTAMP, " +
                        "'murali1@recon.com', 'PROCESSED', '" + snapshotId + "', 'Approved', " +
                        "'REC20250725000822999', CURRENT_TIMESTAMP, 'murali1@recon.com', " +
                        "'autoFund1', NULL, NULL, NULL);";

        List<String> requiredColumnsFromCashBalances = Arrays.asList("closingbalancedate");
        List<String> requiredColumnsFromSignOff = Arrays.asList("sign_off_date");

        queries dbQueries = new queries(dbUtil);
        String deleteTheCreatedBalanceEntry = "delete from br_cbalances_autoRecon where closingbalancedate = CURRENT_DATE;";
        String deleteTheCreatedSignoffEntry = "delete from st_rec_sign_off where sign_off_date = CURRENT_DATE;";

        try {
            dbQueries.executeQuery(insertRecordIntoBalanceTable, "Insert entry with today's date into cash balances table");

            cashBalancesPage = homePage.goToCashBalances();
            cashBalancesPage.selectRecon(prop.getProperty("recon_name"));
            cashBalancesPage.selectDateFilter("Today");

            boolean isDataPresentInBalancesAfterDateFilter = cashBalancesPage.isCashBalancesDataPresent();
            if (!isDataPresentInBalancesAfterDateFilter) {
                softAssert.fail("No records found in Cash Balances after date filter");
            }

            gridPage = new GridPage(driver);
            gridPage.adjustZoom(15);

            // Get required columns from Cash Balances dashboard
            List<Map<String, String>> closingBalanceDateFromUi = gridPage.getGridRawData(requiredColumnsFromCashBalances);

            // Debug print
    //        System.out.println("\n");
    //        for (Map<String, String> row : gridPage.getGridRawData(requiredColumnsFromCashBalances))
    //            System.out.println(row);

            // Check if all closing balance dates equal today's date
            LocalDate today = LocalDate.now();
            for (Map<String, String> row : closingBalanceDateFromUi) {
                String dateStr = row.get("cashbalanceclosingbalancedate");
                LocalDate rowDate = LocalDate.parse(dateStr);
                if (!rowDate.equals(today)) {
                    softAssert.fail("Expected all dates to be " + today + ", but found " + rowDate);
                }
            }

            dbQueries.executeQuery(insertSignOffRecord, "Insert a record with today's date in signoff table");

            signOffPage = homePage.goToSignOff();
            signOffPage.selectDateFilter("Today");

            boolean isDataPresentInSignOffAfterDateFilter = signOffPage.signOffDataPresent();
            if (!isDataPresentInSignOffAfterDateFilter) {
                softAssert.fail("No records found in Sign Off after Date Filter");
            }

            gridPage = new GridPage(driver);
            gridPage.adjustZoom(15);

            // Get required columns from Cash Balances dashboard
            List<Map<String, String>> signOffDateFromUi = gridPage.getGridRawData(requiredColumnsFromSignOff);

            for (Map<String, String> row : signOffDateFromUi) {
                String dateStr = row.get("sign_off_date");
                LocalDate rowDate = LocalDate.parse(dateStr);
                if (!rowDate.equals(today)) {
                    softAssert.fail("Expected all dates to be " + today + ", but found " + rowDate);
                }
            }

            softAssert.assertAll();
        } finally {
            dbQueries.executeQuery(deleteTheCreatedBalanceEntry, "Delete the created entry from cash balances table");
            dbQueries.executeQuery(deleteTheCreatedSignoffEntry, "Delete the created entry from signoff table");
        }

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD1 - Split Source for blank file/files")
    @Test(priority = 44, groups = "Prod Issues", description = "PROD1 - Split Source for blank file/files")
    public void _PROD5() throws Exception {

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/blankSingle.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/blankMultiple1.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/blankMultiple2.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/blankMultiple3.xlsx");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ss_recon2"),
                eventRuleHierarchiesPageDTO.getSplitCash2Purge()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("ss_recon2_id")
        );

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ss_recon1"),
                eventRuleHierarchiesPageDTO.getSplitSourceSingle()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("ss_recon1_id")
        );

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ss_recon1"),
                eventRuleHierarchiesPageDTO.getSplitSourceMultiple()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("ss_recon1_id")
        );
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD22 - Reprocess when Batch ID is null")
    @Test(priority = 45, groups = "Prod Issues", description = "PROD22 - Reprocess when Batch ID is null")
    public void _PROD6() throws Exception {

        List<String> requiredColumns = Arrays.asList("status", "status_details");

        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/prod6WithStatus.xlsx");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getProd6()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 4. Navigate to cash items and select recon & view
        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("recon_name"));

        // 5. Check if Cash Items table is not empty
        Assert.assertTrue(cashItemsPage.isCashItemsDataPresent(), "Cash Recon table is empty but event is completed");

        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/prod6WithStatus.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", cashDashboardsColumnKeyMapping, requiredColumns);

        // 6. Get required columns from Cash Items dashboard
        gridPage = new GridPage(driver);
        gridPage.adjustZoom(15);

        gridPage = new GridPage(driver);
        List<Map<String, String>> rawData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : rawData)
//            System.out.println(row);

        // 8. Compare Cash Items data with expected data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, rawData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Data mismatch before reprocess:\n" + String.join("\n", comparisonErrors));

        cashItemsPage.reprocess();

        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id"));
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD5 - UI API Call remains stuck in Running when API returns no data")
    @Test(priority = 46, groups = "Prod Issues", description = "PROD5 - UI API Call remains stuck in Running when API returns no data")
    public void _PROD7() {

        cashItemsPage = homePage.goToCashItems();
        cashItemsPage.selectRecon(prop.getProperty("empty_api_recon"));

        cashItemsPage.selectAndTriggerApi("API_NO_RECORDS");

        eventService.assertLatestEventCompleted(
                prop.getProperty("empty_api_recon_id"), 90, 10000
        );
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD2 - When Parallel Processing handles the same file twice for a single import rule, the event remains stuck in Running")
    @Test(priority = 47, groups = "Prod Issues", description = "PROD2 - When Parallel Processing handles the same file twice for a single import rule, the event remains stuck in Running")
    public void _PROD8() throws InterruptedException {

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ppr1"),
                eventRuleHierarchiesPageDTO.getPPR1_import()
        );

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ppr2"),
                eventRuleHierarchiesPageDTO.getPPR2_import()
        );

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("ppr3"),
                eventRuleHierarchiesPageDTO.getPPR3_import()
        );

        eventService.assertLatestEventCompleted(
                prop.getProperty("ppr1_id"), 450, 15000
        );

        eventService.assertLatestEventCompleted(
                prop.getProperty("ppr2_id"), 450, 15000
        );

        eventService.assertLatestEventCompleted(
                prop.getProperty("ppr3_id"), 450, 15000
        );
    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD3 - When Maker/Checker is enabled, newly added Recon fields are unavailable in the Recon Source Field Map and cannot be mapped")
    @Test(priority = 47, groups = "Prod Issues", description = "PROD3 - When Maker/Checker is enabled, newly added Recon fields are unavailable in the Recon Source Field Map and cannot be mapped")
    public void _PROD9() throws InterruptedException {

        WebDriver chromeDriver = driver;

        reconConfigurationPage = homePage.goToReconConfiguration();
        String newFieldName = "autoField_" + UUID.randomUUID().toString().substring(0, 8);
        reconConfigurationPage.createNewFieldForRecon(prop.getProperty("recon_1334"), newFieldName);

        // Open a new Edge browser after existing operations
        WebDriver edgeDriver = DriverFactory.createStandaloneEdgeDriver(
                Boolean.parseBoolean(prop.getProperty("remote")),
                prop.getProperty("selenium.grid.url")
        );
        edgeDriver.get(prop.getProperty("url").trim());

        try {
            // Perform operations in Edge browser here
            LoginPage edgeLoginPage = new LoginPage(edgeDriver);
            HomePage edgeHomePage = edgeLoginPage.enterCredentialsAndClickLoginButton(prop.getProperty("username2"), prop.getProperty("password2"));
            edgeHomePage.disableResponsiveSidebar();
            ReconConfigurationPage edgeReconConfigurationPage = edgeHomePage.goToReconConfiguration();
//            ReconSourceFieldMapPage edgeReconSourceFieldMapPage = edgeHomePage.goToReconSourceFieldMap();

            edgeReconConfigurationPage.selectReconAndApproveChanges(prop.getProperty("recon_1334"));

            // Switch back to Chrome for validation
            driver = chromeDriver;
            ReconSourceFieldMapPage reconSourceFieldMapPage = homePage.goToReconSourceFieldMap();
            reconSourceFieldMapPage.selectReconAndSource(prop.getProperty("recon_1334"), "SOURCE_1334");
            gridPage = new GridPage(driver);
            gridPage.adjustZoom(75);
            String result = reconSourceFieldMapPage.verifyFieldInMapping(newFieldName);
            Assert.assertTrue(result.contains("found in source field mapping successfully"), result);

        } finally {
            // Close the Edge browser instance
            edgeDriver.quit();
        }

    }

    @Owner("QA")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("PROD ISSUES")
    @Story("PROD25 - When Compare Source is used, duplicate asset_id values are generated instead of assigning a unique asset_id to each resulting record")
    @Test(priority = 47, groups = "Prod Issues", description = "PROD25 - When Compare Source is used, duplicate asset_id values are generated instead of assigning a unique asset_id to each resulting record")
    public void _PROD10() throws InterruptedException {
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/compareSourceAfterOneImport.xlsx");
        FileAttachmentUtil.attachExcel("dataFiles/excelFiles/compareSourceAfterTwoImports.xlsx");

        // 0. Define the list of required columns required for validation
        List<String> requiredColumns = Arrays.asList("subaccount", "amount", "datefield", "datetimefield", "booleanfield");
        List<String> assetId = Arrays.asList("asset_id");

        // 1. Trigger import from Event Rule Hierarchies dashboard
        eventRuleHierarchiesPage = homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCompareSourceImport1()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to source explorer and select source
        sourceExplorerPage = homePage.goToSourceExplorer();
        sourceExplorerPage.selectSource("BLOC_1385");

        // 4. Check if source table is not empty
        Assert.assertTrue(sourceExplorerPage.isSourcesDataPresent(), "Source table is empty but event is completed");

        // 5. Fetch data from Excel
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/compareSourceAfterOneImport.xlsx");

        List<Map<String, String>> excelData =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is, "Sheet1", sourceColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 6. Fetch required data from source through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> sourceGridData = gridPage.getGridRawData(requiredColumns);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : sourceGridData)
//            System.out.println(row);

        // 7. Compare Excel data with source data
        List<String> comparisonErrors =
                ListUtil.compare2DMapsWithDetails(excelData, sourceGridData);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Source data validation failed:\n" + String.join("\n", comparisonErrors));

//      ********************************************Import 1 ends***********************************************      //

        homePage.goToEventRuleHierarchies();

        eventRuleHierarchiesPage.selectReconAndEventAndTrigger(
                prop.getProperty("recon_name"),
                eventRuleHierarchiesPageDTO.getCompareSourceImport2()
        );

        // 2. Backend verification (Event status validation)
        eventService.assertLatestEventCompleted(
                prop.getProperty("recon_id")
        );

        // 3. Navigate to source explorer and select source
        sourceExplorerPage = homePage.goToSourceExplorer();
        sourceExplorerPage.selectSource("BLOC_1385");

        // 4. Check if source table is not empty
        Assert.assertTrue(sourceExplorerPage.isSourcesDataPresent(), "Source table is empty but event is completed");

        // 5. Fetch data from Excel
        InputStream is1 = getClass()
                .getClassLoader()
                .getResourceAsStream("dataFiles/excelFiles/compareSourceAfterTwoImports.xlsx");

        List<Map<String, String>> excelData2 =
                ExcelUtil.readExcelNormalizedWithRequiredHeaders(is1, "Sheet1", sourceColumnKeyMapping, requiredColumns);

//      Debug print
//        for (Map<String, String> row : excelData)
//            System.out.println(row);

        // 6. Fetch required data from source through UI
        gridPage = new GridPage(driver);
        List<Map<String, String>> sourceGridData2 = gridPage.getGridRawData(requiredColumns);
        List<Map<String, String>> assetIdList = gridPage.getGridRawData(assetId);

        // Assert all asset_id values are unique
        Set<String> uniqueAssetIds = new HashSet<>();
        for (Map<String, String> row : assetIdList) {
            String assetIdLocal = row.get("asset_id");
            if (assetIdLocal != null) {
                uniqueAssetIds.add(assetIdLocal);
            }
        }
        softAssert.assertEquals(uniqueAssetIds.size(), assetIdList.size(),
                "Duplicate asset_id values found. Expected " + assetIdList.size() + " unique values, but found " + uniqueAssetIds.size());

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : sourceGridData2)
//            System.out.println(row);

//      Debug print
//        System.out.println("\n");
//        for (Map<String, String> row : assetIdList)
//            System.out.println(row);

        // 7. Compare Excel data with source data
        List<String> comparisonErrors2 =
                ListUtil.compare2DMapsWithDetails(excelData2, sourceGridData2);

        softAssert.assertTrue(comparisonErrors.isEmpty(),
                "Source data validation failed:\n" + String.join("\n", comparisonErrors2));

        softAssert.assertAll();
    }

}