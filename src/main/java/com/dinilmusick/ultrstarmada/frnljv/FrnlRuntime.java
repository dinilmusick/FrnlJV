package com.dinilmusick.ultrstarmada.frnljv;

import com.dinilmusick.ultrstarmada.gutjv.GutStrings;
import com.dinilmusick.ultrstarmada.gutjv.GutUrls;
import com.dinilmusick.ultrstarmada.krnljv.ServiceRuntime;
import java.util.*;
import java.util.function.Consumer;

public class FrnlRuntime {
    public record AccessibilityContract(String role, String label, boolean focusable, String live) {
        public boolean validate() {
            return !GutStrings.isBlank(role) && !GutStrings.isBlank(label)
                && ("off".equals(live) || "polite".equals(live) || "assertive".equals(live));
        }
    }

    public record ComponentDefinition(String name, String version, AccessibilityContract accessibility) {}

    public static class ComponentRegistry {
        private final Map<String, ComponentDefinition> items = new TreeMap<>();
        public void register(ComponentDefinition comp) { items.put(comp.name(), comp); }
        public ComponentDefinition get(String name) { return items.get(name); }
        public boolean has(String name) { return items.containsKey(name); }
        public List<String> listNames() { return new ArrayList<>(items.keySet()); }
    }

    public static class FrontendStore {
        private final Map<String, Object> state = new LinkedHashMap<>();
        private final List<Consumer<Map<String, Object>>> subs = new ArrayList<>();
        public Object get(String key) { return state.get(key); }
        public void set(String key, Object value) {
            state.put(key, value);
            Map<String, Object> snap = Map.copyOf(state);
            for (Consumer<Map<String, Object>> fn : subs) fn.accept(snap);
        }
        public void subscribe(Consumer<Map<String, Object>> fn) { subs.add(fn); }
        public Map<String, Object> snapshot() { return Map.copyOf(state); }
    }

    public static class Router {
        private final Map<String, String> routes = new LinkedHashMap<>();
        private final List<String> history = new ArrayList<>();
        public void register(String path, String target) { routes.put(GutUrls.normalizeStoragePath(path), target); }
        public String navigate(String path) {
            String norm = GutUrls.normalizeStoragePath(path);
            if (!routes.containsKey(norm)) return null;
            history.add(norm);
            return routes.get(norm);
        }
        public String current() { return history.isEmpty() ? null : history.get(history.size() - 1); }
    }

    public static class ThemeManager {
        private final Map<String, Map<String, String>> themes = new LinkedHashMap<>();
        private String active = "light";
        public ThemeManager() {
            themes.put("light", Map.of("bg", "#ffffff", "fg", "#111111"));
            themes.put("dark", Map.of("bg", "#111111", "fg", "#ffffff"));
        }
        public boolean setTheme(String name) {
            if (!themes.containsKey(name)) return false;
            active = name;
            return true;
        }
        public String token(String key) { return themes.getOrDefault(active, Map.of()).get(key); }
        public String activeTheme() { return active; }
    }

    public static List<String> validateField(String value, boolean required, int minLength, boolean email) {
        List<String> errs = new ArrayList<>();
        String s = value == null ? "" : value;
        if (required && GutStrings.isBlank(s)) errs.add("required");
        if (minLength > 0 && s.length() < minLength) errs.add("min_length");
        if (email && !GutStrings.isBlank(s) && !GutStrings.isEmail(s)) errs.add("email");
        return errs;
    }

    private final ServiceRuntime runtime = new ServiceRuntime();
    private final ComponentRegistry registry = new ComponentRegistry();
    private final FrontendStore store = new FrontendStore();
    private final Router router = new Router();
    private final ThemeManager themes = new ThemeManager();
    private final List<String> mounted = new ArrayList<>();

    public ServiceRuntime runtime() { return runtime; }
    public ComponentRegistry registry() { return registry; }
    public FrontendStore store() { return store; }
    public Router router() { return router; }
    public ThemeManager themes() { return themes; }
    public void mount(String name) { if (!mounted.contains(name)) mounted.add(name); }
    public List<String> mounted() { return List.copyOf(mounted); }
}
