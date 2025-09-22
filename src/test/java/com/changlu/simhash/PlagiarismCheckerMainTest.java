package com.changlu.simhash;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PlagiarismCheckerMain 单元测试类
 * 兼容Java 8的版本
 */
class PlagiarismCheckerMainTest {

    @TempDir
    Path tempDir;

    // 兼容Java 8的文件写入方法
    private void writeFile(Path filePath, String content) throws IOException {
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
    }

    // 兼容Java 8的文件读取方法
    private String readFile(Path filePath) throws IOException {
        byte[] bytes = Files.readAllBytes(filePath);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Test
    void testMainWithCorrectArgs() throws IOException {
        // 准备测试文件
        Path origFile = tempDir.resolve("orig.txt");
        Path copiedFile = tempDir.resolve("copied.txt");
        Path outputFile = tempDir.resolve("result.txt");

        writeFile(origFile, "这是原始文本内容");
        writeFile(copiedFile, "这是原始文本内容"); // 完全相同

        // 执行测试
        String[] args = {origFile.toString(), copiedFile.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        // 验证结果
        assertEquals(0, exitCode, "应该成功执行");
        assertTrue(Files.exists(outputFile), "应该生成结果文件");

        String result = readFile(outputFile);
        assertTrue(Double.parseDouble(result) > 0.99, "完全相同文本应该接近100%相似度");
    }

    @Test
    void testMainWithIncorrectArgCount() {
        String[] args = {"only_one_arg"}; // 参数不足
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(1, exitCode, "参数不足应该返回错误码");
    }

    @Test
    void testMainWithNonExistentFile() {
        String[] args = {"nonexistent.txt", "nonexistent2.txt", "output.txt"};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(1, exitCode, "文件不存在应该返回错误码");
    }

    @Test
    void testMainWithEmptyFiles() throws IOException {
        // 准备空文件
        Path emptyFile1 = tempDir.resolve("empty1.txt");
        Path emptyFile2 = tempDir.resolve("empty2.txt");
        Path outputFile = tempDir.resolve("result.txt");

        writeFile(emptyFile1, "");
        writeFile(emptyFile2, "");

        String[] args = {emptyFile1.toString(), emptyFile2.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(0, exitCode, "空文件应该成功处理");
        assertTrue(Files.exists(outputFile), "应该生成结果文件");
    }

    @Test
    void testMainWithDifferentTexts() throws IOException {
        Path origFile = tempDir.resolve("orig.txt");
        Path copiedFile = tempDir.resolve("copied.txt");
        Path outputFile = tempDir.resolve("result.txt");

        writeFile(origFile, "这是原始文本内容");
        writeFile(copiedFile, "这是完全不同的文本内容");

        String[] args = {origFile.toString(), copiedFile.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(0, exitCode, "不同文本应该成功执行");

        String result = readFile(outputFile);
        double similarity = Double.parseDouble(result);
        assertTrue(similarity < 0.8, "完全不同文本应该低相似度");
    }

    @Test
    void testMainWithSpecialCharacters() throws IOException {
        Path origFile = tempDir.resolve("orig.txt");
        Path copiedFile = tempDir.resolve("copied.txt");
        Path outputFile = tempDir.resolve("result.txt");

        String textWithSpecialChars = "Hello! 你好！ 123 @#$% 特殊字符测试";
        writeFile(origFile, textWithSpecialChars);
        writeFile(copiedFile, textWithSpecialChars);

        String[] args = {origFile.toString(), copiedFile.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(0, exitCode, "特殊字符文本应该成功处理");
    }

    @Test
    void testMainWithIdenticalFiles() throws IOException {
        Path origFile = tempDir.resolve("orig.txt");
        Path copiedFile = tempDir.resolve("copied.txt");
        Path outputFile = tempDir.resolve("result.txt");

        String content = "重复文本内容重复文本内容重复文本内容";
        writeFile(origFile, content);
        writeFile(copiedFile, content);

        String[] args = {origFile.toString(), copiedFile.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(0, exitCode, "相同文件应该成功处理");

        String result = readFile(outputFile);
        double similarity = Double.parseDouble(result);
        assertEquals(1.0, similarity, 0.01, "相同文件应该100%相似");
    }

    @Test
    void testMainWithCompletelyDifferentFiles() throws IOException {
        Path origFile = tempDir.resolve("orig.txt");
        Path copiedFile = tempDir.resolve("copied.txt");
        Path outputFile = tempDir.resolve("result.txt");

        writeFile(origFile, "这是第一段完全不同的文本内容");
        writeFile(copiedFile, "这是第二段毫无关联的文本内容");

        String[] args = {origFile.toString(), copiedFile.toString(), outputFile.toString()};
        int exitCode = PlagiarismCheckerMain.execute(args);

        assertEquals(0, exitCode, "完全不同文件应该成功处理");

        String result = readFile(outputFile);
        double similarity = Double.parseDouble(result);
        assertTrue(similarity < 0.8, "完全不同文件应该低相似度");
    }
}