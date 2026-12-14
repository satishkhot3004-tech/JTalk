import java.net.*;
import java.io.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

class Server {

    ServerSocket server;
    Socket socket;

    BufferedReader br;
    PrintWriter out;

    // GUI Components
    JFrame frame;

    JPanel mainPanel;
    JPanel headerPanel;
    JPanel messagePanel;
    JPanel bottomPanel;

    JTextArea messageArea;
    JTextField messageInput;

    JButton sendButton;
    JButton exitButton;

    JLabel statusLabel;

    // Constructor
    public Server() {

        createGUI();

        // Start server connection in background
        new Thread(() -> startServer()).start();
    }

    // ================= CREATE GUI =================

    public void createGUI() {

        frame = new JFrame("Server Chat Application");

        frame.setSize(650, 700);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Main Panel
        mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(new Color(240, 244, 248));

        // ================= HEADER =================

        headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(new Color(30, 41, 59));

        headerPanel.setBorder(
            new EmptyBorder(18, 22, 18, 22)
        );

        JLabel heading = new JLabel("SERVER CHAT");

        heading.setForeground(Color.WHITE);

        heading.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        statusLabel = new JLabel("● Starting Server...");

        statusLabel.setForeground(Color.YELLOW);

        statusLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        JPanel headingPanel = new JPanel(new GridLayout(2, 1));

        headingPanel.setOpaque(false);

        headingPanel.add(heading);
        headingPanel.add(statusLabel);

        // Exit Button
        exitButton = new JButton("Exit");

        exitButton.setBackground(new Color(239, 68, 68));

        exitButton.setForeground(Color.WHITE);

        exitButton.setFocusPainted(false);

        exitButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        exitButton.setBorder(
            new EmptyBorder(9, 18, 9, 18)
        );

        exitButton.addActionListener(
            e -> closeConnection()
        );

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
            new LineBorder(
                new Color(220, 226, 235),
                1,
                true
            )
        );

        messagePanel.add(
            scrollPane,
            BorderLayout.CENTER
        );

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
                new LineBorder(
                    new Color(203, 213, 225),
                    1,
                    true
                ),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        messageInput.setToolTipText(
            "Type your message here..."
        );

        // Send Button
        sendButton = new JButton("SEND ➤");

        sendButton.setBackground(
            new Color(16, 185, 129)
        );

        sendButton.setForeground(Color.WHITE);

        sendButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        sendButton.setFocusPainted(false);

        sendButton.setBorder(
            new EmptyBorder(12, 20, 12, 20)
        );

        sendButton.setEnabled(false);

        sendButton.addActionListener(
            e -> sendMessage()
        );

        // Enter Key
        messageInput.addActionListener(
            e -> sendMessage()
        );

        messageInput.setEnabled(false);

        bottomPanel.add(
            messageInput,
            BorderLayout.CENTER
        );

        bottomPanel.add(
            sendButton,
            BorderLayout.EAST
        );

        // ================= ADD COMPONENTS =================

        mainPanel.add(
            headerPanel,
            BorderLayout.NORTH
        );

        mainPanel.add(
            messagePanel,
            BorderLayout.CENTER
        );

        mainPanel.add(
            bottomPanel,
            BorderLayout.SOUTH
        );

        frame.add(mainPanel);

        // Window Closing
        frame.addWindowListener(new WindowAdapter() {

            public void windowClosing(WindowEvent e) {

                closeConnection();

            }
        });

        frame.setVisible(true);
    }

    // ================= START SERVER =================

    public void startServer() {

        try {

            server = new ServerSocket(7777);

            appendMessage(
                "SYSTEM",
                "Server started successfully on port 7777."
            );

            appendMessage(
                "SYSTEM",
                "Waiting for client connection..."
            );

            socket = server.accept();

            br = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream()
                )
            );

            out = new PrintWriter(
                socket.getOutputStream(),
                true
            );

            SwingUtilities.invokeLater(() -> {

                statusLabel.setText("● Client Connected");

                statusLabel.setForeground(
                    new Color(74, 222, 128)
                );

                messageInput.setEnabled(true);

                sendButton.setEnabled(true);

            });

            appendMessage(
                "SYSTEM",
                "Client connected successfully!"
            );

            // Start reading messages
            startReading();

        } catch (Exception e) {

            appendMessage(
                "SYSTEM",
                "Server connection error: " + e.getMessage()
            );

            updateDisconnectedStatus();
        }
    }

    // ================= READ MESSAGES =================

    public void startReading() {

        Runnable r1 = () -> {

            try {

                while (
                    socket != null &&
                    !socket.isClosed()
                ) {

                    String msg = br.readLine();

                    if (msg == null) {

                        appendMessage(
                            "SYSTEM",
                            "Client disconnected."
                        );

                        break;
                    }

                    if (msg.equalsIgnoreCase("exit")) {

                        appendMessage(
                            "SYSTEM",
                            "Client terminated the chat."
                        );

                        break;
                    }

                    // Display client message
                    appendMessage(
                        "CLIENT",
                        msg
                    );
                }

            } catch (Exception e) {

                appendMessage(
                    "SYSTEM",
                    "Connection closed."
                );

            } finally {

                updateDisconnectedStatus();

                closeSocket();
            }
        };

        new Thread(r1).start();
    }

    // ================= SEND MESSAGE =================

    public void sendMessage() {

        String content = messageInput.getText().trim();

        if (content.isEmpty()) {
            return;
        }

        if (
            out == null ||
            socket == null ||
            socket.isClosed()
        ) {

            appendMessage(
                "SYSTEM",
                "Client is not connected."
            );

            return;
        }

        // Send message to client
        out.println(content);

        // Display own message
        appendMessage(
            "YOU",
            content
        );

        messageInput.setText("");

        // Exit condition
        if (content.equalsIgnoreCase("exit")) {

            appendMessage(
                "SYSTEM",
                "Server terminated the chat."
            );

            closeConnection();
        }
    }

    // ================= DISPLAY MESSAGES =================

    public void appendMessage(
        String sender,
        String message
    ) {

        SwingUtilities.invokeLater(() -> {

            String formattedMessage;

            if (sender.equals("YOU")) {

                formattedMessage =
                    "\n  YOU  ➤  " + message + "\n";

            } else if (sender.equals("CLIENT")) {

                formattedMessage =
                    "\n  CLIENT  ➤  " + message + "\n";

            } else {

                formattedMessage =
                    "\n  [" + sender + "]  " + message + "\n";
            }

            messageArea.append(formattedMessage);

            // Auto Scroll
            messageArea.setCaretPosition(
                messageArea.getDocument().getLength()
            );

        });
    }

    // ================= CONNECTION STATUS =================

    public void updateDisconnectedStatus() {

        SwingUtilities.invokeLater(() -> {

            statusLabel.setText("● Disconnected");

            statusLabel.setForeground(Color.RED);

            messageInput.setEnabled(false);

            sendButton.setEnabled(false);

        });
    }

    // ================= CLOSE SOCKET =================

    public void closeSocket() {

        try {

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ================= CLOSE CONNECTION =================

    public void closeConnection() {

        try {

            if (
                out != null &&
                socket != null &&
                !socket.isClosed()
            ) {

                out.println("exit");
            }

            closeSocket();

            if (server != null && !server.isClosed()) {
                server.close();
            }

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            frame.dispose();

        }
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new Server();

        });
    }
}




