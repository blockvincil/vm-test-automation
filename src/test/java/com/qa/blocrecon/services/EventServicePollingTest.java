package com.qa.blocrecon.services;

import com.qa.blocrecon.db.EventLockRepository;
import org.testng.Assert;
import org.testng.annotations.Test;

public class EventServicePollingTest {

    private static class Repository extends EventLockRepository {
        String id;
        String status;

        Repository(String id, String status) {
            super(null);
            this.id = id;
            this.status = status;
        }

        @Override
        public String getLatestEventMonitorId(String reconId) {
            return id;
        }

        @Override
        public String getEventStatus(String reconId, String monitorId) {
            return status;
        }
    }

    @Test
    public void capturesAndAcceptsNewCompletedMonitor() {
        Repository repository = new Repository("old", "Completed");
        EventService service = new EventService(repository);
        String previous = service.captureLatestEventMonitorId("recon");
        repository.id = "new";
        Assert.assertEquals(service.assertNewEventCompleted("recon", previous, 1), "new");
    }

    @Test
    public void acceptsBothErrorStatuses() {
        Repository repository = new Repository("new", "Error");
        EventService service = new EventService(repository);
        Assert.assertEquals(service.assertNewEventFailedOrCompletedWithError("recon", null, 1), "new");
        repository.status = "Completed With Error";
        Assert.assertEquals(service.assertNewEventFailedOrCompletedWithError("recon", "old", 1), "new");
    }

    @Test
    public void returnsCompletedOrErrorOutcome() {
        Repository repository = new Repository("new", "Completed");
        EventService service = new EventService(repository);
        Assert.assertEquals(service.assertNewEventCompletedOrErrored("recon", "old", 1), "Completed");
        repository.status = "Error";
        Assert.assertEquals(service.assertNewEventCompletedOrErrored("recon", "old", 1), "Error");
        repository.status = "Completed With Error";
        Assert.assertEquals(service.assertNewEventCompletedOrErrored("recon", "old", 1), "Completed With Error");
    }

    @Test(expectedExceptions = AssertionError.class)
    public void rejectsFailedOutcome() {
        new EventService(new Repository("new", "Failed")).assertNewEventCompletedOrErrored("recon", "old", 1);
    }

    @Test(expectedExceptions = AssertionError.class)
    public void rejectsMismatchedFinalStatus() {
        new EventService(new Repository("new", "Error")).assertNewEventCompleted("recon", "old", 1);
    }

    @Test(expectedExceptions = AssertionError.class)
    public void doesNotAcceptPreviousMonitor() {
        new EventService(new Repository("old", "Completed")).assertNewEventCompleted("recon", "old", 1);
    }

    @Test(expectedExceptions = AssertionError.class)
    public void rejectsNullStatusOnTimeout() {
        new EventService(new Repository("new", null)).assertNewEventCompleted("recon", null, 1);
    }

    @Test(expectedExceptions = AssertionError.class)
    public void rejectsMissingMonitorOnTimeout() {
        new EventService(new Repository(null, "Completed")).assertNewEventCompleted("recon", null, 1);
    }
}