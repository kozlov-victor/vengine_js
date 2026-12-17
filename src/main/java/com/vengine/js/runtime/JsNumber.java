package com.vengine.js.runtime;

public record JsNumber(double value) implements JsValue {
    @Override
    public JsValue toJsString() {
        return new JsString(JsPropertyKey.numberToString(value));
    }
}
