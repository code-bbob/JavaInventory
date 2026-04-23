package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Delete Product Dialog Window
 * Provides a dedicated popup window for deleting products
 */
public class DeleteProductDialog extends JDialog {
    private JLabel messageLabel;
    private boolean confirmed = false;

    public DeleteProductDialog(Frame parent, String productName, int productId) {
        super(parent, "Delete Product", true);
        initializeUI(productName, productId);
    }

    private void initializeUI(String productName, int productId) {
        setSize(400, 200);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Warning Icon and Message
        JPanel messagePanel = new JPanel(new BorderLayout(10, 0));
        JLabel iconLabel = new JLabel("⚠");
        iconLabel.setFont(new Font("Arial", Font.BOLD, 40));
        iconLabel.setForeground(new Color(255, 152, 0));

        messageLabel = new JLabel("<html>Are you sure you want to delete:<br><b>" + productName + "</b> (ID: " + productId + ")?<br><br>This action cannot be undone.</html>");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        messagePanel.add(iconLabel, BorderLayout.WEST);
        messagePanel.add(messageLabel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton deleteButton = new JButton("Delete");
        JButton cancelButton = new JButton("Cancel");

        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setPreferredSize(new Dimension(100, 35));
        deleteButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        cancelButton.setBackground(new Color(76, 175, 80));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(messagePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(mainPanel);
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
