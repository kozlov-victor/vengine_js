package com.vengine.js.runtime;

public interface JsValue {
    default JsValue getByIndex(JsValue index) {
        if (this instanceof JsNull || this instanceof JsUndefined) {
            throw new JsTypeException("Cannot read a property of null or undefined");
        }
        JsPropertyKey.from(index);
        return JsUndefined.INSTANCE;
    }

    default void setByIndex(JsValue index, JsValue value) {
        if (this instanceof JsNull || this instanceof JsUndefined) {
            throw new JsTypeException("Cannot set a property of null or undefined");
        }
        JsPropertyKey.from(index);
        throw new JsTypeException("Cannot set a property on a primitive value");
    }
}
