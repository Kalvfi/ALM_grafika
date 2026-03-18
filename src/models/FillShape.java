package models;

import java.awt.*;
import java.util.Collections;
import java.util.List;

public class FillShape extends Shape {
    private Point startPoint;

    public FillShape(Point startPoint, Color color) {
        super(color, 1, LineStyle.SOLID);
        this.startPoint = startPoint;
    }

    public Point getStartPoint() {
        return startPoint;
    }

    @Override
    public void translate(int dx, int dy) {
        startPoint.setX(startPoint.getX() + dx);
        startPoint.setY(startPoint.getY() + dy);
    }

    @Override
    public double getDistance(Point p) {
        return Math.hypot(p.getX() - startPoint.getX(), p.getY() - startPoint.getY());
    }

    @Override
    public List<Point> getControlPoints() {
        return Collections.singletonList(startPoint);
    }
}
