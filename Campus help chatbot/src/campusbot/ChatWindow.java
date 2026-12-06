package campusbot;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Simple, modern Java Swing chat-window GUI for the Campus Help Chatbot.
 */
public class ChatWindow extends JFrame {

    private static final Color HEADER_BG = new Color(30, 58, 95);
    private static final Color CHAT_BG = new Color(243, 246, 250);
    private static final Color USER_BUBBLE_BG = new Color(37, 99, 235);
    private static final Color BOT_BUBBLE_BG = Color.WHITE;
    private static final Color BOT_BORDER = new Color(216, 224, 234);
    private static final Color MUTED_TEXT = new Color(100, 116, 139);
    private static final Color FUZZY_BADGE = new Color(180, 83, 9);
    private static final Color UNANSWERED_BADGE = new Color(185, 28, 28);
    private static final Color EXACT_BADGE = new Color(21, 128, 61);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final CampusChatbot chatbot;
    private final ScrollableChatPanel messagesPanel;
    private final JScrollPane scrollPane;
    private final JTextField inputField;

    public ChatWindow(CampusChatbot chatbot) {
        super("Campus Help Chatbot");
        this.chatbot = chatbot;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 640);
        setMinimumSize(new Dimension(560, 460));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header bar
        add(buildHeader(), BorderLayout.NORTH);

        // Chat transcript area
        messagesPanel = new ScrollableChatPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(CHAT_BG);
        messagesPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom controls (Quick-prompt chips + Input bar)
        inputField = new JTextField();
        add(buildBottomPanel(), BorderLayout.SOUTH);

        showWelcomeMessage();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Campus Help Chatbot");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subtitle = new JLabel("Rule-Based Assistant  |  HashMap + Fuzzy Spelling + Unanswered Logger");
        subtitle.setForeground(new Color(203, 213, 225));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton topicsBtn = createHeaderButton("Topics");
        topicsBtn.addActionListener(e -> submitQuestion("help"));

        JButton logBtn = createHeaderButton("Unanswered Log");
        logBtn.addActionListener(e -> showUnansweredLogDialog());

        JButton clearBtn = createHeaderButton("Clear");
        clearBtn.addActionListener(e -> {
            messagesPanel.removeAll();
            messagesPanel.revalidate();
            messagesPanel.repaint();
            showWelcomeMessage();
        });

