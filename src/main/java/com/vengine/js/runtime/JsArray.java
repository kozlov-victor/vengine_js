package com.vengine.js.runtime;

public final class JsArray extends JsObject {

    private static final long MAX_ARRAY_LENGTH = 4294967295L; // 2³² − 1

    private long length;

    @Override
    public JsValue getProperty(JsValue index) {
        var key = JsPropertyKey.from(index);
        if (key.equals("length")) return new JsNumber(length);
        return getProperty(key);
    }

    @Override
    public void setProperty(JsValue index, JsValue value) {
        var key = JsPropertyKey.from(index);
        if (key.equals("length")) {
            if (!(value instanceof JsNumber number) || !Double.isFinite(number.value())
                    || number.value() < 0 || number.value() > MAX_ARRAY_LENGTH
                    || number.value() != Math.floor(number.value())) {
                throw new IllegalArgumentException("Invalid array length");
            }
            long newLength = (long) number.value();
            if (newLength < length) {
                removePropertiesIf(keyToRemove -> JsPropertyKey.arrayIndex(keyToRemove) >= newLength);
            }
            length = newLength;
            return;
        }
        setProperty(key, value);
        long elementIndex = JsPropertyKey.arrayIndex(key);
        if (elementIndex >= length) length = elementIndex + 1;
    }
}
