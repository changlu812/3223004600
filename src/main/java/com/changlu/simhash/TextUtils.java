package com.changlu.simhash;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TextUtils {

    public static String readFile(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)), "UTF-8");
    }

    public static void writeResult(String filePath, double result) throws IOException {
        String content = String.format("%.2f", result * 100); // 转换为百分比并保留两位小数
        Files.write(Paths.get(filePath), content.getBytes("UTF-8"));
    }
}
