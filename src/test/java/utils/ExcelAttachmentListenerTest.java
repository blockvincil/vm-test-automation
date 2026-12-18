package utils;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.TestResult;
import org.testng.ITestResult;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertEquals;

public class ExcelAttachmentListenerTest {
    @Test
    public void testStartDoesNotRequestAnUnrelatedExcelFile() {
        ITestResult result = (ITestResult) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ITestResult.class}, (proxy, method, args) ->
                        method.getName().equals("getName") ? "test" : null);
        PrintStream previous = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output)) {
            System.setOut(captured);
            new TestListener().onTestStart(result);
        } finally {
            System.setOut(previous);
        }
        assertFalse(output.toString().contains("Failed to attach Excel"));
    }

    @Test
    public void explicitlyRequestedExcelIsStillAttached() {
        AllureLifecycle previous = Allure.getLifecycle();
        AllureLifecycle lifecycle = new AllureLifecycle();
        Allure.setLifecycle(lifecycle);
        String id = UUID.randomUUID().toString();
        lifecycle.scheduleTestCase(new TestResult().setUuid(id).setName("test"));
        lifecycle.startTestCase(id);
        try {
            FileAttachmentUtil.attachExcel("dataFiles/excelFiles/bloc1448.xlsx");
            AtomicReference<TestResult> recorded = new AtomicReference<>();
            lifecycle.updateTestCase(id, recorded::set);
            assertEquals(recorded.get().getAttachments().stream()
                    .filter(a -> "Test Data - Excel".equals(a.getName())).count(), 1L);
        } finally {
            lifecycle.stopTestCase(id);
            Allure.setLifecycle(previous);
        }
    }
}