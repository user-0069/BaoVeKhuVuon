package com.team.gardendefense.utils;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import javax.imageio.ImageIO;

/** Đọc ảnh và lưu lại trong bộ nhớ, để mỗi ảnh chỉ phải đọc từ ổ đĩa một lần. */
public class ImageLoader {
    private static final Logger LOGGER = Logger.getLogger(ImageLoader.class.getName());
    private static final Map<String, Image> imageCache = new HashMap<>();

    /** Trả về ảnh theo đường dẫn, hoặc null nếu không có file. */
    public static synchronized Image getImage(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        Image image = null;
        try (InputStream in = ResourceLoader.open(path)) {
            if (in != null) {
                image = ImageIO.read(in);
            }
        } catch (IOException e) {
            LOGGER.warning("Không đọc được ảnh " + path + ": " + e.getMessage());
        }
        if (image == null) {
            LOGGER.warning("Không tìm thấy ảnh: " + path);
        }
        imageCache.put(path, image);
        return image;
    }
}
