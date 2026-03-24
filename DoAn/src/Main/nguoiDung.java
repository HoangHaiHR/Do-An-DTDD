import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class nguoiDung {
    private String serverAddress;
    private String clientName;
    private BufferedReader in;
    private PrintWriter out;
    private Socket socket;
    
    private JFrame frame = new JFrame("Chat Client");
    private JTextField textField = new JTextField(40);
    private JTextArea messageArea = new JTextArea(16, 40);
    private JLabel onlineStatusLabel = new JLabel("Đang online: 0");

    public nguoiDung() {
        // Giao diện
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(textField, BorderLayout.CENTER);
        JButton sendBtn = new JButton("Gửi");
        bottomPanel.add(sendBtn, BorderLayout.EAST);
        bottomPanel.add(onlineStatusLabel, BorderLayout.SOUTH);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        frame.add(mainPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);

        textField.addActionListener(e -> sendMessage());
        sendBtn.addActionListener(e -> sendMessage());
    }

    private void requestConnection() {
        // Nhập địa chỉ IP
        serverAddress = JOptionPane.showInputDialog(frame, "Nhập địa chỉ IP máy chủ (ví dụ: localhost hoặc 127.0.0.1):", "Kết nối", JOptionPane.QUESTION_MESSAGE);
        if (serverAddress == null || serverAddress.isEmpty()) System.exit(0);

        // Nhập tên
        clientName = JOptionPane.showInputDialog(frame, "Nhập tên của bạn:", "Danh tính", JOptionPane.QUESTION_MESSAGE);
        if (clientName == null || clientName.isEmpty()) clientName = "User_" + (int)(Math.random()*100);
        
        frame.setTitle("Phòng Chat - " + clientName);
    }

    private void sendMessage() {
        if (!textField.getText().isEmpty()) {
            out.println(clientName + ": " + textField.getText());
            textField.setText("");
        }
    }

    public void run() {
        try {
            socket = new Socket(serverAddress, 8888);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            JOptionPane.showMessageDialog(frame, "Tham gia phòng chat thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            frame.setVisible(true);

            while (true) {
                String line = in.readLine();
                if (line == null) break;

                if (line.equals("SERVER_SHUTDOWN")) {
                    JOptionPane.showMessageDialog(frame, "Máy chủ đã tắt. Ứng dụng sẽ đóng!", "Cảnh báo", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                } else if (line.startsWith("UPDATE_COUNT:")) {
                    onlineStatusLabel.setText("Đang online: " + line.substring(13));
                } else {
                    messageArea.append(line + "\n");
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Máy chủ không tồn tại hoặc không thể kết nối!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("com.sun.java.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception e) {}
        nguoiDung client = new nguoiDung();
        client.requestConnection();
        client.run();
    }
}