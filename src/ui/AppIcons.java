package ui;

import javax.swing.*;
import java.awt.*;

public class AppIcons {

    // 🎨 Professional Custom Icon Classes with Rounded Square Backgrounds

    // Profile Icon - Matches reference image with outline style
    public static class ProfileButtonIcon implements Icon {
        private final int size;

        public ProfileButtonIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            // Draw profile icon (outline style like reference)
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Head circle (outline)
            g2.drawOval(cx - 4, cy - 6, 8, 8);

            // Body arc (outline) - larger semicircle
            g2.drawArc(cx - 8, cy + 3, 16, 12, 0, 180);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Add Contact Icon - Matches reference with person + plus sign
    public static class AddContactIcon implements Icon {
        private final int size;

        public AddContactIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            // Draw person silhouette (outline style)
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Head circle (outline) - slightly left to make room for plus
            g2.drawOval(cx - 7, cy - 6, 7, 7);

            // Body arc (outline)
            g2.drawArc(cx - 10, cy + 2, 12, 10, 0, 180);

            // Plus sign (like reference image)
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Vertical line of plus
            g2.drawLine(cx + 6, cy - 2, cx + 6, cy + 6);
            // Horizontal line of plus
            g2.drawLine(cx + 2, cy + 2, cx + 10, cy + 2);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Chat Icon - Matches reference with speech bubble outline
    public static class ChatIcon implements Icon {
        private final int size;

        public ChatIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            // Draw speech bubble (EXACTLY matching reference image)
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Main oval bubble - smooth and wide like reference
            int bubbleWidth = 18;
            int bubbleHeight = 13;
            int bubbleX = cx - bubbleWidth / 2;
            int bubbleY = cy - bubbleHeight / 2 - 1;

            // Draw the perfect oval speech bubble
            g2.drawOval(bubbleX, bubbleY, bubbleWidth, bubbleHeight);

            // Draw smooth curved tail (bottom-left)
            java.awt.geom.Path2D.Double tail = new java.awt.geom.Path2D.Double();

            // Start at bubble edge (bottom-left)
            tail.moveTo(cx - 4, cy + 5);

            // Smooth curve to tip
            tail.quadTo(cx - 5.5, cy + 7, cx - 7, cy + 9);

            // Smooth curve back to bubble
            tail.quadTo(cx - 4.5, cy + 7.5, cx - 2.5, cy + 6);

            g2.draw(tail);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Arrow Icon - Upward pointing chevron with rounded square background
    public static class ArrowIcon implements Icon {
        private final int size;

        public ArrowIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            // Draw upward-pointing chevron arrow
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Arrow shape - clean upward chevron
            int arrowSize = 7;
            int[] xPoints = { cx - arrowSize, cx, cx + arrowSize };
            int[] yPoints = { cy + arrowSize / 2, cy - arrowSize / 2, cy + arrowSize / 2 };

            g2.drawPolyline(xPoints, yPoints, 3);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Notification Icon - Bell shape
    public static class NotificationIcon implements Icon {
        private final int size;

        public NotificationIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Bell body
            // Top arc
            g2.drawArc(cx - 5, cy - 6, 10, 10, 0, 180);
            // Sides
            g2.drawLine(cx - 5, cy - 1, cx - 6, cy + 5);
            g2.drawLine(cx + 5, cy - 1, cx + 6, cy + 5);
            // Bottom rim
            g2.drawArc(cx - 6, cy + 3, 12, 4, 180, 180); // Slight curve for bottom

            // Clapper removed as per request

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Exit Icon - Door with arrow outline
    public static class ExitIcon implements Icon {
        private final int size;

        public ExitIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Door Bracket (Left side open box)
            // ] Shape or [ Shape? "Exit" usually means leaving, so arrow points OUT of a
            // door.
            // Symbol: [ ->

            int doorW = 10;
            int doorH = 14;

            // Draw Door bracket [
            // Top line
            g2.drawLine(cx - doorW / 2 + 3, cy - doorH / 2, cx - doorW / 2, cy - doorH / 2);
            // Left line (vertical)
            g2.drawLine(cx - doorW / 2, cy - doorH / 2, cx - doorW / 2, cy + doorH / 2);
            // Bottom line
            g2.drawLine(cx - doorW / 2, cy + doorH / 2, cx - doorW / 2 + 3, cy + doorH / 2);

