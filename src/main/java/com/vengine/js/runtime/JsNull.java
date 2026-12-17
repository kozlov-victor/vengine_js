package com.vengine.js.runtime;

public final class JsNull implements JsValue {

    public static final JsNull INSTANCE = new JsNull();

    private JsNull() {
    }

    @Override
    public JsValue toJsString() {
        return new JsString("null");
    }
}
