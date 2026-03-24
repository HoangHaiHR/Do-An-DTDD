import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class mayChu extends JFrame {
    private static Set<PrintWriter> clientWriters = new HashSet<>();
    private JTextArea messageArea = new JTextArea(16, 40);
    private JTextField textField = new JTextField(40);
    private JLabel onlineStatusLabel = new JLabel("Người dùng online: 0");
    private ServerSocket listener;

    public mayChu() {
        super("Máy chủ (Admin)");
        
        messageArea.setEditable(false);
        messageArea.setBackground(new Color(230, 240, 255));
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.add(new JLabel("HỆ THỐNG MÁY CHỦ - ADMIN", SwingConstants.CENTER), BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(textField, BorderLayout.CENTER);
        JButton sendBtn = new JButton("Gửi");
        bottomPanel.add(sendBtn, BorderLayout.EAST);
        bottomPanel.add(onlineStatusLabel, BorderLayout.SOUTH);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);

        // Xử lý gửi tin nhắn từ Admin
        ActionListener adminSend = e -> {
            String msg = textField.getText();
            if (!msg.isEmpty()) {
                broadcast("ADMIN: " + msg);
                messageArea.append("Bạn: " + msg + "\n");
                textField.setText("");
            }
        };
        textField.addActionListener(adminSend);
        sendBtn.addActionListener(adminSend);

        // Xử lý khi Admin tắt máy chủ
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                broadcast("SERVER_SHUTDOWN"); // Thông báo tắt máy
                System.exit(0);
            }
        });
    }

    public void startServer() {
        new Thread(() -> {
            try {
                listener = new ServerSocket(8888);
                messageArea.append("Hệ thống: Máy chủ đã khởi động\n");
                while (true) {
                    new Handler(listener.accept()).start();
                }
            } catch (Exception e) {
                messageArea.append("Lỗi: " + e.getMessage());
            }
        }).start();
    }

    private void broadcast(String message) {
        synchronized (clientWriters) {
            for (PrintWriter writer : clientWriters) {
                writer.println(message);
            }
        }
        if (message.startsWith("UPDATE_COUNT")) return;
    }

    private void updateOnlineCount() {
        int count = clientWriters.size();
        onlineStatusLabel.setText("Người dùng online: " + count);
        broadcast("UPDATE_COUNT:" + count);
    }

    private class Handler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public Handler(Socket socket) { this.socket = socket; }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                synchronized (clientWriters) { clientWriters.add(out); }
                updateOnlineCount();

                String message;
                while ((message = in.readLine()) != null) {
                    messageArea.append(message + "\n");
                    broadcast(message);
                }
            } catch (IOException e) {
            } finally {
                if (out != null) {
                    synchronized (clientWriters) { clientWriters.remove(out); }
                    updateOnlineCount();
                }
            }
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("com.sun.java.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception e) {}
        mayChu server = new mayChu();
        server.setVisible(true);
        server.startServer();
    }
}