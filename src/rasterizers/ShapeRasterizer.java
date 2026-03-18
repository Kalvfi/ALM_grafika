package rasterizers;

import models.*;
import rasters.Raster;
import java.awt.Color;
import java.util.List;


public class ShapeRasterizer {
    private Raster raster;

    public ShapeRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void rasterize(ShapeCanvas canvas) {
        for (Shape shape : canvas.getShapes()) {
            drawShape(shape);
        }
    }

    public void drawShape(Shape shape) {
        if (shape instanceof Line line) {
            drawLine(line.getP1().getX(), line.getP1().getY(), line.getP2().getX(), line.getP2().getY(), line.getColor(), line.getStyle(), line.getThickness());
        } else if (shape instanceof Polygon poly) {
            List<Point> pts = poly.getPoints();
            if (pts.size() < 2) return;
            for (int i = 0; i < pts.size() - 1; i++) {
                drawLine(pts.get(i).getX(), pts.get(i).getY(), pts.get(i+1).getX(), pts.get(i+1).getY(), poly.getColor(), poly.getStyle(), poly.getThickness());
            }
            if (poly.isClosed() && pts.size() > 2) {
                drawLine(pts.getLast().getX(), pts.getLast().getY(), pts.getFirst().getX(), pts.getFirst().getY(), poly.getColor(), poly.getStyle(), poly.getThickness());
            }
        } else if (shape instanceof Rectangle rect) {
            int x1 = rect.getP1().getX(), y1 = rect.getP1().getY();
            int x2 = rect.getP2().getX(), y2 = rect.getP2().getY();
            drawLine(x1, y1, x2, y1, rect.getColor(), rect.getStyle(), rect.getThickness());
            drawLine(x2, y1, x2, y2, rect.getColor(), rect.getStyle(), rect.getThickness());
            drawLine(x2, y2, x1, y2, rect.getColor(), rect.getStyle(), rect.getThickness());
            drawLine(x1, y2, x1, y1, rect.getColor(), rect.getStyle(), rect.getThickness());
        } else if (shape instanceof Circle circ) {
            drawCircle(circ.getCenter().getX(), circ.getCenter().getY(), circ.getRadius(), circ.getColor(), circ.getStyle(), circ.getThickness());
        } else if (shape instanceof FillShape fill) {
            floodFill(fill.getStartPoint().getX(), fill.getStartPoint().getY(), fill.getColor().getRGB());
        }
    }

    public void drawLine(int x1, int y1, int x2, int y2, Color color, LineStyle style, int thickness) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = (int) Math.signum(x2 - x1);
        int sy = (int) Math.signum(y2 - y1);
        int err = dx - dy;
        int step = 0;

        int dotGap = Math.max(10, thickness * 3);
        int dashGap = Math.max(15, thickness * 4);

        while (true) {
            boolean draw = true;
            if (style == LineStyle.DOTTED) {
                draw = (step % dotGap) == 0;
            } else if (style == LineStyle.DASHED) {
                draw = (step % dashGap) < (dashGap / 2);
            }

            if (draw) {
                drawThickPixel(x1, y1, color.getRGB(), thickness);
            }

            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 >= -dy) { err -= dy; x1 += sx; }
            if (e2 <= dx) { err += dx; y1 += sy; }
            step++;
        }
    }

    private void drawThickPixel(int x, int y, int color, int thickness) {
        if (thickness <= 1) {
            raster.setPixel(x, y, color);
            return;
        }
        int r = thickness / 2;
        for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
                if (i * i + j * j <= r * r) {
                    raster.setPixel(x + i, y + j, color);
                }
            }
        }
    }

    public void drawCircle(int cx, int cy, int r, Color color, LineStyle style, int thickness) {
        if (r < 0) r = -r;
        if (r == 0) return;
        int x = 0;
        int y = r;
        int d = 3 - 2 * r;
        int step = 0;

        int dotGap = Math.max(10, thickness * 3);
        int dashGap = Math.max(15, thickness * 4);

        while (y >= x) {
            boolean draw = true;
            if (style == LineStyle.DOTTED) {
                draw = (step % dotGap) == 0;
            } else if (style == LineStyle.DASHED) {
                draw = (step % dashGap) < (dashGap / 2);
            }

            if (draw) {
                drawCirclePixels(cx, cy, x, y, color.getRGB(), thickness);
            }

            x++;
            if (d > 0) {
                y--;
                d = d + 4 * (x - y) + 10;
            } else {
                d = d + 4 * x + 6;
            }
            step++;
        }
    }

    private void drawCirclePixels(int cx, int cy, int x, int y, int color, int thickness) {
        drawThickPixel(cx + x, cy + y, color, thickness);
        drawThickPixel(cx - x, cy + y, color, thickness);
        drawThickPixel(cx + x, cy - y, color, thickness);
        drawThickPixel(cx - x, cy - y, color, thickness);
        drawThickPixel(cx + y, cy + x, color, thickness);
        drawThickPixel(cx - y, cy + x, color, thickness);
        drawThickPixel(cx + y, cy - x, color, thickness);
        drawThickPixel(cx - y, cy - x, color, thickness);
    }

    public void floodFill(int startX, int startY, int fillColor) {
        int targetColor = raster.getPixel(startX, startY);
        if (targetColor == fillColor) return;

        int w = raster.getWidth();
        int h = raster.getHeight();

        int[] stackX = new int[w * h];
        int[] stackY = new int[w * h];
        int top = 0;

        stackX[top] = startX; stackY[top] = startY; top++;
        raster.setPixel(startX, startY, fillColor);

        while (top > 0) {
            top--;
            int px = stackX[top];
            int py = stackY[top];
            
            if (px + 1 < w && raster.getPixel(px + 1, py) == targetColor) { raster.setPixel(px + 1, py, fillColor); stackX[top] = px + 1; stackY[top] = py; top++; }
            if (px - 1 >= 0 && raster.getPixel(px - 1, py) == targetColor) { raster.setPixel(px - 1, py, fillColor); stackX[top] = px - 1; stackY[top] = py; top++; }
            if (py + 1 < h && raster.getPixel(px, py + 1) == targetColor) { raster.setPixel(px, py + 1, fillColor); stackX[top] = px; stackY[top] = py + 1; top++; }
            if (py - 1 >= 0 && raster.getPixel(px, py - 1) == targetColor) { raster.setPixel(px, py - 1, fillColor); stackX[top] = px; stackY[top] = py - 1; top++; }
        }
    }
}
