package com.qa.blocrecon.pages;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

public class GridPageValuesTest {
    private final GridPage gridPage = new GridPage(null);
    private final Map<String, String> expected = Map.of(
            "status", "Failed", "status_details", "Failed in Transformations");

    @Test
    public void acceptsMatchingRows() {
        gridPage.verifyGridValues(List.of(expected, expected), expected);
    }

    @Test
    public void reportsMismatchesInEveryRow() {
        AssertionError error = Assert.expectThrows(AssertionError.class, () -> gridPage.verifyGridValues(
                List.of(Map.of("status", "Completed", "status_details", "Failed in Transformations"),
                        Map.of("status", "Failed", "status_details", "Other")), expected));
        Assert.assertTrue(error.getMessage().contains("Row 1, status:"));
        Assert.assertTrue(error.getMessage().contains("Row 2, status_details:"));
    }

    @Test
    public void rejectsEmptyRowsAndMissingColumns() {
        Assert.expectThrows(AssertionError.class, () -> gridPage.verifyGridValues(List.of(), expected));
        Assert.expectThrows(AssertionError.class, () -> gridPage.verifyGridValues(
                List.of(Map.of("status", "Failed")), expected));
    }
}