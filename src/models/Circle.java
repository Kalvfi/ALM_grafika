package models;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class Circle extends Shape {
    private Point center;
    private Point boundary;

    public Circle(Point center, Point boundary, Color color, int thickness, LineStyle style) {
        super(color, thickness, style);
        this.center = center;
        this.boundary = boundary;
    }

    public Point getCenter() {
        return center;
    }

    public int getRadius() {
        return (int) Math.hypot(center.getX() - boundary.getX(), center.getY() - boundary.getY());
    }

    @Override
    public void translate(int dx, int dy) {
        center.setX(center.getX() + dx); center.setY(center.getY() + dy);
        boundary.setX(boundary.getX() + dx); boundary.setY(boundary.getY() + dy);
    }

    @Override
    public double getDistance(Point p) {
        double distToCenter = Math.hypot(p.getX() - center.getX(), p.getY() - center.getY());
        return Math.abs(distToCenter - getRadius());
    }

    @Override
    public List<Point> getControlPoints() {
        return Arrays.asList(center, boundary);
    }
}
