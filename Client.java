import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Client {

    Socket socket;
    BufferedReader br;
    PrintWriter out;

    // GUI Components
    JFrame frame;
    JPanel mainPanel;
    JPanel headerPanel;
    JPanel bottomPanel;
    JPanel messagePanel;

    JTextArea messageArea;
    JTextField messageInput;

    JButton sendButton;
    JButton exitButton;

    JLabel statusLabel;

    // Constructor
    public Client() {

        // Create GUI first
        createGUI();

        // Connect to server in background
        new Thread(() -> connectToServer()).start();
    }

    // Create GUI
    public void createGUI() {

        frame = new JFrame("Client Chat Application");

        frame.setSize(650, 700);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Main background
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 244, 248));

        // ================= HEADER =================

        headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(new Color(30, 41, 59));
        headerPanel.setBorder(
            new EmptyBorder(18, 22, 18, 22)
        );

        JLabel heading = new JLabel("CLIENT CHAT");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 23));

        statusLabel = new JLabel("● Connecting...");
        statusLabel.setForeground(Color.YELLOW);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1));
        headingPanel.setOpaque(false);

        headingPanel.add(heading);
        headingPanel.add(statusLabel);

        exitButton = new JButton("Exit");

        exitButton.setBackground(new Color(239, 68, 68));
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setFont(new Font("Arial", Font.BOLD, 13));
        exitButton.setBorder(
            new EmptyBorder(9, 18, 9, 18)
        );

        exitButton.addActionListener(e -> closeConnection());

        headerPanel.add(headingPanel, BorderLayout.WEST);
        headerPanel.add(exitButton, BorderLayout.EAST);

        // ================= MESSAGE AREA =================

        messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(new Color(240, 244, 248));
        messagePanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        messageArea = new JTextArea();

        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        messageArea.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        messageArea.setForeground(new Color(30, 41, 59));
        messageArea.setBackground(Color.WHITE);

        messageArea.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        JScrollPane scrollPane = new JScrollPane(messageArea);

        scrollPane.setBorder(
            new LineBorder(new Color(220, 226, 235), 1, true)
        );

        messagePanel.add(scrollPane, BorderLayout.CENTER);

        // ================= MESSAGE INPUT =================

        bottomPanel = new JPanel(new BorderLayout(12, 0));

        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(
            new EmptyBorder(18, 20, 18, 20)
        );

        messageInput = new JTextField();

        messageInput.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        messageInput.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        messageInput.setToolTipText("Type your message here...");

        sendButton = new JButton("SEND ➤");

        sendButton.setBackground(new Color(16, 185, 129));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        sendButton.setFocusPainted(false);

        sendButton.setBorder(
            new EmptyBorder(12, 20, 12, 20)
        );

        sendButton.addActionListener(e -> sendMessage());

        // Press Enter to send
        messageInput.addActionListener(e -> sendMessage());

        bottomPanel.add(messageInput, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        // ================= ADD COMPONENTS =================

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(messagePanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);

        // Handle window close
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                closeConnection();
            }
        });

        frame.setVisible(true);
    }

    // Connect to server
    public void connectToServer() {

        try {

            appendMessage("SYSTEM", "Connecting to server...");

            socket = new Socket("127.0.0.1", 7777);

            br = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            out = new PrintWriter(
                socket.getOutputStream(), true
            );

            SwingUtilities.invokeLater(() -> {
                statusLabel.setText("● Connected");
                statusLabel.setForeground(
                    new Color(74, 222, 128)
                );

                sendButton.setEnabled(true);
                messageInput.setEnabled(true);

                appendMessage("SYSTEM", "Connected to server successfully!");
            });

            // Start reading messages
            startReading();

        } catch (Exception e) {

            SwingUtilities.invokeLater(() -> {
                statusLabel.setText("● Disconnected");
                statusLabel.setForeground(Color.RED);

                sendButton.setEnabled(false);
                messageInput.setEnabled(false);

                appendMessage("SYSTEM", "Unable to connect to server!");
            });
        }
    }

    // Read messages from server
    public void startReading() {

        Runnable r1 = () -> {

            try {

                while (!socket.isClosed()) {

                    String msg = br.readLine();

                    if (msg == null) {
                        break;
                    }

                    if (msg.equalsIgnoreCase("exit")) {
                        appendMessage("SYSTEM", "Server terminated the chat.");
                        break;
                    }

                    // Display received message
                    appendMessage("SERVER", msg);
                }

            } catch (Exception e) {

                appendMessage("SYSTEM", "Connection closed.");

            } finally {

                updateDisconnectedStatus();
                closeSocket();
            }
        };

        new Thread(r1).start();
    }

    // Send messages to server
    public void sendMessage() {

        String content = messageInput.getText().trim();

        if (content.isEmpty()) {
            return;
        }

        if (out == null || socket == null || socket.isClosed()) {
            appendMessage("SYSTEM", "Not connected to server.");
            return;
        }

        // Send message
        out.println(content);

        // Display own message
        appendMessage("YOU", content);

        messageInput.setText("");

        // Check exit
        if (content.equalsIgnoreCase("exit")) {

            appendMessage("SYSTEM", "You left the chat.");

            closeConnection();
        }
    }

    // Display messages
    public void appendMessage(String sender, String message) {

        SwingUtilities.invokeLater(() -> {

            String formattedMessage;

            if (sender.equals("YOU")) {

                formattedMessage = "\n  YOU  ➤  " + message + "\n";

            } else if (sender.equals("SERVER")) {

                formattedMessage = "\n  SERVER  ➤  " + message + "\n";

            } else {

                formattedMessage = "\n  [" + sender + "]  " + message + "\n";
            }

            messageArea.append(formattedMessage);

            // Automatically scroll to latest message
            messageArea.setCaretPosition(
                messageArea.getDocument().getLength()
            );
        });
    }

    // Update disconnected status
    public void updateDisconnectedStatus() {

        SwingUtilities.invokeLater(() -> {

            statusLabel.setText("● Disconnected");
            statusLabel.setForeground(Color.RED);

            sendButton.setEnabled(false);
            messageInput.setEnabled(false);
        });
    }

    // Close socket
    public void closeSocket() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Close connection
    public void closeConnection() {

        try {

            if (out != null && socket != null && !socket.isClosed()) {
                out.println("exit");
            }

            closeSocket();

        } catch (Exception e) {
            e.printStackTrace();

        } finally {

            frame.dispose();
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Client();
        });
    }
}

