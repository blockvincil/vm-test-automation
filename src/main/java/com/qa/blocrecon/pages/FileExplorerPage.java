package com.qa.blocrecon.pages;

import com.qa.blocrecon.utils.ElementsUtil;
import com.qa.blocrecon.utils.WaitUtil;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class FileExplorerPage {

    WebDriver driver;
    JavascriptExecutor js;
    ElementsUtil eleUtil;
    WaitUtil waitUtil;

    private final By reportsSection = By.xpath("//h5[normalize-space()='Reports']/ancestor::div[@class='card-body']");
    private static final DateTimeFormatter REPORT_MINUTE = DateTimeFormatter.ofPattern("ddMMyyyyHHmm");

    public FileExplorerPage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        this.eleUtil = new ElementsUtil(driver);
        this.waitUtil = new WaitUtil(driver);
    }

    private By reportEntry(String reportName) {
        return By.xpath("//div[@class='card-body']//div[contains(text(), '"+reportName+"')]");
    }

    @Step("Verify report {reportPrefix} was generated from {startTime} through one minute after completion at {endTime}")
    public void verifyReportGenerated(String reportPrefix, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime deadline = endTime.plusMinutes(1);
        LocalDateTime firstMinute = startTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime lastMinute = deadline.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
        Duration remaining = Duration.between(LocalDateTime.now(), deadline);
        try {
            new WebDriverWait(driver, remaining.isNegative() ? Duration.ZERO : remaining)
                .until(d -> d.findElements(reportsSection).stream().filter(section -> section.isDisplayed())
                        .findAny().isPresent() &&
                        java.util.stream.Stream.iterate(firstMinute, minute -> minute.plusMinutes(1))
                            .limit(ChronoUnit.MINUTES.between(firstMinute, lastMinute) + 1)
                            .anyMatch(minute -> d.findElements(reportEntry(reportPrefix + minute.format(REPORT_MINUTE)))
                                    .stream().anyMatch(entry -> {
                                        if (entry.isDisplayed()) {
                                            System.out.println("Report found: " + entry.getText());
                                            return true;
                                        }
                                        return false;
                                    })));
        } catch (TimeoutException e) {
            throw new AssertionError("No report beginning with " + reportPrefix
                    + " was found between " + firstMinute + " and " + lastMinute + " server time", e);
        }
    }
}
