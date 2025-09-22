package com.changlu.simhash;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 文本工具类
 * @author 13617
 */
public final class TextUtils {
    private TextUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String readFile(final String filePath) throws IOException {
        final byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void writeResult(final String filePath, final double result) throws IOException {
        final String content = String.format("%.2f", result);
        final byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        Files.write(Paths.get(filePath), bytes);
    }
}