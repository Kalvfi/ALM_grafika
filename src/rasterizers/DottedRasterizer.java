package rasterizers;

import models.Line;
import rasters.Raster;

import java.awt.*;

public class DottedRasterizer implements Rasterizer {

    private Color defaultColor;
    private final Raster raster;

    public DottedRasterizer(Raster raster, Color defaultColor) {
        this.raster = raster;
        this.defaultColor = defaultColor;
    }

    @Override
    public void setColor(Color color) {
        defaultColor = color;
    }

    @Override
    public void rasterize(Line line) {
        int x1 = line.getP1().getX();
        int y1 = line.getP1().getY();
        int x2 = line.getP2().getX();
        int y2 = line.getP2().getY();

        if (line.isStraight()) {
            if (Math.abs(x2 - x1) > Math.abs(y2 - y1)) {
                y2 = y1;
            } else {
                x2 = x1;
            }
        }

        if (x1 == x2) {
            int min = Math.min(y1, y2);
            int max = Math.max(y1, y2);

            for (int y = min; y <= max; y+=4) {
                drawPixelSafe(x1, y);
            }
            return;
        }

        double k = (y2 - y1) / (double) (x2 - x1);
        double q = line.getP1().getY() - k * line.getP1().getX();

        if (Math.abs(k) <= 1) {
            int startX = Math.min(x1, x2);
            int endX = Math.max(x1, x2);

            for (int x = startX; x <= endX; x+=4) {
                int y = (int) Math.round(k * x + q);
                drawPixelSafe(x, y);
            }
        }
        else {
            int startY = Math.min(y1, y2);
            int endY = Math.max(y1, y2);

            for (int y = startY; y <= endY; y+=4) {
                int x = (int) Math.round((y - q) / k);
                drawPixelSafe(x, y);
            }
        }
    }

    private void drawPixelSafe(int x, int y) {
        if (x >= 0 && x < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
            raster.setPixel(x, y, defaultColor.getRGB());
        }
    }
}
