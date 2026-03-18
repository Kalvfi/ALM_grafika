package models;

import java.awt.*;
import java.util.List;

public abstract class Shape {
    protected Color color;
    protected int thickness;
    protected LineStyle style;

    public Shape(Color color, int thickness, LineStyle style) {
        this.color = color;
        this.thickness = thickness;
        this.style = style;
    }

    public Color getColor() {
        return color;
    }
    public void setColor(Color color) {
        this.color = color;
    }

    public int getThickness() {
        return thickness;
    }
    public void setThickness(int thickness) {
        this.thickness = thickness;
    }

    public LineStyle getStyle() {
        return style;
    }
    public void setStyle(LineStyle style) {
        this.style = style;
    }

    public abstract void translate(int dx, int dy); // Přesun objektu
    public abstract double getDistance(Point p); // Získání vzdálenosti od objektu
    public abstract List<Point> getControlPoints(); // Získání kontrolních bodů objektu

    // Výpočet vzdálenosti bodu od úsečky
    protected double pointToSegmentDistance(int px, int py, int x1, int y1, int x2, int y2) {
        long dx = x2 - x1;
        long dy = y2 - y1;
        if (dx == 0 && dy == 0) return Math.hypot(px - x1, py - y1);
        long t = ((px - x1) * dx + (py - y1) * dy);
        long lengthSquared = dx * dx + dy * dy;
        if (t < 0) return Math.hypot(px - x1, py - y1);
        if (t > lengthSquared) return Math.hypot(px - x2, py - y2);
        double projX = x1 + (double) t / lengthSquared * dx;
        double projY = y1 + (double) t / lengthSquared * dy;
        return Math.hypot(px - projX, py - projY);
    }
}
