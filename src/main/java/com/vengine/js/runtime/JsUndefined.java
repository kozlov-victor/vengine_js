package com.vengine.js.runtime;

public final class JsUndefined implements JsValue {

    public static final JsUndefined INSTANCE = new JsUndefined();

    private JsUndefined() {
    }

    @Override
    public JsValue toJsString() {
        return new JsString("undefined");
    }
}
