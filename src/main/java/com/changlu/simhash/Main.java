package com.changlu.simhash;

public class Main {
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: java -jar main.jar [original_file] [copied_file] [output_file]");
            System.exit(1);
        }

        String origFilePath = args[0];
        String copiedFilePath = args[1];
        String outputFilePath = args[2];

        try {
            // 1. 读取文件
            String origText = TextUtils.readFile(origFilePath);
            String copiedText = TextUtils.readFile(copiedFilePath);

            // 2. 计算SimHash
            SimHash origSimHash = new SimHash(origText);
            SimHash copiedSimHash = new SimHash(copiedText);

            // 3. 计算相似度
            double similarity = origSimHash.getSimilarity(copiedSimHash);

            // 4. 输出结果到文件
            TextUtils.writeResult(outputFilePath, similarity);

            System.out.println("查重完成，相似度为: " + String.format("%.2f", similarity * 100) + "%");

        } catch (Exception e) {
            System.err.println("处理过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}