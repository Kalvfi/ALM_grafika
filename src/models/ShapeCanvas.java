package models;

import java.util.ArrayList;
import java.util.List;

public class ShapeCanvas {
    private List<Shape> shapes;

    public ShapeCanvas() {
        shapes = new ArrayList<>();
    }

    public void addShape(Shape shape) {
        shapes.add(shape);
    }
    public void removeShape(Shape shape) {
        shapes.remove(shape);
    }
    public List<Shape> getShapes() {
        return shapes;
    }
    public void clear() {
        shapes.clear();
    }

    // Získání objektu nejbližšího ke kurzoru
    public Shape getShapeAt(int x, int y) {
        Shape closest = null;
        double minD = Double.MAX_VALUE;
        for (int i = shapes.size() - 1; i >= 0; i--) {
            Shape shape = shapes.get(i);
            double d = shape.getDistance(new Point(x, y));
            if (d < Math.max(5, shape.getThickness() + 3) && d < minD) {
                minD = d;
                closest = shape;
            }
        }
        return closest;
    }

    public Point getPointAt(int x, int y) {
        for (Shape s : shapes) {
            for (Point p : s.getControlPoints()) {
                if (Math.hypot(p.getX() - x, p.getY() - y) < 8) return p;
            }

        }
        return null;
    }
}
