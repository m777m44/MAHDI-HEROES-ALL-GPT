package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OrchestratorTest {

    @Test public void providerReadinessRequiresEnabledUsableConfiguration() {
        Provider p = new Provider();
        p.base = "https://example.invalid/v1";
        p.key = "";
        p.noKeyNeeded = false;
        assertFalse(Orchestrator.isUsableProvider(p));

        p.noKeyNeeded = true;
        assertTrue(Orchestrator.isUsableProvider(p));

        p.enabled = false;
        assertFalse(Orchestrator.isUsableProvider(p));

        p.enabled = true;
        p.base = null;
        assertFalse(Orchestrator.isUsableProvider(p));
    }

    @Test public void heroProviderSelectionHasSafeDefault() {
        Hero hero = Hero.make("⚡", "Tester", "Be precise");
        assertEquals("auto", hero.providerId);
        hero.providerId = "provider-42";
        assertEquals("provider-42", hero.providerId);
    }
}
