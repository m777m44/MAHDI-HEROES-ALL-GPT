package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HeroesCliRunnerTest {

    @Test public void hermesIsSupportedWithOfficialSingleQueryCommand() {
        assertTrue(HeroesCliRunner.supports("hermes"));
        assertTrue(HeroesCliRunner.supports(" HERMES "));
        assertEquals("hermes chat -q", HeroesCliRunner.commandFor("hermes"));
        assertTrue(OpCodeRunner.isKnownAgent("hermes"));
    }

    @Test public void antigravityAliasesUseTheAgyBinary() {
        assertTrue(HeroesCliRunner.supports("agy"));
        assertTrue(HeroesCliRunner.supports("antigravity"));
        assertTrue(HeroesCliRunner.supports("antigravity-cli"));
        assertEquals("agy -p", HeroesCliRunner.commandFor("antigravity"));
        assertTrue(OpCodeRunner.isKnownAgent("antigravity"));
    }

    @Test public void buddyParityCommandsAreCanonical() {
        assertEquals("grok -p", HeroesCliRunner.commandFor("grok"));
        assertEquals("pi --mode json --", HeroesCliRunner.commandFor("pi"));
        assertTrue(HeroesCliRunner.supports("mistral-vibe"));
        assertTrue(HeroesCliRunner.supports("muse-code"));
        assertEquals("vibe --output streaming --prompt-file \"$HEROES_PROMPT_FILE\" --enabled-tools \"phone_*\"",
                HeroesCliRunner.commandFor("vibe"));
        assertEquals("muse exec --json --prompt-file \"$HEROES_PROMPT_FILE\" --disable-shell --disable-write --no-foreign-personal-context",
                HeroesCliRunner.commandFor("muse"));
    }

    @Test public void externalRuntimeScriptsUsePromptFilesAndRestrictTools() {
        String vibe = HeroesCliRunner.runScript("vibe");
        assertTrue(vibe.contains("HEROES_PROMPT_FILE=$(mktemp)"));
        assertTrue(vibe.contains("--enabled-tools"));
        assertFalse(vibe.contains("--auto-approve"));

        String muse = HeroesCliRunner.runScript("muse");
        assertTrue(muse.contains("--disable-shell"));
        assertTrue(muse.contains("--disable-write"));
        assertFalse(muse.contains("--disable-request-user-input"));
        assertFalse(muse.contains("--approval-mode never"));
    }

    @Test public void unknownAgentsAreRejected() {
        assertFalse(HeroesCliRunner.supports("unknown"));
        assertEquals("", HeroesCliRunner.commandFor("unknown"));
    }
}
