package com.changlu.simhash;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SimHash算法实现类
 * @author 13617
 */
public class SimHash {
    /** 待处理文本 */
    private final String tokens;
    /** SimHash值 */
    private final BigInteger simHashValue;
    /** 哈希位数 */
    private static final int HASH_BITS = 64;

    /**
     * 构造函数
     * @param text 待处理文本
     */
    public SimHash(final String text) {
        this.tokens = text;
        this.simHashValue = generateSimHash();
    }

    /**
     * 生成SimHash值
     * @return SimHash指纹
     */
    private BigInteger generateSimHash() {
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
            final BigInteger wordHash = hash(word);

            for (int bitIndex = 0; bitIndex < HASH_BITS; bitIndex++) {
                final BigInteger bitmask = BigInteger.ONE.shiftLeft(bitIndex);
                final boolean isBitSet = wordHash.and(bitmask).signum() != 0;

                if (isBitSet) {
                    featureVector[bitIndex] += weight;
                } else {
                    featureVector[bitIndex] -= weight;
                }
            }
        }

        BigInteger fingerprint = BigInteger.ZERO;
        for (int bitIndex = 0; bitIndex < HASH_BITS; bitIndex++) {
            if (featureVector[bitIndex] > 0) {
                fingerprint = fingerprint.setBit(bitIndex);
            }
        }
        return fingerprint;
    }

    /**
     * 计算字符串哈希值
     * @param source 源字符串
     * @return 哈希值
     */
    private BigInteger hash(final String source) {
        BigInteger result = BigInteger.ZERO;

        if (source != null && !source.isEmpty()) {
            try {
                final MessageDigest messageDigest = MessageDigest.getInstance("MD5");
                final byte[] bytes = messageDigest.digest(source.getBytes(StandardCharsets.UTF_8));
                final BigInteger bigInt = new BigInteger(1, bytes);
                result = bigInt.and(BigInteger.ONE.shiftLeft(HASH_BITS).subtract(BigInteger.ONE));
            } catch (NoSuchAlgorithmException ignored) {
            }
        }

        return result;
    }

    /**
     * 计算汉明距离
     * @param other 另一个SimHash对象
     * @return 汉明距离
     */
    public int hammingDistance(final SimHash other) {
        final BigInteger xorResult = this.simHashValue.xor(other.simHashValue);
        int distance = 0;
        BigInteger temp = xorResult;

        while (temp.signum() != 0) {
            distance++;
            temp = temp.and(temp.subtract(BigInteger.ONE));
        }

        return distance;
    }

    /**
     * 计算相似度
     * @param other 另一个SimHash对象
     * @return 相似度（0.0到1.0）
     */
    public double getSimilarity(final SimHash other) {
        double similarity = 0.0;

        if (!this.simHashValue.equals(BigInteger.ZERO) &&
                !other.simHashValue.equals(BigInteger.ZERO)) {
            final int distance = hammingDistance(other);
            similarity = 1.0 - (double) distance / HASH_BITS;
            similarity = Math.max(0.0, Math.min(1.0, similarity));
        }

        return similarity;
    }
}