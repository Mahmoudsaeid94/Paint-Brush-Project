

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;


public class PaintBrush extends JFrame {

    static class DrawnShape {
        String type;          
        int x1, y1, x2, y2;
        Color color;
        boolean dotted;
        boolean filled;
        ArrayList<Point> freeHandPoints; 

    
        DrawnShape(String type, int x1, int y1, int x2, int y2,
                   Color color, boolean dotted, boolean filled) {
            this.type   = type;
            this.x1     = x1;  this.y1 = y1;
            this.x2     = x2;  this.y2 = y2;
            this.color  = color;
            this.dotted = dotted;
            this.filled = filled;
        }

    
        DrawnShape(String type, ArrayList<Point> pts, Color color, boolean dotted) {
            this.type            = type;
            this.freeHandPoints  = pts;
            this.color           = color;
            this.dotted          = dotted;
            this.filled          = false;
        }
    }

    class DrawingPanel extends JPanel {
        private int startX, startY, curX, curY;
        private boolean drawing = false;
        private ArrayList<Point> currentFreePoints = new ArrayList<>();
        private ArrayList<DrawnShape> shapes = new ArrayList<>();

        DrawingPanel() {
            setBackground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    startX = e.getX();
                    startY = e.getY();
                    curX = startX;
                    curY = startY;
                    drawing = true;
                    if (currentTool.equals("FreeHand") || currentTool.equals("Eraser")) {
                        currentFreePoints = new ArrayList<>();
                        currentFreePoints.add(new Point(startX, startY));
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    curX = e.getX();
                    curY = e.getY();
                    drawing = false;

                  
                    if (currentTool.equals("FreeHand") || currentTool.equals("Eraser")) {
                        Color c = currentTool.equals("Eraser") ? Color.WHITE : currentColor;
                        shapes.add(new DrawnShape(currentTool, new ArrayList<>(currentFreePoints), c, dottedCheckbox.isSelected()));
                        currentFreePoints.clear();
                    } else {
                        shapes.add(new DrawnShape(currentTool, startX, startY, curX, curY, currentColor, dottedCheckbox.isSelected(), filledCheckbox.isSelected()));
                    }
                    repaint();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    curX = e.getX();
                    curY = e.getY();
                    if (currentTool.equals("FreeHand") || currentTool.equals("Eraser")) {
                        currentFreePoints.add(new Point(curX, curY));
                    }
                    repaint();
                }
            });
        }

        void clearAll() {
            shapes.clear();
            repaint();
        }

        private void applyStroke(Graphics2D g2, boolean dotted, int width) {
            if (dotted) {
                float[] dash = {6f, 4f};
                g2.setStroke(new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0f));
            } else {
                g2.setStroke(new BasicStroke(width));
            }
        }

    
        private void drawShape(Graphics2D g2, DrawnShape s) {
            g2.setColor(s.color);
            int strokeWidth = s.type.equals("Eraser") ? 15 : 2;
            applyStroke(g2, s.dotted, strokeWidth);

            int x = Math.min(s.x1, s.x2);
            int y = Math.min(s.y1, s.y2);
            int w = Math.abs(s.x2 - s.x1);
            int h = Math.abs(s.y2 - s.y1);

            switch (s.type) {
                case "Rectangle":
                    if (s.filled) g2.fillRect(x, y, w, h);
                    else          g2.drawRect(x, y, w, h);
                    break;
                case "Oval":
                    if (s.filled) g2.fillOval(x, y, w, h);
                    else          g2.drawOval(x, y, w, h);
                    break;
                case "Line":
                    g2.drawLine(s.x1, s.y1, s.x2, s.y2);
                    break;
                case "FreeHand":
                case "Eraser":
                    if (s.freeHandPoints != null && s.freeHandPoints.size() > 1) {
                        for (int i = 1; i < s.freeHandPoints.size(); i++) {
                            Point p1 = s.freeHandPoints.get(i - 1);
                            Point p2 = s.freeHandPoints.get(i);
                            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                        }
                    }
                    break;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

         
            for (DrawnShape s : shapes) {
                drawShape(g2, s);
            }

            if (drawing) {
                DrawnShape temp;
                if (currentTool.equals("FreeHand") || currentTool.equals("Eraser")) {
                    Color c = currentTool.equals("Eraser") ? Color.WHITE : currentColor;
                    temp = new DrawnShape(currentTool, currentFreePoints, c, dottedCheckbox.isSelected());
                } else {
                    temp = new DrawnShape(currentTool, startX, startY, curX, curY, currentColor, dottedCheckbox.isSelected(), filledCheckbox.isSelected());
                }
                drawShape(g2, temp); 
            }
        }
    }

    private Color currentColor = Color.BLACK;
    private String currentTool = "FreeHand";
    private DrawingPanel canvas;
    private JCheckBox dottedCheckbox;
    private JCheckBox filledCheckbox;

    public PaintBrush() {
        super("Paint Brush - Pro Version");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
        toolbar.setBackground(new Color(45, 45, 55));

        toolbar.add(makeLabel("Color:"));
        toolbar.add(makeColorButton("Red", Color.RED));
        toolbar.add(makeColorButton("Green", new Color(0, 160, 60)));
        toolbar.add(makeColorButton("Blue", new Color(30, 100, 220)));
        toolbar.add(makeSeparator());

        toolbar.add(makeLabel("Shape:"));
        toolbar.add(makeToolButton("Rectangle"));
        toolbar.add(makeToolButton("Oval"));
        toolbar.add(makeToolButton("Line"));
        toolbar.add(makeSeparator());

        toolbar.add(makeToolButton("FreeHand"));
        toolbar.add(makeToolButton("Eraser"));
        toolbar.add(makeSeparator());

        dottedCheckbox = makeCheckBox("Dotted");
        filledCheckbox = makeCheckBox("Filled");
        toolbar.add(dottedCheckbox);
        toolbar.add(filledCheckbox);
        toolbar.add(makeSeparator());

        toolbar.add(makeActionButton("Clear All", e -> canvas.clearAll()));

        add(toolbar, BorderLayout.NORTH);
        canvas = new DrawingPanel();
        canvas.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 1));
        add(canvas, BorderLayout.CENTER);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.LIGHT_GRAY);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }

    private JSeparator makeSeparator() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(2, 28));
        sep.setForeground(new Color(90, 90, 110));
        return sep;
    }

    private JCheckBox makeCheckBox(String label) {
        JCheckBox cb = new JCheckBox(label);
        cb.setForeground(Color.WHITE);
        cb.setBackground(new Color(45, 45, 55));
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return cb;
    }

    private JButton makeColorButton(String name, Color color) {
        JButton btn = new JButton(name);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(62, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> currentColor = color);
        return btn;
    }

    private JButton makeToolButton(String tool) {
        JButton btn = new JButton(tool);
        btn.setBackground(new Color(70, 70, 90));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(90, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> currentTool = tool);
        return btn;
    }

    private JButton makeActionButton(String label, ActionListener al) {
        JButton btn = new JButton(label);
        btn.setBackground(new Color(200, 60, 60));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(82, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(al);
        return btn;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(PaintBrush::new);
    }
}



         