package com.qa.blocrecon.records;

import com.qa.blocrecon.utils.JsonDataReader;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class EventMetadataTest {
    @Test
    public void loadsImportAndUnmatchEventNames() {
        EventRuleHierarchiesPageDTO events = JsonDataReader.getEventRuleHierarchiesPageData();
        assertEquals(events.getImportAndMatch(), "IMPORTandMATCH");
        assertEquals(events.getUnmatch(), "UNMATCH");
    }
}