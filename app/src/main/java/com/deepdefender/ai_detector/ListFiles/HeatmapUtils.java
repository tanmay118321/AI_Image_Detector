package com.deepdefender.ai_detector.ListFiles;

import android.graphics.Bitmap;
import android.graphics.Color;

public class HeatmapUtils {

    public static Bitmap generateHeatmap(Bitmap src) {

        Bitmap heatmap = Bitmap.createBitmap(
                src.getWidth(),
                src.getHeight(),
                Bitmap.Config.ARGB_8888
        );

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {

                int pixel = src.getPixel(x, y);
                int intensity = (Color.red(pixel)
                        + Color.green(pixel)
                        + Color.blue(pixel)) / 3;

                int heatColor = Color.argb(
                        150,
                        intensity,
                        0,
                        255 - intensity
                );

                heatmap.setPixel(x, y, heatColor);
            }
        }
        return heatmap;
    }
}
