package com.qa.blocrecon.services;

import com.qa.blocrecon.constants.AppConstants;
import com.qa.blocrecon.db.EventLockRepository;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.testng.Assert;

public class EventService {

    private final EventLockRepository repository;

    // configurable defaults
    private static final int DEFAULT_TIMEOUT_SEC = 30;
    private static final int EXTENDED_TIMEOUT_SEC = 480;
    private static final int POLL_INTERVAL_MS = 1000;

    public EventService(EventLockRepository repository) {
        this.repository = repository;
    }

    public void clearLatestEventLockIfNeeded(String reconName) {
        repository.clearLatestEventLockIfNeeded(reconName);
    }

    /* ======================================================
       PUBLIC VERIFICATION METHODS (used by test cases)
       ====================================================== */

    /**
     * Asserts that the latest event for the given reconciliation ID has completed.
     * @param reconId The reconciliation ID to check.
     */
    public void assertLatestEventCompleted(String reconId) {
        Allure.step("Check if the latest triggered event is completed for reconciliation " + reconId + " using DB query");
        assertLatestEventCompleted(reconId, EXTENDED_TIMEOUT_SEC);
    }

    public void assertLatestEventFailedOrCompletedWithError(String reconId) {
        Allure.step("Check if the latest triggered event has status as Error or Completed with Error for reconciliation " + reconId + " using DB query");
        assertLatestEventFailedOrCompletedWithError(reconId, EXTENDED_TIMEOUT_SEC);
    }

    /**
     * Asserts that the latest event for the given reconciliation ID is not in running state.
     * @param reconId The reconciliation ID to check.
     */
    public void assertEventNotRunning(String reconId) {
        Allure.step("Check if the latest triggered event is not in running state for reconciliation " + reconId);
        assertEventNotRunning(reconId, AppConstants.time10);
    }

    /* ======================================================
       PRIVATE LOGIC METHODS (used within class)
       ====================================================== */

    /**
     * Asserts that the latest event for the given reconciliation ID has completed within the specified timeout.
     * @param reconId The reconciliation ID to check.
     * @param timeoutSeconds The maximum time to wait for the event to complete.
     */
    public void assertLatestEventCompleted(String reconId, int timeoutSeconds) {
        assertLatestEventCompleted(reconId, timeoutSeconds, POLL_INTERVAL_MS);
    }

    /**
     * Asserts that the latest event for the given reconciliation ID has completed within the specified timeout.
     * @param reconId The reconciliation ID to check.
     * @param timeoutSeconds The maximum time to wait for the event to complete.
     * @param pollIntervalMs The interval in milliseconds to check the status.
     */
    public void assertLatestEventCompleted(String reconId, int timeoutSeconds, int pollIntervalMs) {

        String finalStatus = waitForEventToFinish(reconId, timeoutSeconds, pollIntervalMs);
        System.out.println("Final status: " + finalStatus + " for reconId: " + reconId);

        if ("Completed".equalsIgnoreCase(finalStatus)) {
            return;
        }

        if ("Running".equalsIgnoreCase(finalStatus)) {
            Assert.fail("Event did not complete within " + timeoutSeconds + " seconds for reconId: " + reconId);
        }

        String errorDescription =
                repository.getLatestErrorDescription(reconId);

        Assert.fail(
                "Event failed for reconId: " + reconId +
                        " | Status: " + finalStatus +
                        " | Error: " + errorDescription
        );
    }

    private void assertLatestEventFailedOrCompletedWithError(String reconId, int timeoutSeconds) {

        String finalStatus = waitForEventToFinish(reconId, timeoutSeconds);

        if ("Error".equalsIgnoreCase(finalStatus) || "Completed With Error".equalsIgnoreCase(finalStatus)) {
            System.out.println("Event completed with error status: " + finalStatus + " for reconId: " + reconId);
            return;
        }

        if ("Running".equalsIgnoreCase(finalStatus)) {
            Assert.fail("Event did not complete within " + timeoutSeconds + " seconds for reconId: " + reconId);
        }

        Assert.fail(
                "Expected error in the event monitor, but status was: " + finalStatus +
                        " for reconId: " + reconId
        );
    }

    /**
     * Asserts that the latest event for the given reconciliation ID is not in running state within the specified timeout.
     * @param reconId The reconciliation ID to check.
     * @param timeoutSeconds The maximum time to wait for the event to not be in running state.
     */
    private void assertEventNotRunning(String reconId, int timeoutSeconds) {
        String finalStatus = waitForEventToFinish(reconId, timeoutSeconds);

        if ("Running".equalsIgnoreCase(finalStatus)) {
            Assert.fail("Event is still in running state after " + timeoutSeconds + " seconds for reconId: " + reconId);
        }
    }

    /* ======================================================
       INTERNAL POLLING LOGIC
       ====================================================== */

    private String waitForEventToFinish(String reconId, int timeoutSeconds) {
        return waitForEventToFinish(reconId, timeoutSeconds, POLL_INTERVAL_MS);
    }

    private String waitForEventToFinish(String reconId, int timeoutSeconds, int pollIntervalMs) {

        long endTime = System.currentTimeMillis()
                + (timeoutSeconds * 1000L);

        String status;

        while (System.currentTimeMillis() < endTime) {

            status = repository.getLatestEventStatus(reconId);

            if (status == null) {
                sleep(pollIntervalMs);
                continue;
            }

            if (isFinalStatus(status)) {
                return status;
            }

            sleep(pollIntervalMs);
        }

        return repository.getLatestEventStatus(reconId);
    }

    public boolean isFinalStatus(String status) {
        return "Completed".equalsIgnoreCase(status)
                || "Failed".equalsIgnoreCase(status)
                || "Error".equalsIgnoreCase(status)
                || "Completed With Error".equalsIgnoreCase(status);
    }

    private void sleep() {
        sleep(POLL_INTERVAL_MS);
    }

    private void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
