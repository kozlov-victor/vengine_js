package com.vengine.js.runtime;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class JsArray extends JsObject {

    private static final long MAX_ARRAY_LENGTH = 4294967295L; // 2³² − 1
    // щоб циклічні масиви не спричиняли нескінченну рекурсію під час перетворення на рядок
    // let a = [];
    // a[0] = a;
    // console.log(a.toString());
    private static final ThreadLocal<Set<JsArray>> STRINGIFYING =
        ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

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

    @Override
    public JsValue toJsString() {
        var active = STRINGIFYING.get();
        if (!active.add(this)) return new JsString("");
        try {
            var result = new StringBuilder();
            for (long i = 0; i < length; i++) {
                if (i > 0) result.append(',');
                var element = getProperty(Long.toString(i));
                if (!(element instanceof JsNull || element instanceof JsUndefined)) {
                    result.append(JsOperations.toJsString(element));
                }
            }
            return new JsString(result.toString());
        } finally {
            active.remove(this);
            if (active.isEmpty()) STRINGIFYING.remove();
        }
    }
}
