package com.dinilmusick.ultrstarmada.frnljv;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FrnlJVTest {
    @Test
    void testFrnlParity() {
        FrnlRuntime frnl = new FrnlRuntime();
        var a11y = new FrnlRuntime.AccessibilityContract("button", "Save", true, "off");
        assertTrue(a11y.validate());

        frnl.registry().register(new FrnlRuntime.ComponentDefinition("SaveBtn", "0.1.0", a11y));
        assertTrue(frnl.registry().has("SaveBtn"));
        assertEquals(List.of("SaveBtn"), frnl.registry().listNames());

        frnl.router().register("/home/", "HomeView");
        assertEquals("HomeView", frnl.router().navigate("/home"));
        assertEquals("home", frnl.router().current());

        assertTrue(frnl.themes().setTheme("dark"));
        assertEquals("#111111", frnl.themes().token("bg"));

        List<Object> seen = new ArrayList<>();
        frnl.store().subscribe(s -> seen.add(s.get("count")));
        frnl.store().set("count", 1);
        assertEquals(List.of(1), seen);

        frnl.mount("SaveBtn");
        assertTrue(frnl.mounted().contains("SaveBtn"));
        assertEquals(List.of("email"), FrnlRuntime.validateField("bad", true, 0, true));
        assertEquals(List.of(), FrnlRuntime.validateField("a@b.com", true, 0, true));
    }
}
