import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatbotApplicationV2 extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private ChatbotEngine chatbot;
    private JLabel statusLabel;

    public ChatbotApplicationV2() {
        chatbot = new ChatbotEngine();
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("AI Chatbot - Intelligent Assistant (FIXED VERSION)");
        setSize(900, 700);
        setMinimumSize(new Dimension(800, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use BorderLayout for main container
        Container container = getContentPane();
        container.setLayout(new BorderLayout());

        // Header panel at TOP
        JPanel headerPanel = createHeaderPanel();
        container.add(headerPanel, BorderLayout.NORTH);

        // Chat area in CENTER
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(Color.WHITE);
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        container.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with input at SOUTH
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Input panel
        JPanel inputPanel = createInputPanel();
        bottomPanel.add(inputPanel, BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel("Ready - Type your message in the box above!");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusLabel.setBackground(new Color(240, 240, 240));
        statusLabel.setOpaque(true);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        container.add(bottomPanel, BorderLayout.SOUTH);

        // Welcome message
        appendMessage("Bot", "Hello! I'm your AI Assistant. Type your message in the box at the bottom and press Enter or click Send!", true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(66, 133, 244));
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("AI Chatbot Assistant");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Powered by NLP & Machine Learning");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(230, 230, 230));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    private JPanel createInputPanel() {
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, Color.LIGHT_GRAY),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Create a very visible input field
        inputField = new JTextField("Type your message here and press Enter...");
        inputField.setFont(new Font("Arial", Font.PLAIN, 16));
        inputField.setForeground(Color.GRAY);
        inputField.setPreferredSize(new Dimension(0, 45));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(66, 133, 244), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));

        // Focus listener for placeholder
        inputField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (inputField.getText().equals("Type your message here and press Enter...")) {
                    inputField.setText("");
                    inputField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (inputField.getText().trim().isEmpty()) {
                    inputField.setText("Type your message here and press Enter...");
                    inputField.setForeground(Color.GRAY);
                }
            }
        });

        // Send button - VERY visible
        sendButton = new JButton("SEND ➤");
        sendButton.setFont(new Font("Arial", Font.BOLD, 16));
        sendButton.setBackground(new Color(66, 133, 244));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setPreferredSize(new Dimension(120, 45));
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendButton.setBorder(BorderFactory.createEmptyBorder());

        // Hover effect
        sendButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sendButton.setBackground(new Color(51, 103, 214));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sendButton.setBackground(new Color(66, 133, 244));
            }
        });

        // Action listeners
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        return inputPanel;
    }

    private void sendMessage() {
        String userInput = inputField.getText().trim();

        // Ignore if empty or placeholder
        if (userInput.isEmpty() || userInput.equals("Type your message here and press Enter...")) {
            JOptionPane.showMessageDialog(this, 
                "Please type a message first!", 
                "No Message", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Display user message
        appendMessage("You", userInput, false);
        inputField.setText("");
        inputField.setForeground(Color.BLACK);
        statusLabel.setText("Bot is thinking...");

        // Process in background
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return chatbot.processInput(userInput);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    appendMessage("Bot", response, true);
                    statusLabel.setText("Ready - Type your next message!");
                } catch (Exception e) {
                    appendMessage("Bot", "Sorry, I encountered an error processing your request.", true);
                    statusLabel.setText("Error occurred");
                }
            }
        };
        worker.execute();
    }

    private void appendMessage(String sender, String message, boolean isBot) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String timestamp = LocalDateTime.now().format(formatter);

        String prefix = isBot ? "🤖 " : "👤 ";
        chatArea.append(prefix + sender + " [" + timestamp + "]\n");
        chatArea.append(message + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            ChatbotApplicationV2 app = new ChatbotApplicationV2();
            app.setVisible(true);
        });
    }
}
