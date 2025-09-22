package com.changlu.simhash;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 针对特定测试数据的批量测试
 * 测试文件说明：
 * - orig.txt: 原始文本
 * - orig_0.8_add.txt: 添加内容的抄袭版（预期相似度≈80%）
 * - orig_0.8_del.txt: 删除内容的抄袭版（预期相似度≈80%）
 * - orig_0.8_dis_1.txt: 轻微打乱的抄袭版（预期相似度≈80%）
 * - orig_0.8_dis_10.txt: 中度打乱的抄袭版（预期相似度≈80%）
 * - orig_0.8_dis_15.txt: 严重打乱的抄袭版（预期相似度≈80%）
 */



public class PlagiarismBatchTest {

    @Test
    public void testAllPlagiarizedFilesWithExpectedSimilarity() {
        try {
            // 读取原始文件
            String originalText = readFile("test_data/orig.txt");
            SimHash originalHash = new SimHash(originalText);

            System.out.println("开始测试抄袭文件（预期相似度≈80%）...");
            System.out.println("原始文件: orig.txt");
            System.out.println("==================================================");

            // 定义测试文件数组
            String[] testFiles = {
                    "test_data/orig_0.8_add.txt",    // 添加内容
                    "test_data/orig_0.8_del.txt",    // 删除内容
                    "test_data/orig_0.8_dis_1.txt",  // 轻微打乱
                    "test_data/orig_0.8_dis_10.txt", // 中度打乱
                    "test_data/orig_0.8_dis_15.txt"  // 严重打乱
            };

            String[] descriptions = {
                    "添加内容的抄袭版",
                    "删除内容的抄袭版",
                    "轻微打乱的抄袭版",
                    "中度打乱的抄袭版",
                    "严重打乱的抄袭版"
            };

            // 测试所有抄袭文件
            for (int i = 0; i < testFiles.length; i++) {
                String plagiarizedText = readFile(testFiles[i]);
                SimHash plagiarizedHash = new SimHash(plagiarizedText);
                double similarity = originalHash.getSimilarity(plagiarizedHash);

                System.out.printf("%-12s: %.2f%% 相似度 (预期 ≈80%%)%n",
                        descriptions[i], similarity * 100);

//                 断言：相似度应该在60%-90%范围内（考虑到算法误差）
                assertTrue(similarity >= 0.60 && similarity <= 0.99,
                        descriptions[i] + " 相似度不符合预期范围");
            }
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage(), e);
        }
    }

    @Test
    public void generateDetailedReport() {
        try {
            // 读取原始文件
            String originalText = readFile("test_data/orig.txt");
            SimHash originalHash = new SimHash(originalText);

            System.out.println("\n详细抄袭检测报告");
            System.out.println("====================");
            System.out.println("原始文件长度: " + originalText.length() + " 字符");
            System.out.println("====================");

            String[] testFiles = {
                    "test_data/orig_0.8_add.txt",
                    "test_data/orig_0.8_del.txt",
                    "test_data/orig_0.8_dis_1.txt",
                    "test_data/orig_0.8_dis_10.txt",
                    "test_data/orig_0.8_dis_15.txt"
            };

            for (int i = 0; i < testFiles.length; i++) {
                String plagiarizedText = readFile(testFiles[i]);
                SimHash plagiarizedHash = new SimHash(plagiarizedText);
                double similarity = originalHash.getSimilarity(plagiarizedHash);
                int hammingDistance = originalHash.hammingDistance(plagiarizedHash);

                System.out.printf("抄袭版 %d (%s):%n", i + 1, testFiles[i]);
                System.out.printf("  文件长度: %d 字符%n", plagiarizedText.length());
                System.out.printf("  汉明距离: %d%n", hammingDistance);
                System.out.printf("  相似度: %.2f%%%n", similarity * 100);
                System.out.println("----------------------------");
            }
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage(), e);
        }
    }

    @Test
    public void generateResultFiles() {
        try {
            System.out.println("开始生成结果文件...");

            String[][] testCases = {
                    {"test_data/orig.txt", "test_data/orig_0.8_add.txt", "result_add.txt"},
                    {"test_data/orig.txt", "test_data/orig_0.8_del.txt", "result_del.txt"},
                    {"test_data/orig.txt", "test_data/orig_0.8_dis_1.txt", "result_dis_1.txt"},
                    {"test_data/orig.txt", "test_data/orig_0.8_dis_10.txt", "result_dis_10.txt"},
                    {"test_data/orig.txt", "test_data/orig_0.8_dis_15.txt", "result_dis_15.txt"}
            };

            for (String[] testCase : testCases) {
                int exitCode = PlagiarismCheckerMain.execute(testCase);
                if (exitCode == 0) {
                    System.out.println("已生成: " + testCase[2]);
                } else {
                    System.out.println("生成失败: " + testCase[2]);
                }
            }

            System.out.println("所有结果文件生成完成！");
        } catch (Exception e) {
            throw new RuntimeException("生成结果文件失败: " + e.getMessage(), e);
        }
    }

    // 辅助方法：读取文件内容（使用 StandardCharsets.UTF_8）
    private String readFile(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
    }
}