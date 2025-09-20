package com.changlu.simhash;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest {

    @Test
    public void testMainWithCorrectArgs() throws IOException {
        // 准备测试文件
        String origText = "原始文本内容";
        String copiedText = "抄袭版文本内容";
        Files.write(Paths.get("test_orig.txt"), origText.getBytes());
        Files.write(Paths.get("test_copy.txt"), copiedText.getBytes());

        // 运行 Main.main()
        Main.main(new String[]{"test_orig.txt", "test_copy.txt", "test_result.txt"});

        // 检查结果文件是否存在
        assertTrue(Files.exists(Paths.get("test_result.txt")));

        // 清理测试文件
        Files.deleteIfExists(Paths.get("test_orig.txt"));
        Files.deleteIfExists(Paths.get("test_copy.txt"));
        Files.deleteIfExists(Paths.get("test_result.txt"));
    }

    @Test
    public void testMainWithIncorrectArgs() {
        // 测试参数不足的情况
        assertThrows(IllegalArgumentException.class, () -> {
            Main.main(new String[]{"only_one_arg"});
        });
    }

    @Test
    public void testMainWithNonExistentFile() {
        // 测试文件不存在的情况
        assertThrows(IOException.class, () -> {
            Main.main(new String[]{"nonexistent.txt", "nonexistent2.txt", "result.txt"});
        });
    }
}