        actions.add(topicsBtn);
        actions.add(logBtn);
        actions.add(clearBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JButton createHeaderButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(45, 82, 130));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(96, 130, 174)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BOT_BORDER));

        // Quick-prompt chips for easy demoing
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        chips.setBackground(new Color(248, 250, 252));
        chips.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BOT_BORDER));

        String[][] quickPrompts = {
            {"Library Timings", "What are the library timings?"},
            {"Exam Dates", "When are the exam dates?"},
            {"Canteen Menu", "Show me the canteen menu"},
            {"Who to Contact", "Who should I contact for help?"},
            {"Try Typo: \"libary\"", "When does the libary open?"},
            {"Rule-Based vs AI", "How do you differ from AI?"}
        };

        for (String[] pair : quickPrompts) {
            JButton chip = new JButton(pair[0]);
            chip.setFocusPainted(false);
            chip.setBackground(Color.WHITE);
            chip.setForeground(HEADER_BG);
            chip.setFont(new Font("SansSerif", Font.PLAIN, 12));
            chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BOT_BORDER),
                new EmptyBorder(4, 10, 4, 10)
            ));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final String promptText = pair[1];
            chip.addActionListener(e -> submitQuestion(promptText));
            chips.add(chip);
        }

        // Input row
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setBackground(Color.WHITE);
        inputRow.setBorder(new EmptyBorder(10, 14, 12, 14));

        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BOT_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        inputField.addActionListener(e -> handleSend());

        JButton sendBtn = new JButton("Send");
        sendBtn.setFocusPainted(false);
        sendBtn.setBackground(USER_BUBBLE_BG);
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        sendBtn.setBorder(new EmptyBorder(8, 20, 8, 20));
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(e -> handleSend());

        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        bottom.add(chips, BorderLayout.NORTH);
        bottom.add(inputRow, BorderLayout.CENTER);
        return bottom;
    }

    private void showWelcomeMessage() {
        String welcome = "Welcome! Ask me anything about campus — library timings, exam dates, "
            + "the canteen menu, or who to contact.\n"
            + "Tip: Even if you misspell a word like \"libary\" or \"cantene\", I'll still try to match it!";
        addBotBubble(welcome, "Ready (HashMap + Levenshtein matcher initialized)", EXACT_BADGE);
    }

    private void handleSend() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        inputField.setText("");
        submitQuestion(text);
    }

    private void submitQuestion(String question) {
        addUserBubble(question);
        CampusChatbot.BotReply reply = chatbot.ask(question);
        Color badgeColor = !reply.isAnswered()
            ? UNANSWERED_BADGE
            : (reply.isFuzzyMatched() ? FUZZY_BADGE : EXACT_BADGE);
        addBotBubble(reply.getAnswer(), reply.getMatchDetails(), badgeColor);
        inputField.requestFocusInWindow();
    }

    private void addUserBubble(String text) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 90, 6, 0));

        JPanel bubble = new JPanel(new BorderLayout(0, 4));
        bubble.setBackground(USER_BUBBLE_BG);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        JTextArea area = createMessageTextArea(text, Color.WHITE);
        JLabel meta = new JLabel("You  •  " + LocalTime.now().format(TIME_FMT), SwingConstants.RIGHT);
        meta.setForeground(new Color(219, 234, 254));
        meta.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bubble.add(area, BorderLayout.CENTER);
        bubble.add(meta, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(bubble, BorderLayout.EAST);
        row.add(wrapper, BorderLayout.CENTER);

        appendRow(row);
    }

    private void addBotBubble(String text, String matchDetails, Color badgeColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 8, 70));

        JPanel bubble = new JPanel(new BorderLayout(0, 6));
        bubble.setBackground(BOT_BUBBLE_BG);
        bubble.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BOT_BORDER),
            new EmptyBorder(10, 14, 10, 14)
        ));

        JTextArea area = createMessageTextArea(text, new Color(30, 41, 59));

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);

        JLabel matchLabel = new JLabel(matchDetails);
        matchLabel.setForeground(badgeColor);
        matchLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JLabel timeLabel = new JLabel("CampusBot  •  " + LocalTime.now().format(TIME_FMT));
        timeLabel.setForeground(MUTED_TEXT);
        timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        footer.add(matchLabel, BorderLayout.WEST);
        footer.add(timeLabel, BorderLayout.EAST);

        bubble.add(area, BorderLayout.CENTER);
        bubble.add(footer, BorderLayout.SOUTH);

        row.add(bubble, BorderLayout.CENTER);
        appendRow(row);
    }

    private JTextArea createMessageTextArea(String text, Color fg) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(fg);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setMargin(new Insets(0, 0, 0, 0));
        return area;
    }

    private void appendRow(JPanel row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        messagesPanel.add(row);
        messagesPanel.revalidate();
        messagesPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private void showUnansweredLogDialog() {
        JDialog dialog = new JDialog(this, "Logged Unanswered Questions", true);
        dialog.setSize(520, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        List<String> lines = chatbot.getLogger().readAll();
        String content = lines.isEmpty()
            ? "No unanswered questions logged yet.\nTry asking something outside the rules (e.g., 'What is the quantum physics syllabus?')."
            : String.join("\n", lines);

        JTextArea logArea = new JTextArea(content);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel pathLabel = new JLabel("Log file: " + chatbot.getLogger().getLogFile().toAbsolutePath());
        pathLabel.setBorder(new EmptyBorder(8, 10, 0, 10));
        pathLabel.setForeground(MUTED_TEXT);
        pathLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(closeBtn);

        dialog.add(pathLabel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(logArea), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * JPanel that tracks the viewport width so wrapped JTextAreas resize properly
     * without introducing horizontal scrollbars.
     */
    private static class ScrollableChatPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
