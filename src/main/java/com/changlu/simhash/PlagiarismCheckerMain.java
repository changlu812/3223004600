package com.changlu.simhash;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author 13617
 */
public final class PlagiarismCheckerMain {
    private static final Logger LOGGER = Logger.getLogger(PlagiarismCheckerMain.class.getName());
    private static final int ARG_COUNT = 3;

    private PlagiarismCheckerMain() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void main(final String[] args) {
        if (args.length != ARG_COUNT) {
            logError("Usage: java -jar main.jar [original_file] [copied_file] [output_file]");
            System.exit(1);
        }

        final int exitCode = execute(args);
        System.exit(exitCode);
    }

    /**
     * 执行抄袭检查
     * 使用@SuppressWarnings忽略PMD规则
     */
    @SuppressWarnings("PMD.OnlyOneReturn")
    public static int execute(final String... args) {
        try {
            // 参数检查
            if (args.length != ARG_COUNT) {
                logError("Usage: java -jar main.jar [original_file] [copied_file] [output_file]");
                return 1;
            }

            // 文件存在性检查
            if (!Files.exists(Paths.get(args[0]))) {
                logError("Original file not found: " + args[0]);
                return 1;
            }
            if (!Files.exists(Paths.get(args[1]))) {
                logError("Copied file not found: " + args[1]);
                return 1;
            }

            // 处理逻辑
            return processFiles(args[0], args[1], args[2]);
        } catch (Exception exception) {
            logError("处理过程中发生错误", exception);
            return 1;
        }
    }

    /**
     * 实际文件处理逻辑（使用单一返回点）
     */
    private static int processFiles(String origPath, String copiedPath, String outputPath) {
        try {
            final String origText = TextUtils.readFile(origPath);
            final String copiedText = TextUtils.readFile(copiedPath);
            final SimHash origHash = new SimHash(origText);
            final SimHash copiedHash = new SimHash(copiedText);
            final double similarity = origHash.getSimilarity(copiedHash);

            TextUtils.writeResult(outputPath, similarity);

            if (LOGGER.isLoggable(Level.INFO)) {
                LOGGER.info("查重完成，相似度为: " + String.format("%.2f", similarity * 100) + "%");
            }

            return 0;
        } catch (IOException exception) {
            logError("文件处理错误", exception);
            return 1;
        } catch (Exception exception) {
            logError("处理过程中发生错误", exception);
            return 1;
        }
    }

    // 辅助方法：带守卫的日志记录
    private static void logError(final String message) {
        if (LOGGER.isLoggable(Level.SEVERE)) {
            LOGGER.severe(message);
        }
    }

    private static void logError(final String message, final Throwable exception) {
        if (LOGGER.isLoggable(Level.SEVERE)) {
            LOGGER.log(Level.SEVERE, message, exception);
        }
    }
}