/**
 * QRCodeGenerator.java - Desktop QR Code Generator using Java 21, Swing, and ZXing.
 */
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Hashtable;

/**
 * QRCodeGenerator is a standalone desktop application that generates QR codes
 * from user-provided text or URLs and allows saving them as PNG images.
 */
public class QRCodeGenerator extends JFrame {

    private JTextField inputField;
    private JLabel qrPreviewLabel;
    private JButton generateButton;
    private JButton saveButton;
    private JButton clearButton;
    private JLabel statusLabel;

    private BufferedImage currentQrImage;

    private static final int QR_CODE_WIDTH = 500;
    private static final int QR_CODE_HEIGHT = 500;

    private static final Color PRIMARY_BLUE = new Color(33, 150, 243);
    private static final Color PRIMARY_BLUE_DARK = new Color(25, 118, 210);
    private static final Color BG_WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 33, 33);
    private static final Color TEXT_GRAY = new Color(117, 117, 117);
    private static final Color BORDER_GRAY = new Color(224, 224, 224);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font STATUS_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    public QRCodeGenerator() {
        super("QR CODE GENERATOR");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 750);
        setMinimumSize(new Dimension(600, 650));
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BG_WHITE);
        initializeUI();
        setVisible(true);
    }
    private void initializeUI() {
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(BG_WHITE);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        setContentPane(contentPanel);

        // ---- Top: Title ----
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(BG_WHITE);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("QR CODE GENERATOR");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_BLUE);
        titlePanel.add(titleLabel);
        contentPanel.add(titlePanel, BorderLayout.NORTH);

        // ---- Center: Input + Preview ----
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(BG_WHITE);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input section panel
        JPanel inputSection = new JPanel();
        inputSection.setBackground(BG_WHITE);
        inputSection.setLayout(new BoxLayout(inputSection, BoxLayout.Y_AXIS));
        inputSection.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputSection.setMaximumSize(new Dimension(500, 150));

        JLabel inputLabel = new JLabel("Enter text or URL:");
        inputLabel.setFont(LABEL_FONT);
        inputLabel.setForeground(TEXT_DARK);
        inputLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputSection.add(inputLabel);
        inputSection.add(Box.createRigidArea(new Dimension(0, 10)));

        inputField = new JTextField(35);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        inputField.setPreferredSize(new Dimension(450, 40));
        inputField.setMaximumSize(new Dimension(450, 40));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        inputField.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputSection.add(inputField);
        inputSection.add(Box.createRigidArea(new Dimension(0, 15)));

        // Button panel (Generate / Clear)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(BG_WHITE);
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        generateButton = createStyledButton("Generate QR Code", PRIMARY_BLUE);
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGenerate();
            }
        });

        clearButton = createStyledButton("Clear", TEXT_GRAY);
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleClear();
            }
        });

        buttonPanel.add(generateButton);
        buttonPanel.add(clearButton);
        inputSection.add(buttonPanel);

        centerPanel.add(inputSection);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // QR code preview section
        JPanel previewSection = new JPanel();
        previewSection.setBackground(BG_WHITE);
        previewSection.setLayout(new BoxLayout(previewSection, BoxLayout.Y_AXIS));
        previewSection.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel previewLabel = new JLabel("QR Code Preview:");
        previewLabel.setFont(LABEL_FONT);
        previewLabel.setForeground(TEXT_DARK);
        previewLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        previewSection.add(previewLabel);
        previewSection.add(Box.createRigidArea(new Dimension(0, 10)));

        qrPreviewLabel = new JLabel();
        qrPreviewLabel.setPreferredSize(new Dimension(340, 340));
        qrPreviewLabel.setMaximumSize(new Dimension(340, 340));
        qrPreviewLabel.setMinimumSize(new Dimension(340, 340));
        qrPreviewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        qrPreviewLabel.setVerticalAlignment(SwingConstants.CENTER);
        qrPreviewLabel.setBackground(BG_WHITE);
        qrPreviewLabel.setOpaque(true);
        qrPreviewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        qrPreviewLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        qrPreviewLabel.setText("QR code will appear here");
        qrPreviewLabel.setFont(LABEL_FONT);
        qrPreviewLabel.setForeground(TEXT_GRAY);

        previewSection.add(qrPreviewLabel);
        centerPanel.add(previewSection);

        contentPanel.add(centerPanel, BorderLayout.CENTER);

        // ---- Bottom: Save button + Status ----
        JPanel bottomPanel = new JPanel(new BorderLayout(20, 10));
        bottomPanel.setBackground(BG_WHITE);
        bottomPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel saveButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButtonPanel.setBackground(BG_WHITE);

        saveButton = createStyledButton("Save as PNG", PRIMARY_BLUE_DARK);
        saveButton.setEnabled(false);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSave();
            }
        });
        saveButtonPanel.add(saveButton);

        bottomPanel.add(saveButtonPanel, BorderLayout.EAST);

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(TEXT_GRAY);
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Allow pressing Enter in the input field to trigger generation
        inputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGenerate();
            }
        });
    }
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
        button.setMinimumSize(new Dimension(140, 40));
        button.setMaximumSize(new Dimension(140, 40));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darken(color));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private Color darken(Color color) {
        return new Color(
                Math.max(0, color.getRed() - 30),
                Math.max(0, color.getGreen() - 30),
                Math.max(0, color.getBlue() - 30)
        );
    }

    /**
     * Prepares user input for QR code encoding.
     * If the input looks like a website domain without a protocol (e.g., www.google.com,
     * google.com, github.com), prepends https:// so smartphone scanners recognize it
     * as a clickable URL. Normal plain text is returned unchanged.
     * Any input that already contains a protocol:// (http://, https://, ftp://, etc.)
     * is preserved exactly as-is.
     */
    private String prepareDataForEncoding(String input) {
        // Already has a protocol (http://, https://, ftp://, etc.) — leave as-is
        if (input.contains("://")) {
            return input;
        }

        String trimmed = input.trim();

        // Heuristic: looks like a domain/URL if it starts with www. or contains a known TLD
        // and does not contain spaces (normal text like "Hello World" should stay unchanged)
        boolean looksLikeDomain = trimmed.startsWith("www.")
                || trimmed.matches(".*\\.(com|org|net|edu|gov|io|dev|co|uk|us|ca|au|in|xyz|app|site|online|me|tv|cc|info|biz|name|pro|mobi|club|shop|store|blog|web|digital|tech|studio|design|art|photo|news|media|center|global|today|life|plus|direct|group|solutions|services|systems|network|international|company|enterprises|limited|ltd|corp|inc|llc|holdings|partners|associates|consulting|agency|ventures|capital|finance|fund|investments|trading|exchange|market|marketing|media|press|pub|reviews|works|zone|world|global|solutions|services|technologies|technology|software|hardware|electronics|gadgets|tools|plus|hub|connect|link|live|now|today|site|online|website|web)")
                || (trimmed.contains(".") && !trimmed.contains(" ") && trimmed.length() > 3);

        if (looksLikeDomain) {
            return "https://" + trimmed;
        }

        return input;
    }

    private void handleGenerate() {
        String input = inputField.getText().trim();

        if (input.isEmpty()) {
            showError("Please enter some text or a URL before generating a QR code.");
            inputField.requestFocusInWindow();
            return;
        }

        try {
            BufferedImage qrImage = generateQRCode(prepareDataForEncoding(input));
            currentQrImage = qrImage;

            // Scale QR image down to fit inside the preview label's usable area
            // while preserving aspect ratio. The label is 340x340 with a 1px line
            // border and 10px empty border on all sides, leaving ~318x318 px for
            // the image content. Scaling prevents clipping of finder patterns.
            int labelInnerSize = 340 - 2 * (1 + 10);
            Image scaledImage = qrImage.getScaledInstance(
                    labelInnerSize, labelInnerSize, Image.SCALE_DEFAULT
            );
            ImageIcon icon = new ImageIcon(scaledImage);

            qrPreviewLabel.setIcon(icon);
            qrPreviewLabel.setText("");

            saveButton.setEnabled(true);
            setStatus("QR code generated successfully.", true);
        } catch (WriterException | IOException ex) {
            showError("Failed to generate QR code: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private BufferedImage generateQRCode(String text)
            throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION,
                com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 4);

        BitMatrix bitMatrix = qrCodeWriter.encode(
                text, BarcodeFormat.QR_CODE, QR_CODE_WIDTH, QR_CODE_HEIGHT, hints
        );

        // Convert BitMatrix to BufferedImage — each module bit maps to one
        // crisp black-or-white pixel with no anti-aliasing.
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return qrImage;
    }
    private void handleClear() {
        inputField.setText("");
        qrPreviewLabel.setIcon(null);
        qrPreviewLabel.setText("QR code will appear here");
        currentQrImage = null;
        saveButton.setEnabled(false);
        setStatus("Cleared. Ready for new input.", true);
        inputField.requestFocusInWindow();
    }

    private void handleSave() {
        if (currentQrImage == null) {
            showError("No QR code to save. Please generate one first.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save QR Code as PNG");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "PNG Images (*.png)", "png"));
        fileChooser.setSelectedFile(new File("qrcode.png"));

        int userChoice = fileChooser.showSaveDialog(this);
        if (userChoice == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            String filePath = selectedFile.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".png")) {
                filePath += ".png";
                selectedFile = new File(filePath);
            }

            try {
                ImageIO.write(currentQrImage, "PNG", selectedFile);
                setStatus("QR code saved successfully to: " + selectedFile.getName(), true);
                showSuccess("QR code saved successfully!\nFile: " + selectedFile.getAbsolutePath());
            } catch (IOException ex) {
                showError("Failed to save QR code: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
        setStatus(message, false);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void setStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? new Color(46, 125, 50) : new Color(198, 40, 40));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new QRCodeGenerator();
            }
        });
    }
}
