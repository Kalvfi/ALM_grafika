import models.*;
import rasterizers.*;
import rasters.Raster;
import rasters.RasterBufferedImage;

import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;

public class App {

    private final JPanel panel;
    private final Raster raster;
    private final ShapeCanvas canvas;
    private final ShapeRasterizer shapeRasterizer;

    // Globální stavy
    public enum Mode { LINE, POLYGON, RECTANGLE, CIRCLE, FILL, SELECT, ERASER }
    private Mode currentMode = Mode.LINE;
    private Color currentColor = Color.WHITE;
    private int currentThickness = 2;
    private LineStyle currentStyle = LineStyle.SOLID;
    private boolean ctrlPressed = false;
    private boolean straightMode = false;

    // Pomocné stavy
    private Point pHelp1;
    private Polygon currentPolygon;
    private Point activePoint;
    private Shape selectedShape;
    private Point lastMouse;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App(1000, 700).start());
    }

    public void clear(int color) {
        raster.setClearColor(color);
        raster.clear();
    }

    public void present(Graphics graphics) {
        raster.repaint(graphics);
    }

    public void start() {
        clear(0xaaaaaa);
        panel.repaint();
    }

    private LineStyle getActiveStyle() {
        return ctrlPressed ? LineStyle.DOTTED : currentStyle;
    }

    // Překreslení plátna s náhledy záchytných bodů
    public void redraw() {
        raster.clear();
        shapeRasterizer.rasterize(canvas);
        if (currentMode == Mode.SELECT || currentMode == Mode.ERASER) {
            for (Shape s : canvas.getShapes()) {
                for (Point p : s.getControlPoints()) {
                    shapeRasterizer.drawCircle(p.getX(), p.getY(), 4, Color.RED, LineStyle.SOLID, 2);
                }
            }
        }
    }

    // Uzamčení úhlu (Zarovnání Shift)
    private Point snap(Point p1, Point p2) {
        int dx = p2.getX() - p1.getX();
        int dy = p2.getY() - p1.getY();
        double angle = Math.atan2(dy, dx);
        double snappedAngle = Math.round(angle / (Math.PI / 4)) * (Math.PI / 4);
        double distance = Math.hypot(dx, dy);
        int nx = p1.getX() + (int) Math.round(Math.cos(snappedAngle) * distance);
        int ny = p1.getY() + (int) Math.round(Math.sin(snappedAngle) * distance);
        return new Point(nx, ny);
    }

    public App(int width, int height) {
        JFrame frame = new JFrame();
        frame.setLayout(new BorderLayout());
        frame.setTitle("Malování - " + this.getClass().getName());
        frame.setResizable(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        raster = new RasterBufferedImage(width, height);
        canvas = new ShapeCanvas();
        shapeRasterizer = new ShapeRasterizer(raster);

        panel = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                present(g);
            }
        };
        panel.setPreferredSize(new Dimension(width, height));

        initUI(frame);

        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);

        panel.requestFocus();
        panel.requestFocusInWindow();

        setupListeners();
    }

    private void switchMode(Mode mode) {
        this.currentMode = mode;
        this.currentPolygon = null;
        this.pHelp1 = null;
        this.activePoint = null;
        this.selectedShape = null;
        redraw();
        present(panel.getGraphics());
        panel.requestFocusInWindow();
    }

    private void initUI(JFrame frame) {
        JToolBar toolBar = new JToolBar();
        ButtonGroup modeGroup = new ButtonGroup();

        JToggleButton btnLine = new JToggleButton("Čára", true);
        btnLine.addActionListener(e -> switchMode(Mode.LINE));
        modeGroup.add(btnLine);

        JToggleButton btnPoly = new JToggleButton("Polygon");
        btnPoly.addActionListener(e -> switchMode(Mode.POLYGON));
        modeGroup.add(btnPoly);

        JToggleButton btnRect = new JToggleButton("Obdélník");
        btnRect.addActionListener(e -> switchMode(Mode.RECTANGLE));
        modeGroup.add(btnRect);

        JToggleButton btnCirc = new JToggleButton("Kružnice");
        btnCirc.addActionListener(e -> switchMode(Mode.CIRCLE));
        modeGroup.add(btnCirc);

        JToggleButton btnFill = new JToggleButton("Výplň");
        btnFill.addActionListener(e -> switchMode(Mode.FILL));
        modeGroup.add(btnFill);

        JToggleButton btnEraser = new JToggleButton("Guma");
        btnEraser.addActionListener(e -> switchMode(Mode.ERASER));
        modeGroup.add(btnEraser);

        JToggleButton btnSelect = new JToggleButton("Přesun / Úprava");
        btnSelect.addActionListener(e -> switchMode(Mode.SELECT));
        modeGroup.add(btnSelect);

        JButton btnColor = new JButton("Barva");
        btnColor.addActionListener(e -> {
            Color c = JColorChooser.showDialog(frame, "Vyberte barvu", currentColor);
            if (c != null) currentColor = c;
            panel.requestFocusInWindow();
        });

        JComboBox<String> styleCombo = new JComboBox<>(new String[]{"Plná", "Přerušovaná", "Tečkovaná"});
        styleCombo.addActionListener(e -> {
            int idx = styleCombo.getSelectedIndex();
            if (idx == 0) currentStyle = LineStyle.SOLID;
            else if (idx == 1) currentStyle = LineStyle.DASHED;
            else currentStyle = LineStyle.DOTTED;
            panel.requestFocusInWindow();
        });

        JSlider sldThickness = new JSlider(1, 20, 2);
        sldThickness.addChangeListener(e -> {
            currentThickness = sldThickness.getValue();
            panel.requestFocusInWindow();
        });

        JButton btnClear = new JButton("Smazat vše");
        btnClear.addActionListener(e -> {
            canvas.clear();
            redraw();
            present(panel.getGraphics());
            panel.requestFocusInWindow();
        });

        toolBar.add(btnLine);
        toolBar.add(btnPoly);
        toolBar.add(btnRect);
        toolBar.add(btnCirc);
        toolBar.addSeparator();
        toolBar.add(btnFill);
        toolBar.add(btnEraser);
        toolBar.add(btnSelect);
        toolBar.addSeparator();
        toolBar.add(btnColor);
        toolBar.add(new JLabel(" Styl: "));
        toolBar.add(styleCombo);
        toolBar.add(new JLabel(" Tloušťka: "));
        toolBar.add(sldThickness);
        toolBar.addSeparator();
        toolBar.add(btnClear);

        frame.add(toolBar, BorderLayout.NORTH);
    }

    private void eraseAt(int x, int y) {
        Shape s = canvas.getShapeAt(x, y);
        if (s != null) {
            canvas.removeShape(s);
            redraw();
            present(panel.getGraphics());
        }
    }

    private void setupListeners() {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) || e.getClickCount() == 2) {
                    if (currentMode == Mode.POLYGON && currentPolygon != null && currentPolygon.getPoints().size() >= 3) {
                        currentPolygon.setClosed(true);
                        canvas.addShape(currentPolygon);
                        currentPolygon = null;
                        redraw();
                        present(panel.getGraphics());
                        return;
                    }
                }

                if (currentMode == Mode.SELECT) {
                    activePoint = canvas.getPointAt(e.getX(), e.getY());
                    if (activePoint == null) {
                        selectedShape = canvas.getShapeAt(e.getX(), e.getY());
                        lastMouse = new Point(e.getX(), e.getY());
                    }
                } else if (currentMode == Mode.ERASER) {
                    eraseAt(e.getX(), e.getY());
                } else if (currentMode == Mode.FILL) {
                    canvas.addShape(new FillShape(new Point(e.getX(), e.getY()), currentColor));
                    redraw();
                    present(panel.getGraphics());
                } else if (currentMode == Mode.POLYGON) {
                    if (currentPolygon == null) {
                        currentPolygon = new Polygon(currentColor, currentThickness, getActiveStyle());
                    }
                    Point nextPoint = new Point(e.getX(), e.getY());
                    if (straightMode && currentPolygon.getLastPoint() != null) {
                        nextPoint = snap(currentPolygon.getLastPoint(), nextPoint);
                    }
                    currentPolygon.addPoint(nextPoint);
                    redraw();
                    present(panel.getGraphics());
                } else {
                    pHelp1 = new Point(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (pHelp1 != null) {
                    Point pHelp2 = new Point(e.getX(), e.getY());
                    if (currentMode == Mode.LINE) {
                        if (straightMode) pHelp2 = snap(pHelp1, pHelp2);
                        canvas.addShape(new Line(pHelp1, pHelp2, currentColor, currentThickness, getActiveStyle()));
                    } else if (currentMode == Mode.RECTANGLE) {
                        if (straightMode) {
                            int dx = pHelp2.getX() - pHelp1.getX(), dy = pHelp2.getY() - pHelp1.getY();
                            int max = Math.max(Math.abs(dx), Math.abs(dy));
                            pHelp2 = new Point(pHelp1.getX() + max * (dx < 0 ? -1 : 1), pHelp1.getY() + max * (dy < 0 ? -1 : 1));
                        }
                        canvas.addShape(new Rectangle(pHelp1, pHelp2, currentColor, currentThickness, getActiveStyle()));
                    } else if (currentMode == Mode.CIRCLE) {
                        canvas.addShape(new Circle(pHelp1, pHelp2, currentColor, currentThickness, getActiveStyle()));
                    }
                    pHelp1 = null;
                    redraw();
                    present(panel.getGraphics());
                }

                if (currentMode == Mode.SELECT) {
                    activePoint = null;
                    selectedShape = null;
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (currentMode == Mode.ERASER) {
                    eraseAt(e.getX(), e.getY());
                    return;
                }

                handleMove(e);
            }
            @Override
            public void mouseMoved(MouseEvent e) { handleMove(e); }

            private void handleMove(MouseEvent e) {
                if (currentMode == Mode.SELECT) {
                    if (activePoint != null) {
                        activePoint.setX(e.getX()); activePoint.setY(e.getY());
                        redraw(); present(panel.getGraphics());
                    } else if (selectedShape != null) {
                        int dx = e.getX() - lastMouse.getX(); int dy = e.getY() - lastMouse.getY();
                        selectedShape.translate(dx, dy);
                        lastMouse = new Point(e.getX(), e.getY());
                        redraw(); present(panel.getGraphics());
                    }
                } else if (currentMode == Mode.LINE || currentMode == Mode.RECTANGLE || currentMode == Mode.CIRCLE) {
                    if (pHelp1 != null) {
                        Point pHelp2 = new Point(e.getX(), e.getY());
                        redraw();

                        if (currentMode == Mode.LINE) {
                            if (straightMode) pHelp2 = snap(pHelp1, pHelp2);
                            shapeRasterizer.drawLine(pHelp1.getX(), pHelp1.getY(), pHelp2.getX(), pHelp2.getY(), currentColor, getActiveStyle(), currentThickness);
                        } else if (currentMode == Mode.RECTANGLE) {
                            if (straightMode) {
                                int dx = pHelp2.getX() - pHelp1.getX(), dy = pHelp2.getY() - pHelp1.getY();
                                int max = Math.max(Math.abs(dx), Math.abs(dy));
                                pHelp2 = new Point(pHelp1.getX() + max * (dx < 0 ? -1 : 1), pHelp1.getY() + max * (dy < 0 ? -1 : 1));
                            }
                            int x1 = pHelp1.getX(), y1 = pHelp1.getY(), x2 = pHelp2.getX(), y2 = pHelp2.getY();
                            shapeRasterizer.drawLine(x1, y1, x2, y1, currentColor, getActiveStyle(), currentThickness);
                            shapeRasterizer.drawLine(x2, y1, x2, y2, currentColor, getActiveStyle(), currentThickness);
                            shapeRasterizer.drawLine(x2, y2, x1, y2, currentColor, getActiveStyle(), currentThickness);
                            shapeRasterizer.drawLine(x1, y2, x1, y1, currentColor, getActiveStyle(), currentThickness);
                        } else if (currentMode == Mode.CIRCLE) {
                            int r = (int) Math.hypot(pHelp2.getX() - pHelp1.getX(), pHelp2.getY() - pHelp1.getY());
                            shapeRasterizer.drawCircle(pHelp1.getX(), pHelp1.getY(), r, currentColor, getActiveStyle(), currentThickness);
                        }
                        present(panel.getGraphics());
                    }
                } else if (currentMode == Mode.POLYGON && currentPolygon != null) {
                    Point pHelp2 = new Point(e.getX(), e.getY());
                    if (straightMode && currentPolygon.getLastPoint() != null) pHelp2 = snap(currentPolygon.getLastPoint(), pHelp2);

                    redraw();
                    shapeRasterizer.drawShape(currentPolygon);

                    if (currentPolygon.getLastPoint() != null) {
                        shapeRasterizer.drawLine(currentPolygon.getLastPoint().getX(), currentPolygon.getLastPoint().getY(),
                                pHelp2.getX(), pHelp2.getY(), currentColor, getActiveStyle(), currentThickness);
                    }
                    present(panel.getGraphics());
                }
            }
        };

        KeyAdapter keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) ctrlPressed = true;
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) straightMode = true;
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    canvas.clear();
                    redraw();
                    present(panel.getGraphics());
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) ctrlPressed = false;
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) straightMode = false;
            }
        };

        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);
        panel.addKeyListener(keyAdapter);
    }
}
