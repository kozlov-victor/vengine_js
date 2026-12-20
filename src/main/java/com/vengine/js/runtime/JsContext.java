package com.vengine.js.runtime;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class JsContext {

    @Getter
    private final JsContext parent;
    private final Map<String, JsValue> variables = new HashMap<>();

    public JsContext() {
        this.parent = null;
    }

    public JsContext(JsContext parent) {
        this.parent = Objects.requireNonNull(parent, "parent");
    }

    public JsContext createChild() {
        return new JsContext(this);
    }

    public void setVariable(String name, JsValue value) {
        validateName(name);
        variables.put(name, Objects.requireNonNull(value, "value"));
    }

    public JsValue getVariable(String name) {
        return findContext(name).variables.get(name);
    }

    public void assignVariable(String name, JsValue value) {
        Objects.requireNonNull(value, "value");
        findContext(name).variables.put(name, value);
    }

    private JsContext findContext(String name) {
        validateName(name);
        JsContext current = this;
        for (JsContext context = this; context != null; context = context.parent) {
            if (context.parent!=null) current = context.parent;
            if (context.variables.containsKey(name)) {
                return context;
            }
        }
        return current;
    }

    private static void validateName(String name) {
        Objects.requireNonNull(name, "name");
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Variable name cannot be empty");
        }
    }
}
