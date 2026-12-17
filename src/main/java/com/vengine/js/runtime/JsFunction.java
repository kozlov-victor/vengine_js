package com.vengine.js.runtime;

import java.util.List;

public abstract class JsFunction extends JsObject {

    protected final String name;
    protected final List<String> arguments;

    protected JsFunction(String name, List<String> arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    @Override
    public JsValue getProperty(JsValue index) {
        var key = JsPropertyKey.from(index);
        if (key.equals("length")) return new JsNumber(arguments.size());
        if (key.equals("name")) return new JsString(name);
        return getProperty(key);
    }
}
