package com.qa.blocrecon.testcases;

import com.qa.blocrecon.base.BaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

public class GroupedSetupTest {
    @Test
    public void setupRunsWhenSuiteFiltersTestGroups() throws Exception {
        assertTrue(BaseTest.class.getMethod("setUp").getAnnotation(BeforeMethod.class).alwaysRun());
        assertTrue(CashReconTest.class.getMethod("loginToApp").getAnnotation(BeforeMethod.class).alwaysRun());
        assertTrue(CashReconTest.class.getMethod("loadTestData").getAnnotation(BeforeClass.class).alwaysRun());
    }
}