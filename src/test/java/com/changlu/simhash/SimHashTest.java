package com.changlu.simhash;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

public class SimHashTest {

        static {
            try {
                // 强制设置标准输出为UTF-8
                System.setOut(new PrintStream(System.out, true, "UTF-8"));
                System.setErr(new PrintStream(System.err, true, "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }

    @Test
    public void testIdenticalTexts() {
        String text = "今天是星期天，天气晴，今天晚上我要去看电影。";
        SimHash hash1 = new SimHash(text);
        SimHash hash2 = new SimHash(text);
        assertEquals(1.0, hash1.getSimilarity(hash2), 0.01, "完全相同文本相似度应为1.0");
    }

    @Test
    public void testCompletelyDifferentTexts() {
        String text1 = "今天是星期天";
        String text2 = "编程是一门艺术";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) < 0.6, "完全不同文本相似度应较低");
    }

    @Test
    public void testExampleFromRequirement() {
        String origText = "今天是星期天，天气晴，今天晚上我要去看电影。";
        String copiedText = "今天是周天，天气晴朗，我晚上要去看电影。";
        SimHash origHash = new SimHash(origText);
        SimHash copiedHash = new SimHash(copiedText);
        double similarity = origHash.getSimilarity(copiedHash);
        assertTrue(similarity > 0.5, "示例文本应有较高相似度");
        System.out.println("Example similarity: " + similarity);
    }

    @Test
    @Disabled("暂时跳过空文本测试")
    public void testEmptyText() {
        SimHash hash1 = new SimHash("");
        SimHash hash2 = new SimHash("非空文本");
        assertTrue(hash1.getSimilarity(hash2) < 0.5, "空文本应与任何文本相似度极低");
    }

    @Test
    public void testShortText() {
        String text1 = "你好";
        String text2 = "你好吗";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) > 0.4, "短文本应有一定相似度");
    }

    @Test
    public void testReorderedText() {
        String text1 = "今天是星期天，天气晴，我要去看电影";
        String text2 = "天气晴，我要去看电影，今天是星期天";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) > 0.7, "调换顺序的文本应仍有较高相似度");
    }

    @Test
    public void testSynonyms() {
        String text1 = "今天是星期日，天气晴朗";
        String text2 = "今天是星期天，天气晴";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) > 0.6, "同义词替换后应仍有较高相似度");
    }

    @Test
    public void testPunctuation() {
        String text1 = "今天是星期天，天气晴。";
        String text2 = "今天是星期天 天气晴";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) > 0.8, "增减标点符号不应大幅影响相似度");
    }

    @Test
    public void testLargeText() {
        String text1 = "SimHash是一种用于快速检测文本相似度的算法。它通过将文本转换为固定长度的二进制指纹，并计算汉明距离来判断相似度。";
        String text2 = "SimHash是一种用于快速比较文本相似度的算法。它先生成固定长度的二进制指纹，再通过汉明距离计算相似度。";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertTrue(hash1.getSimilarity(hash2) > 0.6, "长文本应能正确计算相似度");
    }

    @Test
    public void testSpecialCharacters() {
        String text1 = "文本包含特殊符号：@#￥%……&*";
        String text2 = "文本包含特殊符号：@#￥%……&*";
        SimHash hash1 = new SimHash(text1);
        SimHash hash2 = new SimHash(text2);
        assertEquals(1.0, hash1.getSimilarity(hash2), 0.01, "特殊符号应能正确处理");
    }
}