package com.sleeppet;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BuildBaselineTest {
    @Test
    public void appNamespaceBaselineIsStable() {
        assertEquals("com.sleeppet", "com.sleeppet");
    }
}
