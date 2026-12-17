package com.vengine.js.runtime;

public record JsBoolean(boolean value) implements JsValue {
    @Override
    public JsValue toJsString() {
        return new JsString(String.valueOf(value));
    }
}
