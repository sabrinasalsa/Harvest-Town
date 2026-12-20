package util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Pemuat gambar. Taruh PNG di folder "assets/" (sejajar folder src).
 * Jika file tidak ada, return null dan game memakai kotak warna (placeholder).
 * Gambar yang sudah dibuka disimpan di dua ArrayList paralel (nama dan gambarnya).
 */
public class Assets {
    private static final List<String> names = new ArrayList<>();
    private static final List<BufferedImage> images = new ArrayList<>();

    public static synchronized BufferedImage get(String name) {
        int idx = names.indexOf(name);
        if (idx >= 0) return images.get(idx);      // sudah pernah dibuka (boleh null)

        BufferedImage img = null;
        File f = new File("assets/" + name + ".png");
        try {
            if (f.exists()) img = ImageIO.read(f);
        } catch (Exception e) {
            img = null;
        }
        names.add(name);
        images.add(img);
        return img;
    }
}
