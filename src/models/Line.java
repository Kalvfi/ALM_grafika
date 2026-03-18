package models;

import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class Line extends Shape {
    private Point p1, p2;

    public Line(Point p1, Point p2, Color color, int thickness, LineStyle style) {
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
        return pointToSegmentDistance(p.getX(),p.getY(),p1.getX(),p1.getY(),p2.getX(),p2.getY());
    }

    @Override
    public List<Point> getControlPoints() {
        return Arrays.asList(p1,p2);
    }
}
