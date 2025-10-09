package chat.ai.com;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ChatBubbleRenderer extends JPanel implements ListCellRenderer<ChatMessage> {
    private final JTextArea messageArea = new JTextArea();
    
    // Define maximum width ratio for the chat bubbles (75% for user, 85% for bot)
    private static final float USER_MAX_WIDTH_RATIO = 0.75f;
    private static final float BOT_MAX_WIDTH_RATIO = 0.85f; // Increased width for bot output

    private final BubbleBorder userBubbleBorder = new BubbleBorder(new Color(220, 248, 198), 8, 16, 0);
    private final BubbleBorder botBubbleBorder = new BubbleBorder(Color.WHITE, 8, 16, 0);

    // Custom Border class to draw rounded corners and shadow
    private static class BubbleBorder implements Border {
        private final Color color;
        private final int radius;
        private final int thickness;
        private final int padding;
        private final int shadowOffset = 2;

        public BubbleBorder(Color color, int radius, int thickness, int padding) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int drawX = x + shadowOffset;
            int drawY = y + shadowOffset;
            int drawWidth = width - thickness - shadowOffset;
            int drawHeight = height - thickness - shadowOffset;

            // 1. Draw Shadow (simple offset)
            g2d.setColor(new Color(0, 0, 0, 40)); 
            g2d.fill(new RoundRectangle2D.Float(drawX, drawY, drawWidth, drawHeight, radius, radius));

            // 2. Draw Main Bubble (inset slightly to make shadow visible)
            drawX = x;
            drawY = y;
            drawWidth = width - shadowOffset;
            drawHeight = height - shadowOffset;

            g2d.setColor(color);
            g2d.fill(new RoundRectangle2D.Float(drawX, drawY, drawWidth, drawHeight, radius, radius));

            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + padding, thickness + padding, thickness + padding, thickness + padding);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }
    }

    public ChatBubbleRenderer() {
        setLayout(new BorderLayout());
        // Outer padding for the list item cell
        setBorder(new EmptyBorder(5, 5, 5, 5)); 

        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));
        messageArea.setForeground(Color.BLACK);
        messageArea.setBorder(new EmptyBorder(0, 0, 0, 0));
        messageArea.setOpaque(false); 
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends ChatMessage> list, ChatMessage message, int index, boolean isSelected, boolean cellHasFocus) {
        
        messageArea.setText(message.text());

        // Dynamic styling
        BubbleBorder currentBubble;
        Color foregroundColor;
        float maxWidthRatio;
        
        if (message.sender() == ChatMessage.Sender.USER) {
            currentBubble = userBubbleBorder;
            foregroundColor = new Color(0, 50, 0); 
            maxWidthRatio = USER_MAX_WIDTH_RATIO;
        } else {
            currentBubble = botBubbleBorder;
            foregroundColor = Color.BLACK;
            maxWidthRatio = BOT_MAX_WIDTH_RATIO; // Use the larger ratio for the bot
        }

        messageArea.setForeground(foregroundColor);
        
        // --- Layout and Alignment ---
        removeAll(); 
        
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.add(messageArea, BorderLayout.CENTER);
        bubblePanel.setBorder(currentBubble);
        bubblePanel.setOpaque(false);

        // Calculate the preferred and maximum width
        int maxWidth = list.getWidth();
        // Temporarily set a large fixed width for JTextArea to calculate the full height needed for the text
        messageArea.setSize(new Dimension((int)(maxWidth * maxWidthRatio), 9999));
        
        // Calculate preferred height based on the maximum allowed width
        int preferredHeight = messageArea.getPreferredSize().height + currentBubble.getBorderInsets(bubblePanel).top + currentBubble.getBorderInsets(bubblePanel).bottom;
        
        // Final width is constrained by the content width or the maximum ratio width
        int bubbleWidth = Math.min(messageArea.getPreferredSize().width, (int)(maxWidth * maxWidthRatio));
        
        // Set the size of the bubble panel dynamically so it wraps content, not stretches
        bubblePanel.setPreferredSize(new Dimension(bubbleWidth, preferredHeight));
        
        
        JPanel alignmentPanel = new JPanel(new FlowLayout(
            message.sender() == ChatMessage.Sender.USER ? FlowLayout.RIGHT : FlowLayout.LEFT
        ));
        
        setBackground(list.getBackground());
        alignmentPanel.setBackground(list.getBackground());
        
        alignmentPanel.add(bubblePanel);
        add(alignmentPanel, BorderLayout.CENTER);

        // Handle selection appearance
        if (isSelected) {
            setBackground(list.getSelectionBackground());
            alignmentPanel.setBackground(list.getSelectionBackground());
        }

        return this;
    }
}
