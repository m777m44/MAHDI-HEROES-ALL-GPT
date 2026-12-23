package com.heroes.gpt;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EventsDiskTest {

    @Test public void tailIsSafeWithoutContext() {
        Events.state("test event");
        assertNotNull(Events.tail(5));
        assertTrue(Events.tail(5).size() >= 1);
    }

    @Test public void flushWithoutContextDoesNothing() {
        Events.flush();
        Events.attach(null);
        Events.flush();
    }

    @Test public void addStillWorks() {
        int before = Events.tail(300).size();
        Events.error("خطأ تجريبي");
        assertTrue(Events.tail(300).size() >= before);
    }
}
