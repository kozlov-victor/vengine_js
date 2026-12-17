package com.vengine.js.runtime;

import java.util.List;

public final class JsUserFunction extends JsFunction {

    public JsUserFunction(String name, List<String> arguments) {
        super(name, arguments);
    }

    @Override
    public JsValue toJsString() {
        return new JsString("function " + name + "(" + String.join(",", arguments) + "){}");
    }
}
