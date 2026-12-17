package com.vengine.js.runtime;

import java.util.Objects;

public record JsString(String value) implements JsValue {

    public JsString(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    @Override
    public JsValue getProperty(JsValue index) {
        var key = JsPropertyKey.from(index);
        if (key.equals("length")) return new JsNumber(value.length());
        long elementIndex = JsPropertyKey.arrayIndex(key);
        if (elementIndex >= 0 && elementIndex < value.length()) {
            return new JsString(value.substring((int) elementIndex, (int) elementIndex + 1));
        }
        return JsUndefined.INSTANCE;
    }

    @Override
    public void setProperty(JsValue index, JsValue value) {
        JsValue.super.setProperty(index, value);
    }

    @Override
    public JsValue toJsString() {
        return this;
    }
}
