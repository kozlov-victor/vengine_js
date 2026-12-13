package com.vengine.js.parser.util;

import lombok.SneakyThrows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class ResourceUtils {

    private ResourceUtils() {
    }

    @SneakyThrows
    public static String readText(String resourcePath) {
        try (InputStream stream = ResourceUtils.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new RuntimeException("Resource not found: " + resourcePath);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
