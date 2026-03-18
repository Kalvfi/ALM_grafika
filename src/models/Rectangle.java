package models;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class Rectangle extends Shape {
    private Point p1, p2;

    public Rectangle(Point p1, Point p2, Color color, int thickness, LineStyle style) {
        super(color, thickness, style);
        this.p1 = p1;
        this.p2 = p2;
    }

    public Point getP1() {
        return p1;
    }
    public Point getP2() {
        return p2;
    }

    @Override
    public void translate(int dx, int dy) {
        p1.setX(p1.getX() + dx); p1.setY(p1.getY() + dy);
        p2.setX(p2.getX() + dx); p2.setY(p2.getY() + dy);
    }

    @Override
    public double getDistance(Point p) {
        int x1 = p1.getX(); int y1 = p1.getY();
        int x2 = p2.getX(); int y2 = p2.getY();
        double d1 = pointToSegmentDistance(p.getX(), p.getY(), x1, y1, x2, y1);
        double d2 = pointToSegmentDistance(p.getX(), p.getY(), x2, y1, x2, y2);
        double d3 = pointToSegmentDistance(p.getX(), p.getY(), x2, y2, x1, y2);
        double d4 = pointToSegmentDistance(p.getX(), p.getY(), x1, y2, x1, y1);
        return Math.min(Math.min(d1, d2), Math.min(d3, d4));
    }

    @Override
    public List<Point> getControlPoints() {
        return Arrays.asList(p1, p2);
    }
}
