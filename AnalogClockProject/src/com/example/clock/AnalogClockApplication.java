package com.example.clock;
import java.awt.*;
import java.awt.event.*;
import java.util.Calendar;
/*
 * AnalogClockApplication
 *
 * This is a standalone Java AWT application that displays a customizable analog clock.
 * It replaces the deprecated Applet approach while still demonstrating AWT graphics,
 * threading for animation, and event handling for UI controls.
 *
 * Key Features:
 * - Real-time analog clock display.
 * - Customizable clock face, hour, minute, and second hand colors.
 * - Option to show/hide digital time.
 * - Uses AWT for all graphics and UI components.
 * - Implements threading for smooth animation.
 * - Basic double buffering to reduce flicker.
 * - Runs as a standard desktop application.
 *
 * Compile: `javac src/com/example/clock/AnalogClockApplication.java`
 * Run: `java -cp src com.example.clock.AnalogClockApplication`
 */
class AnalogClockApplication extends Frame implements Runnable, ItemListener {
    // --- UI Components ---
    private Choice faceColorChoice;
    private Choice hourHandColorChoice;
    private Choice minuteHandColorChoice;
    private Choice secondHandColorChoice;
    private Checkbox showDigitalTimeCheckbox;
    private Panel controlPanel;
    // --- Clock Properties ---
    private Color faceColor = Color.WHITE;
    private Color hourHandColor = Color.BLACK;
    private Color minuteHandColor = Color.BLUE;
    private Color secondHandColor = Color.RED;
    private boolean showDigitalTime = false;
    // --- Animation Thread ---
    private Thread clockThread = null;
    // --- Double Buffering Variables ---
    private Image offscreenImage;
    private Graphics offscreenGraphics;
    /**
     * Constructor for the AnalogClockApplication.
     * Sets up the frame, UI components, and event listeners.
     */
    public AnalogClockApplication() {
        super("Customizable Analog Clock");
        setBackground(Color.LIGHT_GRAY);
        setLayout(new BorderLayout());
        controlPanel = new Panel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.setBackground(new Color(220, 220, 220));
        // --- Clock Face Color Choice ---
        faceColorChoice = new Choice();
        faceColorChoice.add("White");
        faceColorChoice.add("Light Gray");
        faceColorChoice.add("Cyan");
        faceColorChoice.add("Yellow");
        faceColorChoice.add("Orange");
        faceColorChoice.select("White"); // Default selection
        faceColorChoice.addItemListener(this); // Register for item events
        controlPanel.add(new Label("Face:"));
        controlPanel.add(faceColorChoice);
        // --- Hour Hand Color Choice ---
        hourHandColorChoice = new Choice();
        hourHandColorChoice.add("Black");
        hourHandColorChoice.add("Dark Gray");
        hourHandColorChoice.add("Green");
        hourHandColorChoice.add("Magenta");
        hourHandColorChoice.add("Brown");
        hourHandColorChoice.select("Black"); // Default selection
        hourHandColorChoice.addItemListener(this);
        controlPanel.add(new Label("Hour Hand:"));
        controlPanel.add(hourHandColorChoice);
        // --- Minute Hand Color Choice ---
        minuteHandColorChoice = new Choice();
        minuteHandColorChoice.add("Blue");
        minuteHandColorChoice.add("Dark Blue");
        minuteHandColorChoice.add("Purple");
        minuteHandColorChoice.add("Red");
        minuteHandColorChoice.add("Orange");
        minuteHandColorChoice.select("Blue"); // Default selection
        minuteHandColorChoice.addItemListener(this);
        controlPanel.add(new Label("Minute Hand:"));
        controlPanel.add(minuteHandColorChoice);
        // --- Second Hand Color Choice ---
        secondHandColorChoice = new Choice();
        secondHandColorChoice.add("Red");
        secondHandColorChoice.add("Orange");
        secondHandColorChoice.add("Green");
        secondHandColorChoice.add("Yellow");
        secondHandColorChoice.add("Cyan");
        secondHandColorChoice.select("Red"); // Default selection
        secondHandColorChoice.addItemListener(this);
        controlPanel.add(new Label("Second Hand:"));
        controlPanel.add(secondHandColorChoice);
        showDigitalTimeCheckbox = new Checkbox("Show Digital Time", false);
        showDigitalTimeCheckbox.addItemListener(this);
        controlPanel.add(showDigitalTimeCheckbox);
        add(controlPanel, BorderLayout.NORTH);
        setSize(600, 500);
        setVisible(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent we) {
                stopClockThread(); 
                dispose();         
                System.exit(0);    
            }
        });
        startClockThread(); 
    }
    private void startClockThread() {
        if (clockThread == null) {
            clockThread = new Thread(this);
            clockThread.start();  
        }
    }
    private void stopClockThread() {
        clockThread = null;
    }
    @Override
    public void run() {
        Thread currentThread = Thread.currentThread();
        while (currentThread == clockThread) {
            repaint(); // Request the component to repaint itself (calls update, then paint)
            try {
                Thread.sleep(1000); // Pause for 1 second (1000 milliseconds)
            } catch (InterruptedException e) {
                System.out.println("Clock thread interrupted: " + e.getMessage());
                break; // Exit loop if interrupted
            }
        }
    }

    /**
     * This method is called to update the component's display.
     * It implements double buffering to reduce flicker during animation.
     *
     * @param g The Graphics context to draw on.
     */
    @Override
    public void update(Graphics g) {
        // Initialize offscreen buffer if it's null or size has changed
        if (offscreenImage == null || offscreenImage.getWidth(this) != getSize().width || offscreenImage.getHeight(this) != getSize().height) {
            offscreenImage = createImage(getSize().width, getSize().height);
            offscreenGraphics = offscreenImage.getGraphics();
        }
        // Clear the offscreen buffer with the background color
        offscreenGraphics.setColor(getBackground());
        offscreenGraphics.fillRect(0, 0, getSize().width, getSize().height);
        // Call the paint method to draw on the offscreen buffer
        paint(offscreenGraphics);
        // Draw the offscreen buffer to the actual screen
        g.drawImage(offscreenImage, 0, 0, this);
    }

    /**
     * This method is responsible for drawing the clock and its elements.
     * It's called by repaint() or update().
     *
     * @param g The Graphics context to draw on.
     */
    @Override
    public void paint(Graphics g) {
        // Calculate the center and radius of the clock
        // The clock will be placed in the center of the available space (excluding control panel)
        int frameWidth = getSize().width;
        int frameHeight = getSize().height;
        // Get the insets (borders, title bar) of the frame to calculate usable drawing area
        Insets insets = getInsets();
        int usableWidth = frameWidth - insets.left - insets.right;
        int usableHeight = frameHeight - insets.top - insets.bottom;
        // Determine the clock's center and radius based on the smaller dimension to fit
        int controlPanelHeight = (controlPanel != null) ? controlPanel.getHeight() : 0;
        int clockDrawingHeight = usableHeight - controlPanelHeight;
        int centerX = insets.left + usableWidth / 2;
        int centerY = insets.top + controlPanelHeight + clockDrawingHeight / 2;
        int radius = (int) (Math.min(usableWidth, clockDrawingHeight) / 2 * 0.8);
        if (radius <= 0) return;
        // --- Draw Clock Face ---
        g.setColor(faceColor);
        g.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        g.setColor(Color.BLACK); // Border color
        g.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        // --- Draw Clock Center Dot ---
        g.fillOval(centerX - 5, centerY - 5, 10, 10);
        // --- Draw Hour Marks (12, 3, 6, 9) ---
        g.setFont(new Font("SansSerif", Font.BOLD, radius / 8)); 
        int markLength = radius / 10;
        int numRadius = radius - markLength - 5; // Position for numbers
        g.drawString("12", centerX - (g.getFontMetrics().stringWidth("12") / 2), centerY - numRadius + (g.getFontMetrics().getHeight() / 2));
        g.drawString("3", centerX + numRadius - (g.getFontMetrics().stringWidth("3") / 2), centerY + (g.getFontMetrics().getHeight() / 2));
        g.drawString("6", centerX - (g.getFontMetrics().stringWidth("6") / 2), centerY + numRadius + (g.getFontMetrics().getHeight() / 2));
        g.drawString("9", centerX - numRadius - (g.getFontMetrics().stringWidth("9") / 2), centerY + (g.getFontMetrics().getHeight() / 2));
        // --- Get Current Time ---
        Calendar now = Calendar.getInstance();
        int hours = now.get(Calendar.HOUR_OF_DAY); // 0-23
        int minutes = now.get(Calendar.MINUTE);
        int seconds = now.get(Calendar.SECOND);
        // Convert 24-hour format to 12-hour format for analog display
        if (hours > 12) hours -= 12;
        if (hours == 0) hours = 12; 
        // Second hand: 6 degrees per second (360/60)
        double secondAngle = Math.toRadians(seconds * 6 - 90); // -90 to start from top (12 o'clock)
        // Minute hand: 6 degrees per minute + 0.1 degrees per second (360/60 + (360/60)/60)
        double minuteAngle = Math.toRadians((minutes * 6) + (seconds * 0.1) - 90);
        // Hour hand: 30 degrees per hour + 0.5 degrees per minute + (0.5/60) degrees per second
        double hourAngle = Math.toRadians((hours * 30) + (minutes * 0.5) + (seconds * (0.5/60)) - 90);
        // --- Draw Hands ---
        // Second Hand
        g.setColor(secondHandColor);
        drawHand(g, centerX, centerY, (int) (radius * 0.8), secondAngle, 1); // 80% of radius, thickness 1
        // Minute Hand
        g.setColor(minuteHandColor);
        drawHand(g, centerX, centerY, (int) (radius * 0.7), minuteAngle, 3); // 70% of radius, thickness 3
        // Hour Hand
        g.setColor(hourHandColor);
        drawHand(g, centerX, centerY, (int) (radius * 0.5), hourAngle, 5); // 50% of radius, thickness 5
        // --- Draw Digital Time (if enabled) ---
        if (showDigitalTime) {
            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Monospaced", Font.PLAIN, radius / 6)); // Smaller font for digital time
            String digitalTime = String.format("%02d:%02d:%02d", now.get(Calendar.HOUR_OF_DAY), minutes, seconds);
            int digitalTimeWidth = g.getFontMetrics().stringWidth(digitalTime);
            int digitalTimeHeight = g.getFontMetrics().getHeight();
            g.drawString(digitalTime, centerX - digitalTimeWidth / 2, centerY + radius + digitalTimeHeight + 10); // Below the clock
        }
    }
    /**
     * Helper method to draw a clock hands
     * @param g       The Graphics context.
     * @param x       The x-coordinate of the center of the clock.
     * @param y       The y-coordinate of the center of the clock.
     * @param length  The length of the hand.
     * @param angle   The angle of the hand in radians (0 is right, increases clockwise).
     * @param thickness The thickness of the hand.
     */
    private void drawHand(Graphics g, int x, int y, int length, double angle, int thickness) {
        int x2 = x + (int) (length * Math.cos(angle));
        int y2 = y + (int) (length * Math.sin(angle));

        // For thicker lines, we can draw multiple lines or use Graphics2D (more advanced)
        // For simplicity, we'll draw multiple lines for thickness in AWT Graphics
        if (thickness > 1 && g instanceof Graphics2D) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x, y, x2, y2);
            g2d.setStroke(new BasicStroke(1)); // Reset stroke
        } else {
            // Fallback for basic Graphics or if thickness is 1
            for (int i = 0; i < thickness; i++) {
                g.drawLine(x, y + i - (thickness / 2), x2, y2 + i - (thickness / 2));
            }
        }
    }
    /**
     * Handles item state changes for Choice and Checkbox components.
     *
     * @param e The ItemEvent generated by the component.
     */
    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == faceColorChoice) {
            faceColor = getColorFromString(faceColorChoice.getSelectedItem());
        } else if (e.getSource() == hourHandColorChoice) {
            hourHandColor = getColorFromString(hourHandColorChoice.getSelectedItem());
        } else if (e.getSource() == minuteHandColorChoice) {
            minuteHandColor = getColorFromString(minuteHandColorChoice.getSelectedItem());
        } else if (e.getSource() == secondHandColorChoice) {
            secondHandColor = getColorFromString(secondHandColorChoice.getSelectedItem());
        } else if (e.getSource() == showDigitalTimeCheckbox) {
            showDigitalTime = showDigitalTimeCheckbox.getState();
        }
        repaint(); // Request repaint to update the display with new settings
    }

    /**
     * Helper method to convert a color name string to a AWT Color object.
     *
     * @param colorName The string name of the color.
     * @return The corresponding Color object. Defaults to Black if not found.
     */
    private Color getColorFromString(String colorName) {
        switch (colorName) {
            case "White": return Color.WHITE;
            case "Black": return Color.BLACK;
            case "Blue": return Color.BLUE;
            case "Red": return Color.RED;
            case "Green": return Color.GREEN;
            case "Yellow": return Color.YELLOW;
            case "Cyan": return Color.CYAN;
            case "Magenta": return Color.MAGENTA;
            case "Orange": return Color.ORANGE;
            case "Pink": return Color.PINK;
            case "Gray": return Color.GRAY;
            case "Light Gray": return Color.LIGHT_GRAY;
            case "Dark Gray": return Color.DARK_GRAY;
            case "Brown": return new Color(139, 69, 19); // Custom brown
            case "Purple": return new Color(128, 0, 128); // Custom purple
            default: return Color.BLACK; // Default color
        }
    }
    /**
     * Main method to start the application.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Create an instance of our application frame
        new AnalogClockApplication();
    }
}
