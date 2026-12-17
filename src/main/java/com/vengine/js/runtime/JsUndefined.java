package com.vengine.js.runtime;

public final class JsUndefined implements JsValue {

    public static final JsUndefined INSTANCE = new JsUndefined();

    private JsUndefined() {
    }

    @Override
    public JsValue getByIndex(JsValue index) {
        return JsValue.super.getByIndex(index);
    }

    @Override
    public void setByIndex(JsValue index, JsValue value) {
        JsValue.super.setByIndex(index, value);
    }
}
