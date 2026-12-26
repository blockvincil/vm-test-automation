package com.qa.blocrecon.pages;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;
import org.testng.annotations.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class CashReconRequireTest {
    @Test
    public void failedRequirementRecordsReasonAndStillFails() throws Exception {
        AllureLifecycle previous = Allure.getLifecycle();
        AllureLifecycle lifecycle = new AllureLifecycle();
        Allure.setLifecycle(lifecycle);
        String id = UUID.randomUUID().toString();
        lifecycle.scheduleTestCase(new TestResult().setUuid(id).setName("requirement"));
        lifecycle.startTestCase(id);
        try {
            Method require = CashReconPage.class.getDeclaredMethod("require", boolean.class, String.class);
            require.setAccessible(true);
            CashReconPage page = new CashReconPage(null);
            require.invoke(page, true, "passing condition");
            InvocationTargetException thrown = expectThrows(InvocationTargetException.class,
                    () -> require.invoke(page, false, "Missing asset 123"));
            assertTrue(thrown.getCause() instanceof AssertionError);
            assertEquals(thrown.getCause().getMessage(), "Missing asset 123");
            AtomicReference<TestResult> result = new AtomicReference<>();
            lifecycle.updateTestCase(id, result::set);
            assertEquals(result.get().getSteps().size(), 1);
            assertEquals(result.get().getSteps().get(0).getName(), "Verification failed: Missing asset 123");
            assertEquals(result.get().getSteps().get(0).getStatus(), Status.FAILED);
            assertTrue(result.get().getSteps().get(0).getStatusDetails().getMessage().contains("Missing asset 123"));
        } finally {
            lifecycle.stopTestCase(id);
            Allure.setLifecycle(previous);
        }
    }
}