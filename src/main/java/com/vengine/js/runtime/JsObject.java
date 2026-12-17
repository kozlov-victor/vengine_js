package com.vengine.js.runtime;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

public class JsObject implements JsValue {

    private final Map<String, JsValue> properties = new HashMap<>();

    @Override
    public JsValue getProperty(JsValue property) {
        return getProperty(JsPropertyKey.from(property));
    }

    @Override
    public void setProperty(JsValue index, JsValue value) {
        setProperty(JsPropertyKey.from(index), value);
    }

    @Override
    public JsValue toJsString() {
        return new JsString("[object Object]");
    }

    protected JsValue getProperty(String key) {
        return properties.getOrDefault(key, JsUndefined.INSTANCE);
    }

    protected void setProperty(String key, JsValue value) {
        properties.put(key, Objects.requireNonNull(value, "value"));
    }

    protected void removePropertiesIf(Predicate<String> predicate) {
        properties.keySet().removeIf(predicate);
    }
}
