package mini;

import java.util.HashMap;
import java.util.Map;

public class Env {
    public final Env parent;
    private final Map<String, Value> values = new HashMap<>();

    public Env(Env parent) {
        this.parent = parent;
    }

    public void define(String name, Value v) {
        if (values.containsKey(name)) {
            throw new RuntimeException("Symbol redefined: " + name);
        }
        values.put(name, v);
    }

    public void set(String name, Value v) {
        if (values.containsKey(name)) {
            values.put(name, v);
            return;
        }
        if (parent != null) {
            parent.set(name, v);
            return;
        }
        throw new RuntimeException("Undefined symbol: " + name);
    }

    public Value get(String name) {
        if (values.containsKey(name)) {
            return values.get(name);
        }
        if (parent != null) {
            return parent.get(name);
        }
        throw new RuntimeException("Undefined symbol: " + name);
    }
}
