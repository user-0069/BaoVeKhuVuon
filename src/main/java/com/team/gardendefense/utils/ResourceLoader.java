package com.team.gardendefense.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Mở file tài nguyên (ảnh, âm thanh, level...) dù game chạy từ IDE, từ thư mục cha
 * hay từ file .jar. Đường dẫn có thể viết dạng "src/main/resources/assets/a.png" hoặc "/assets/a.png".
 */
public final class ResourceLoader {
    private static final String RESOURCES = "src/main/resources";
    private static final String[] ROOTS = {
        RESOURCES,
        "BaoVeKhuVuon/" + RESOURCES,
        "../" + RESOURCES,
        "target/classes",
        "BaoVeKhuVuon/target/classes",
        "../target/classes"
    };

    private ResourceLoader() {}

    /** Mở file tài nguyên. Trả về null nếu không tìm thấy ở đâu cả. */
    public static InputStream open(String path) {
        try {
            File direct = new File(path);
            if (direct.isFile()) {
                return new FileInputStream(direct);
            }

            String resourcePath = toResourcePath(path);
            InputStream stream = ResourceLoader.class.getResourceAsStream(resourcePath);
            if (stream != null) {
                return stream;
            }

            for (String root : ROOTS) {
                File file = new File(root + resourcePath);
                if (file.isFile()) {
                    return new FileInputStream(file);
                }
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }

    public static boolean exists(String path) {
        try (InputStream in = open(path)) {
            return in != null;
        } catch (IOException e) {
            return false;
        }
    }

    /** Tìm thư mục tài nguyên trên ổ đĩa, ví dụ "data" hoặc "assets/reanim". Trả về null khi chạy từ .jar. */
    public static File findFolder(String folder) {
        for (String root : ROOTS) {
            File dir = new File(root + "/" + folder);
            if (dir.isDirectory()) {
                return dir;
            }
        }
        return null;
    }

    /** Đổi "src/main/resources/assets/a.png" thành "/assets/a.png" để đọc từ classpath. */
    private static String toResourcePath(String path) {
        String result = path.replace('\\', '/');
        int index = result.indexOf(RESOURCES + "/");
        if (index >= 0) {
            result = result.substring(index + RESOURCES.length());
        }
        return result.startsWith("/") ? result : "/" + result;
    }
}