            // Arrow (Pointing Right)
            // Shaft
            g2.drawLine(cx - 1, cy, cx + 6, cy);
            // Wing Top
            g2.drawLine(cx + 3, cy - 3, cx + 6, cy);
            // Wing Bottom
            g2.drawLine(cx + 3, cy + 3, cx + 6, cy);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Password & Security Icon - Shield with Keyhole
    // Password & Security Icon - Shield Outline
    public static class PasswordSecurityIcon implements Icon {
        private final int size;

        public PasswordSecurityIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Shield Shape - simpler, matching the reference image (no keyhole)
            // Reference: Shield with point at top center and curved sides
            java.awt.geom.Path2D.Double shield = new java.awt.geom.Path2D.Double();

            // Start Top-Left
            shield.moveTo(cx - 7, cy - 7);

            // Top point
            shield.lineTo(cx, cy - 9); // Point up
            shield.lineTo(cx + 7, cy - 7);

            // Sides curve down to bottom point
            // Right side
            shield.curveTo(cx + 7, cy, cx + 5, cy + 6, cx, cy + 9);
            // Left side
            shield.curveTo(cx - 5, cy + 6, cx - 7, cy, cx - 7, cy - 7);

            shield.closePath();

            g2.draw(shield);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Blocked People Icon - Prohibited Sign
    public static class BlockedPeopleIcon implements Icon {
        private final int size;

        public BlockedPeopleIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Prohibited Sign (Circle with slash)
            int r = 8;
            g2.drawOval(cx - r, cy - r, 2 * r, 2 * r);

            // Slash (Top-Left to Bottom-Right)
            int d = 5;
            g2.drawLine(cx - d, cy - d, cx + d, cy + d);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Back Icon - Left Arrow
    public static class BackIcon implements Icon {
        private final int size;

        public BackIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Left pointing arrow (Simple chevron or arrow)
            // Using Chevron <
            int arrowSize = 6;
            int[] xPoints = { cx + arrowSize / 2, cx - arrowSize / 2, cx + arrowSize / 2 };
            int[] yPoints = { cy - arrowSize, cy, cy + arrowSize };

            g2.drawPolyline(xPoints, yPoints, 3);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Search Icon - Magnifying glass without background (for inside text field)
    public static class SearchIcon implements Icon {
        private final int size;

        public SearchIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(150, 150, 150));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Magnifying glass circle
            int r = size / 4;
            g2.drawOval(cx - r - 1, cy - r - 1, 2 * r, 2 * r);

            // Handle
            g2.drawLine(cx + 1, cy + 1, cx + r + 2, cy + r + 2);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Large App Logo for Login/Register hero section
    public static class LargeAppLogo implements Icon {
        private final int size;

