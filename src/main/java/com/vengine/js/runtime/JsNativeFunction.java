package com.vengine.js.runtime;

import java.util.List;

public final class JsNativeFunction extends JsFunction {

    public JsNativeFunction(String name, List<String> arguments) {
        super(name, arguments);
    }

    @Override
    public JsValue toJsString() {
        return new JsString("function " + name + "() { [native code] }");
    }
}
