package com.dinilmusick.ultrstarmada.frnljv;

import com.dinilmusick.ultrstarmada.gutjv.GutUtils;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class StateStore {
    public static final String VERSION = "0.1.0";

    private final Map<String, Object> state = new ConcurrentHashMap<>();
    private final List<Consumer<Map<String, Object>>> listeners = new CopyOnWriteArrayList<>();

    public StateStore() {}

    public StateStore(Map<String, Object> initialState) {
        if (initialState != null) {
            state.putAll(initialState);
        }
    }

    public Map<String, Object> snapshot() {
        return Collections.unmodifiableMap(Map.copyOf(state));
    }

    public Map<String, Object> update(Map<String, Object> patch) {
        if (patch != null) {
            state.putAll(patch);
        }
        Map<String, Object> snap = snapshot();
        for (Consumer<Map<String, Object>> listener : listeners) {
            listener.accept(snap);
        }
        return snap;
    }

    public void subscribe(Consumer<Map<String, Object>> listener) {
        GutUtils.invariant(listener != null, "Listener is required");
        listeners.add(listener);
    }
}