        public LargeAppLogo(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int cx = x + size / 2;
            int cy = y + size / 2;
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int bw = (int) (size * 0.4);
            int bh = (int) (size * 0.28);
            g2.drawOval(cx - bw / 2, cy - bh / 2 - (int) (size * 0.05), bw, bh);
            java.awt.geom.Path2D.Double tail = new java.awt.geom.Path2D.Double();
            tail.moveTo(cx - (size * 0.08), cy + bh / 2 - (size * 0.08));
            tail.quadTo(cx - (size * 0.12), cy + bh / 2 + (size * 0.05), cx - (size * 0.18),
                    cy + bh / 2 + (size * 0.1));
            tail.quadTo(cx - (size * 0.1), cy + bh / 2 + (size * 0.04), cx - (size * 0.02),
                    cy + bh / 2 - (size * 0.05));
            g2.draw(tail);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Settings Icon - Gear with outline style
    public static class SettingsIcon implements Icon {
        private final int size;

        public SettingsIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Draw simpler gear - outer circle with 6 notches
            int outerRadius = 7;
            int innerRadius = 3;

            // Draw 6 gear teeth using path
            java.awt.geom.Path2D.Double gear = new java.awt.geom.Path2D.Double();

            for (int i = 0; i < 6; i++) {
                double angle1 = Math.toRadians(i * 60 - 5);
                double angle2 = Math.toRadians(i * 60 + 5);
                double angle3 = Math.toRadians((i + 1) * 60 - 5);

                // Tooth outer edge
                int x1 = (int) (cx + Math.cos(angle1) * outerRadius);
                int y1 = (int) (cy + Math.sin(angle1) * outerRadius);
                int x2 = (int) (cx + Math.cos(angle2) * outerRadius);
                int y2 = (int) (cy + Math.sin(angle2) * outerRadius);

                // Gap between teeth
                int x3 = (int) (cx + Math.cos(angle2) * (innerRadius + 1));
                int y3 = (int) (cy + Math.sin(angle2) * (innerRadius + 1));
                int x4 = (int) (cx + Math.cos(angle3) * (innerRadius + 1));
                int y4 = (int) (cy + Math.sin(angle3) * (innerRadius + 1));

                if (i == 0) {
                    gear.moveTo(x1, y1);
                }
                gear.lineTo(x1, y1);
                gear.lineTo(x2, y2);
                gear.lineTo(x3, y3);
                gear.lineTo(x4, y4);
            }
            gear.closePath();
            g2.draw(gear);

            // Draw center circle
            g2.drawOval(cx - innerRadius, cy - innerRadius, innerRadius * 2, innerRadius * 2);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Switch Icon - Two arrows pointing in opposite directions
    public static class SwitchIcon implements Icon {
        private final int size;

        public SwitchIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int arrowLen = 12;
            int offset = 4;

            // Top Arrow (Points Right)
            int y1 = cy - 3;
            int x1_start = cx - arrowLen / 2;
            int x1_end = cx + arrowLen / 2;
            g2.drawLine(x1_start, y1, x1_end, y1);
            g2.drawLine(x1_end - 3, y1 - 3, x1_end, y1);
            g2.drawLine(x1_end - 3, y1 + 3, x1_end, y1);

            // Bottom Arrow (Points Left)
            int y2 = cy + 3;
            int x2_start = cx - arrowLen / 2;
            int x2_end = cx + arrowLen / 2;
            g2.drawLine(x2_start, y2, x2_end, y2);
            g2.drawLine(x2_start + 3, y2 - 3, x2_start, y2);
            g2.drawLine(x2_start + 3, y2 + 3, x2_start, y2);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // Create Group Icon - Three people silhouette (Center front, two behind)
    public static class CreateGroupIcon implements Icon {
        private final int size;

        public CreateGroupIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw rounded square background
            g2.setColor(new Color(245, 245, 250));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            // Draw rounded square border
            g2.setColor(new Color(210, 210, 215));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, size - 1, size - 1, 10, 10);

            int cx = x + size / 2;
            int cy = y + size / 2;

            // 🎨 Improved Group Icon Design - Refined silhouettes and better layering
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Background Figures (Left and Right) - Slightly smaller and offset
            // Left Background Person
            int lx = cx - 6;
            int ly = cy - 1;
            g2.drawOval(lx - 2, ly - 5, 5, 5); // Head
            g2.drawArc(lx - 4, ly + 1, 9, 7, 0, 180); // Body

            // Right Background Person
            int rx = cx + 6;
            int ry = cy - 1;
            g2.drawOval(rx - 3, ry - 5, 5, 5); // Head
            g2.drawArc(rx - 5, ry + 1, 9, 7, 0, 180); // Body

            // Foreground Figure (Center) - Larger and prominent
            int mx = cx;
            int my = cy + 1;

            // 🛡️ Masking - Fill center person to cleanly overlap background figures
            g2.setColor(new Color(245, 245, 250)); // Match background color
            g2.fillOval(mx - 4, my - 6, 8, 8); // Head Fill
            g2.setStroke(new BasicStroke(3.0f)); // Thicker stroke for mask margin
            g2.drawArc(mx - 7, my + 3, 14, 10, 0, 180); // Body Mask
            g2.fillArc(mx - 7, my + 3, 14, 10, 0, 180); // Body Fill

            // 🖋️ Outline Foreground Person
            g2.setColor(new Color(30, 30, 35));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Center Head
            g2.drawOval(mx - 4, my - 6, 8, 8);
            // Center Body
            g2.drawArc(mx - 7, my + 3, 14, 10, 0, 180);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
