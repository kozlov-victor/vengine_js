package com.vengine.js.runtime;

public interface JsValue {

    default JsValue getProperty(JsValue index) {
        if (this instanceof JsNull || this instanceof JsUndefined) {
            throw new JsTypeException("Cannot read a property of null or undefined");
        }
        JsPropertyKey.from(index);
        return JsUndefined.INSTANCE;
    }

    default void setProperty(JsValue index, JsValue value) {
        if (this instanceof JsNull || this instanceof JsUndefined) {
            throw new JsTypeException("Cannot set a property of null or undefined");
        }
        JsPropertyKey.from(index);
        throw new JsTypeException("Cannot set a property on a primitive value");
    }

    default JsValue callNativeMethod(String methodName, JsValue... args) {
        return switch (methodName) {
            case "toString" -> toJsString();
            case "valueOf" -> valueOf();
            default -> throw new JsTypeException("no such method " + methodName);
        };
    }

    default JsValue valueOf() {
        return this;
    }

    default JsValue toJsString() {
        throw new JsTypeException("Cannot call toString() on a abstract value");
    }

}
