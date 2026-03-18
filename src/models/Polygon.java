package models;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Polygon extends Shape {
    private List<Point> points;
    private boolean closed = false;

    public Polygon(Color color, int thickness, LineStyle style) {
        super(color, thickness, style);
        this.points = new ArrayList<>();
    }

    public void addPoint(Point p) {
        points.add(p);
    }
    public List<Point> getPoints() {
        return points;
    }
    public Point getLastPoint() {
        return points.isEmpty() ? null : points.getLast();
    }

    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    @Override
    public void translate(int dx, int dy) {
        for (Point p : points) {
            p.setX(p.getX() + dx);
            p.setY(p.getY() + dy);
        }
    }

    @Override
    public double getDistance(Point p) {
        if (points.isEmpty()) return Double.MAX_VALUE;

        int currentSize = points.size();
        if (currentSize == 1) return Math.hypot(p.getX() - points.getFirst().getX(), p.getY() - points.getFirst().getY());

        double minD = Double.MAX_VALUE;
        for (int i = 0; i < currentSize - 1; i++) {
            minD = Math.min(minD, pointToSegmentDistance(p.getX(), p.getY(),
                    points.get(i).getX(), points.get(i).getY(),
                    points.get(i+1).getX(), points.get(i+1).getY()));
        }
        if (closed && currentSize > 2) {
            minD = Math.min(minD, pointToSegmentDistance(p.getX(), p.getY(),
                    points.get(currentSize - 1).getX(), points.get(currentSize - 1).getY(),
                    points.getFirst().getX(), points.getFirst().getY()));
        }
        return minD;
    }

    @Override
    public List<Point> getControlPoints() {
        return points;
    }
}
