package com.saeedalizero.oryn;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UpdateVersionPolicyTest {
    @Test
    public void detectsHigherPatchVersion() {
        assertTrue(UpdateVersionPolicy.isNewer("0.9.1", "0.9.0"));
    }

    @Test
    public void detectsHigherMinorVersionNumerically() {
        assertTrue(UpdateVersionPolicy.isNewer("0.10.0", "0.9.9"));
    }

    @Test
    public void detectsHigherMajorVersion() {
        assertTrue(UpdateVersionPolicy.isNewer("1.0.0", "0.9.9"));
    }

    @Test
    public void acceptsReleaseTagPrefix() {
        assertTrue(UpdateVersionPolicy.isNewer("v0.9.1", "0.9.0"));
    }

    @Test
    public void equalVersionsAreNotUpdates() {
        assertFalse(UpdateVersionPolicy.isNewer("0.9.0", "v0.9.0"));
    }

    @Test
    public void lowerVersionsAreNotUpdates() {
        assertFalse(UpdateVersionPolicy.isNewer("0.8.9", "0.9.0"));
    }

    @Test
    public void malformedVersionsAreIgnored() {
        assertFalse(UpdateVersionPolicy.isNewer("latest", "0.9.0"));
        assertFalse(UpdateVersionPolicy.isNewer("0.10", "0.9.0"));
        assertFalse(UpdateVersionPolicy.isNewer("0.10.0-beta", "0.9.0"));
    }

    @Test
    public void nullVersionsAreIgnored() {
        assertFalse(UpdateVersionPolicy.isNewer(null, "0.9.0"));
        assertFalse(UpdateVersionPolicy.isNewer("1.0.0", null));
    }
}
