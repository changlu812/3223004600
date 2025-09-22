package com.changlu.simhash;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 优化版的SimHash算法实现
 * @author 13617
 */
public class SimHash {
    private final String tokens;
    private final long simHashValue;
    private static final int HASH_BITS = 64;

    public SimHash(final String text) {
        this.tokens = text;
        this.simHashValue = generateSimHash();
    }

    /**
     * 生成SimHash值
     */
    private long generateSimHash() {
        final List<Term> termList = HanLP.segment(tokens);
        final Map<String, Integer> wordMap = new HashMap<>();

        for (final Term term : termList) {
            final String word = term.word;
            wordMap.put(word, wordMap.getOrDefault(word, 0) + 1);
        }

        final int[] featureVector = new int[HASH_BITS];
        Arrays.fill(featureVector, 0);

        for (final Map.Entry<String, Integer> entry : wordMap.entrySet()) {
            final String word = entry.getKey();
            final int weight = entry.getValue();
            final long wordHash = hash(word);

            for (int bitIndex = 0; bitIndex < HASH_BITS; bitIndex++) {
                if ((wordHash & (1L << bitIndex)) != 0) {
                    featureVector[bitIndex] += weight;
                } else {
                    featureVector[bitIndex] -= weight;
                }
            }
        }

        long fingerprint = 0L;
        for (int bitIndex = 0; bitIndex < HASH_BITS; bitIndex++) {
            if (featureVector[bitIndex] > 0) {
                fingerprint |= (1L << bitIndex);
            }
        }
        return fingerprint;
    }

    /**
     * 更快的哈希函数（替换MD5）
     */
    private long hash(final String source) {
        if (source == null || source.isEmpty()) {
            return 0L;
        }

        // ✅ 使用更快的FNV-1a哈希算法
        long hash = 0x811c9dc5L;
        final byte[] bytes = source.getBytes(StandardCharsets.UTF_8);

        for (final byte b : bytes) {
            hash ^= (b & 0xff);
            hash *= 0x01000193L;
        }

        return hash;
    }

    /**
     * 计算汉明距离（优化版）
     */
    public int hammingDistance(final SimHash other) {
        final long xorResult = this.simHashValue ^ other.simHashValue;
        return Long.bitCount(xorResult);
    }

    /**
     * 计算相似度
     */
    public double getSimilarity(final SimHash other) {
        final int distance = hammingDistance(other);
        return 1.0 - (double) distance / HASH_BITS;
    }


}