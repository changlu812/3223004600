package com.changlu.simhash;

import org.junit.jupiter.api.Test;
import java.io.IOException;

public class PerformanceTest {

    private static final int WARMUP_ITERATIONS = 5;
    private static final int TEST_ITERATIONS = 20;

    @Test
    public void testSimHashPerformance() throws IOException {
        // 预热阶段
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            runPerformanceTest();
        }

        // 正式测试
        long totalTime = 0;
        for (int i = 0; i < TEST_ITERATIONS; i++) {
            totalTime += runPerformanceTest();
        }

        double avgTime = totalTime / (double)TEST_ITERATIONS;
        System.out.printf("SimHash平均执行时间: %.2f ms%n", avgTime);
    }

    private long runPerformanceTest() throws IOException {
        long start = System.currentTimeMillis();

        String orig = TextUtils.readFile("test_data/orig.txt");
        String copy = TextUtils.readFile("test_data/orig_0.8_add.txt");

        SimHash hash1 = new SimHash(orig);
        SimHash hash2 = new SimHash(copy);
        hash1.getSimilarity(hash2);

        return System.currentTimeMillis() - start;
    }
    @Test
    public void testDetailedPerformance() throws IOException {
        long totalTime = 0;
        long readTime = 0;
        long hashTime = 0;
        long compareTime = 0;

        for (int i = 0; i < 10; i++) {
            // 1. 文件读取性能
            long start = System.currentTimeMillis();
            String origText = TextUtils.readFile("test_data/orig.txt");
            String copiedText = TextUtils.readFile("test_data/orig_0.8_add.txt");
            readTime += System.currentTimeMillis() - start;

            // 2. SimHash计算性能
            start = System.currentTimeMillis();
            SimHash origHash = new SimHash(origText);
            SimHash copiedHash = new SimHash(copiedText);
            hashTime += System.currentTimeMillis() - start;

            // 3. 相似度计算性能
            start = System.currentTimeMillis();
            origHash.getSimilarity(copiedHash);
            compareTime += System.currentTimeMillis() - start;

            totalTime = readTime + hashTime + compareTime;
        }

        System.out.println("=== 详细性能分析 ===");
        System.out.printf("文件读取平均耗时: %.3f ms%n", readTime / 10.0);
        System.out.printf("SimHash计算平均耗时: %.3f ms%n", hashTime / 10.0);
        System.out.printf("相似度计算平均耗时: %.3f ms%n", compareTime / 10.0);
        System.out.printf("总平均耗时: %.3f ms%n", totalTime / 10.0);
        System.out.println("===================");
    }
}