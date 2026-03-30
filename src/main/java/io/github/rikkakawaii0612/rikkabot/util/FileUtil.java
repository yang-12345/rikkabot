package io.github.rikkakawaii0612.rikkabot.util;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtil {
    /**
     * 获取当前 JAR 文件所在的目录路径
     */
    public static String getRootDirectory() {
        try {
            // 获取当前类的保护域，从而得到代码源位置
            URL url = AliasSystem.class.getProtectionDomain().getCodeSource().getLocation();

            // 转换为 URI 并创建 Path 对象
            Path path = Paths.get(url.toURI());

            // 如果 path 指向一个文件（即 JAR 包本身），返回其父目录
            File file = path.toFile();
            if (file.isFile()) {
                return file.getParent();
            } else {
                // 在开发环境中，可能指向 target/classes 目录，此时直接返回该目录
                return file.getAbsolutePath();
            }
        } catch (URISyntaxException e) {
            throw new RuntimeException("Cannot resolve JAR path", e);
        }
    }
}
