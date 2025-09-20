package com.changlu.simhash;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimHash {

    private final String tokens;
    private BigInteger simHashValue;
    private final int hashBits = 64; // 指纹位数

    public SimHash(String text) {
        this.tokens = text;
        this.simHashValue = generateSimHash();
    }

    private BigInteger generateSimHash() {
        // 1. 中文分词 (使用HanLP库)
        List<Term> termList = HanLP.segment(tokens);
        Map<String, Integer> wordMap = new HashMap<>();
        for (Term term : termList) {
            String word = term.word;
            wordMap.put(word, wordMap.getOrDefault(word, 0) + 1);
        }

        // 2. 初始化特征向量数组
        int[] featureVector = new int[hashBits];

        // 3. 对每个词进行计算
        for (Map.Entry<String, Integer> entry : wordMap.entrySet()) {
            String word = entry.getKey();
            int weight = entry.getValue(); // 使用词频作为权重
            BigInteger wordHash = hash(word);

            for (int i = 0; i < hashBits; i++) {
                BigInteger bitmask = BigInteger.ONE.shiftLeft(i);
                // 如果该位为1，则加上权重；否则减去权重
                if (wordHash.and(bitmask).signum() != 0) {
                    featureVector[i] += weight;
                } else {
                    featureVector[i] -= weight;
                }
            }
        }

        // 4. 生成指纹
        BigInteger fingerprint = BigInteger.ZERO;
        for (int i = 0; i < hashBits; i++) {
            if (featureVector[i] > 0) {
                fingerprint = fingerprint.add(BigInteger.ONE.shiftLeft(i));
            }
        }
        return fingerprint;
    }

    private BigInteger hash(String source) {
        if (source == null || source.isEmpty()) {
            return BigInteger.ZERO;
        }
        try {
            // 使用MD5生成哈希，然后截取为64位
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(source.getBytes("UTF-8"));
            BigInteger result = new BigInteger(1, bytes);
            // 取MD5的前64位
            return result.and(BigInteger.ONE.shiftLeft(hashBits).subtract(BigInteger.ONE));
        } catch (Exception e) {
            return BigInteger.ZERO;
        }
    }

    public int hammingDistance(SimHash other) {
        BigInteger x = this.simHashValue.xor(other.simHashValue);
        int distance = 0;
        while (x.signum() != 0) {
            distance += 1;
            x = x.and(x.subtract(BigInteger.ONE)); // 清除最低位的1
        }
        return distance;
    }

    public double getSimilarity(SimHash other) {
        int distance = hammingDistance(other);
        return 1.0 - (double) distance / hashBits;
    }
}