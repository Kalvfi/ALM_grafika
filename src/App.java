import models.Line;
import models.Point;
import rasterizers.Rasterizer;
import rasterizers.TrivialRasterizer;
import models.LineCanvas;
import rasterizers.CanvasRasterizer;
import rasterizers.DottedRasterizer;
import rasters.Raster;
import rasters.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;

public class App {

    private final JPanel panel;
    private final Raster raster;
    private Rasterizer rasterizer;
    private Rasterizer dottedRasterizer;
    private MouseAdapter mouseAdapter;
    private KeyAdapter keyAdapter;
    private Point pHelp1;
    private LineCanvas lineCanvas;
    private CanvasRasterizer canvasRasterizer;
    private boolean dottedMode = false;
    private boolean straightMode = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App(800, 600).start());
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

    public App(int width, int height) {
        JFrame frame = new JFrame();

        frame.setLayout(new BorderLayout());

        frame.setTitle("Delta : " + this.getClass().getName());
        frame.setResizable(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        raster = new RasterBufferedImage(width, height);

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

        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);

        panel.requestFocus();
        panel.requestFocusInWindow();

        rasterizer = new TrivialRasterizer(raster, Color.CYAN);
        dottedRasterizer = new DottedRasterizer(raster, Color.CYAN);

        createAdapters();
        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);
        panel.addKeyListener(keyAdapter);

        lineCanvas = new LineCanvas();
        canvasRasterizer = new CanvasRasterizer(rasterizer, dottedRasterizer);
    }

    private void createAdapters() {
        mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { pHelp1 = new Point(e.getX(), e.getY()); }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point pHelp2 = new Point(e.getX(), e.getY());

                Line line = new Line(pHelp1, pHelp2, dottedMode, straightMode);

                raster.clear();

                lineCanvas.addLine(line);
                canvasRasterizer.rasterize(lineCanvas);

                panel.repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point pHelp2 = new Point(e.getX(), e.getY());

                Line line = new Line(pHelp1, pHelp2, dottedMode, straightMode);

                raster.clear();

                canvasRasterizer.rasterize(lineCanvas);
                if (dottedMode) {
                    dottedRasterizer.rasterize(line);
                } else {
                    rasterizer.rasterize(line);
                }

                panel.repaint();
            }
        };

        keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    dottedMode = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    raster.clear();

                    lineCanvas = new LineCanvas();

                    panel.repaint();
                }
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    straightMode = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    dottedMode = false;
                }
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    straightMode = false;
                }
            }
        };
    }
}
