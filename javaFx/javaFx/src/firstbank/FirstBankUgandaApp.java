package firstbank;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

public class FirstBankUgandaApp extends JFrame {
    private static final Color BANK_GREEN = new Color(0, 88, 55);
    private static final Color BANK_GOLD = new Color(235, 180, 32);
    private static final Color PAGE_BACKGROUND = new Color(244, 247, 245);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color FIELD_BORDER = new Color(192, 205, 198);
    private static final Color ERROR_RED = new Color(176, 0, 32);
    private static final Color TEXT_DARK = new Color(33, 43, 39);

    private final JTextField firstNameField = new JTextField(18);
    private final JTextField lastNameField = new JTextField(18);
    private final JTextField nationalIdField = new JTextField(18);
    private final JTextField secondNationalIdField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField confirmEmailField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JPasswordField pinField = new JPasswordField(18);
    private final JPasswordField confirmPinField = new JPasswordField(18);
    private final JTextField depositField = new JTextField(18);

    private final JComboBox<Integer> yearCombo = new JComboBox<>();
    private final JComboBox<Month> monthCombo = new JComboBox<>(Month.values());
    private final JComboBox<Integer> dayCombo = new JComboBox<>();
    private final JComboBox<String> accountTypeCombo = new JComboBox<>(
            new String[]{"", "Savings", "Current", "Fixed Deposit", "Student", "Joint"});
    private final JComboBox<String> branchCombo = new JComboBox<>(
            new String[]{"", "Kampala", "Gulu", "Mbarara", "Jinja", "Mbale"});

    private final JTextArea summaryArea = new JTextArea(6, 70);
    private final Map<String, JLabel> errorLabels = new LinkedHashMap<>();
    private final ApplicationValidator validator = new ApplicationValidator();
    private final AccountRepository repository = new AccessAccountRepository(Paths.get("FirstBankUganda.accdb"));

    public FirstBankUgandaApp() {
        super("First Bank Uganda - New Account Opening Form");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 760));
        getContentPane().setBackground(PAGE_BACKGROUND);
        setLayout(new BorderLayout(18, 18));

        add(headerPanel(), BorderLayout.NORTH);
        add(formPanel(), BorderLayout.CENTER);
        add(summaryPanel(), BorderLayout.SOUTH);

        styleInputs();
        populateYears();
        updateDays();
        updateJointFieldState();

        yearCombo.addActionListener(event -> updateDays());
        monthCombo.addActionListener(event -> updateDays());
        accountTypeCombo.addActionListener(event -> updateJointFieldState());

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel headerPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 4));
        panel.setBackground(BANK_GREEN);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JLabel title = new JLabel("First Bank Uganda");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        JLabel subtitle = new JLabel("New Bank Account Opening Application");
        subtitle.setForeground(new Color(224, 238, 231));
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 15f));

        JLabel badge = new JLabel("CLIENT ONBOARDING");
        badge.setOpaque(true);
        badge.setBackground(BANK_GOLD);
        badge.setForeground(TEXT_DARK);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 12f));
        badge.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JPanel textPanel = new JPanel(new BorderLayout(0, 3));
        textPanel.setOpaque(false);
        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(subtitle, BorderLayout.SOUTH);

        panel.add(textPanel, BorderLayout.WEST);
        panel.add(badge, BorderLayout.EAST);
        return panel;
    }

    private JPanel formPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(cardBorder());

        int row = 0;
        addSection(card, row++, "Personal Details");
        addField(card, row++, "First Name", firstNameField, "firstName");
        addField(card, row++, "Last Name", lastNameField, "lastName");
        addField(card, row++, "National ID (NIN)", nationalIdField, "nationalId");
        addField(card, row++, "Second NIN (Joint only)", secondNationalIdField, "secondNationalId");
        addDateRow(card, row++);

        addSection(card, row++, "Contact and Security");
        addField(card, row++, "Email", emailField, "email");
        addField(card, row++, "Confirm Email", confirmEmailField, "confirmEmail");
        addField(card, row++, "Phone Number", phoneField, "phoneNumber");
        addField(card, row++, "PIN", pinField, "pin");
        addField(card, row++, "Confirm PIN", confirmPinField, "confirmPin");

        addSection(card, row++, "Account Setup");
        addCombo(card, row++, "Account Type", accountTypeCombo, "accountType");
        addCombo(card, row++, "Branch", branchCombo, "branch");
        addField(card, row++, "Opening Deposit (UGX)", depositField, "openingDeposit");
        addButtons(card, row);

        // Add scroll pane with scroll buttons
        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(new LineBorder(FIELD_BORDER));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Create scroll button panel
        JPanel scrollButtonPanel = new JPanel();
        scrollButtonPanel.setOpaque(false);
        scrollButtonPanel.setLayout(new GridBagLayout());

        JButton scrollUpButton = createScrollButton("↑ Scroll Up");
        JButton scrollDownButton = createScrollButton("↓ Scroll Down");

        scrollUpButton.addActionListener(e -> {
            JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
            int scrollAmount = verticalBar.getUnitIncrement(-1) * 5;
            verticalBar.setValue(Math.max(0, verticalBar.getValue() - scrollAmount));
        });

        scrollDownButton.addActionListener(e -> {
            JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
            int scrollAmount = verticalBar.getUnitIncrement(1) * 5;
            int maxValue = verticalBar.getMaximum() - verticalBar.getVisibleAmount();
            verticalBar.setValue(Math.min(maxValue, verticalBar.getValue() + scrollAmount));
        });

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 0, 8);
        scrollButtonPanel.add(scrollUpButton, constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 0, 0, 0);
        scrollButtonPanel.add(scrollDownButton, constraints);

        outer.add(scrollPane, BorderLayout.CENTER);
        outer.add(scrollButtonPanel, BorderLayout.SOUTH);
        return outer;
    }

    private JPanel summaryPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(cardBorder());

        JLabel label = new JLabel("Account Summary is Below:");
        label.setForeground(TEXT_DARK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        summaryArea.setBackground(new Color(250, 252, 251));
        summaryArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane summaryScrollPane = new JScrollPane(summaryArea);
        summaryScrollPane.setBorder(new LineBorder(FIELD_BORDER));

        card.add(label, BorderLayout.NORTH);
        card.add(summaryScrollPane, BorderLayout.CENTER);
        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private CompoundBorder cardBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(new Color(218, 226, 222)),
                new EmptyBorder(18, 20, 18, 20));
    }

    private void addSection(JPanel panel, int row, String title) {
        JLabel label = new JLabel(title);
        label.setForeground(BANK_GREEN);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 3;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(row == 0 ? 0 : 14, 4, 6, 4);
        panel.add(label, constraints);
    }

    private void addField(JPanel panel, int row, String labelText, JTextField field, String errorKey) {
        addLabel(panel, row, labelText);
        addComponent(panel, row, field);
        addError(panel, row, errorKey);
    }

    private void addCombo(JPanel panel, int row, String labelText, JComboBox<String> combo, String errorKey) {
        addLabel(panel, row, labelText);
        addComponent(panel, row, combo);
        addError(panel, row, errorKey);
    }

    private void addDateRow(JPanel panel, int row) {
        addLabel(panel, row, "Date of Birth");

        JPanel datePanel = new JPanel(new GridBagLayout());
        datePanel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 0, 8);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridx = 0;
        constraints.weightx = 1;
        datePanel.add(yearCombo, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        datePanel.add(monthCombo, constraints);
        constraints.gridx = 2;
        constraints.weightx = 0.5;
        datePanel.add(dayCombo, constraints);

        addComponent(panel, row, datePanel);
        addError(panel, row, "dob");
    }

    private void addButtons(JPanel panel, int row) {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        JButton submit = primaryButton("Submit");
        JButton reset = secondaryButton("Reset");
        submit.addActionListener(event -> submitForm());
        reset.addActionListener(event -> resetForm());

        buttonPanel.add(submit);
        buttonPanel.add(reset);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(14, 4, 0, 4);
        panel.add(buttonPanel, constraints);
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BANK_GREEN);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 22, 9, 22));
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(230, 236, 233));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 22, 9, 22));
        return button;
    }

    private JButton createScrollButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BANK_GREEN);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(6, 12, 6, 12));
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setPreferredSize(new Dimension(120, 32));
        return button;
    }

    private void addLabel(JPanel panel, int row, String text) {
        JLabel label = new JLabel(text + ":");
        label.setForeground(TEXT_DARK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.EAST;
        constraints.insets = new Insets(5, 4, 5, 10);
        panel.add(label, constraints);
    }

    private void addComponent(JPanel panel, int row, Component component) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(5, 4, 5, 4);
        panel.add(component, constraints);
    }

    private void addError(JPanel panel, int row, String key) {
        JLabel error = new JLabel(" ");
        error.setForeground(ERROR_RED);
        error.setFont(error.getFont().deriveFont(11f));
        errorLabels.put(key, error);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 2;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(5, 10, 5, 4);
        panel.add(error, constraints);
    }

    private void styleInputs() {
        Component[] inputs = {
                firstNameField, lastNameField, nationalIdField, secondNationalIdField,
                emailField, confirmEmailField, phoneField, pinField, confirmPinField,
                depositField, yearCombo, monthCombo, dayCombo, accountTypeCombo, branchCombo
        };
        for (Component input : inputs) {
            input.setFont(input.getFont().deriveFont(13f));
            input.setPreferredSize(new Dimension(220, 32));
            if (input instanceof JTextField textField) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(FIELD_BORDER),
                        new EmptyBorder(6, 8, 6, 8)));
            }
        }
    }

    private void populateYears() {
        int currentYear = Year.now().getValue();
        for (int year = currentYear - 75; year <= currentYear - 18; year++) {
            yearCombo.addItem(year);
        }
        yearCombo.setSelectedItem(currentYear - 18);
    }

    private void updateDays() {
        Integer selectedDay = (Integer) dayCombo.getSelectedItem();
        Integer selectedYear = (Integer) yearCombo.getSelectedItem();
        Month selectedMonth = (Month) monthCombo.getSelectedItem();
        if (selectedYear == null || selectedMonth == null) {
            return;
        }

        int days = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth();
        dayCombo.removeAllItems();
        for (int day = 1; day <= days; day++) {
            dayCombo.addItem(day);
        }
        if (selectedDay != null && selectedDay <= days) {
            dayCombo.setSelectedItem(selectedDay);
        } else {
            dayCombo.setSelectedItem(1);
        }
    }

    private void updateJointFieldState() {
        boolean joint = "Joint".equals(accountTypeCombo.getSelectedItem());
        secondNationalIdField.setEnabled(joint);
        secondNationalIdField.setBackground(joint ? Color.WHITE : new Color(237, 241, 239));
        if (!joint) {
            secondNationalIdField.setText("");
            setError("secondNationalId", "");
        }
    }

    private void submitForm() {
        clearErrors();
        ValidationResult result = validator.validate(readForm());
        if (!result.isValid()) {
            showValidationErrors(result);
            return;
        }

        try {
            SavedAccount saved = repository.save(result.getApplication());
            summaryArea.setText(saved.formattedRecord());
            JOptionPane.showMessageDialog(this, "Application saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "The form is valid, but the record could not be saved to MS Access:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private FormData readForm() {
        return new FormData(
                firstNameField.getText(),
                lastNameField.getText(),
                nationalIdField.getText(),
                secondNationalIdField.getText(),
                emailField.getText(),
                confirmEmailField.getText(),
                phoneField.getText(),
                new String(pinField.getPassword()),
                new String(confirmPinField.getPassword()),
                selectedDate(),
                (String) accountTypeCombo.getSelectedItem(),
                (String) branchCombo.getSelectedItem(),
                depositField.getText());
    }

    private LocalDate selectedDate() {
        Integer year = (Integer) yearCombo.getSelectedItem();
        Month month = (Month) monthCombo.getSelectedItem();
        Integer day = (Integer) dayCombo.getSelectedItem();
        if (year == null || month == null || day == null) {
            return null;
        }
        return LocalDate.of(year, month, day);
    }

    private void showValidationErrors(ValidationResult result) {
        result.getFieldErrors().forEach(this::setError);
        JOptionPane.showMessageDialog(
                this,
                String.join("\n", result.getMessages()),
                "Please correct the form",
                JOptionPane.WARNING_MESSAGE);
    }

    private void setError(String key, String message) {
        JLabel label = errorLabels.get(key);
        if (label != null) {
            label.setText(message == null || message.trim().isEmpty() ? " " : message);
        }
    }

    private void clearErrors() {
        errorLabels.keySet().forEach(key -> setError(key, ""));
    }

    private void resetForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        nationalIdField.setText("");
        secondNationalIdField.setText("");
        emailField.setText("");
        confirmEmailField.setText("");
        phoneField.setText("");
        pinField.setText("");
        confirmPinField.setText("");
        depositField.setText("");
        yearCombo.setSelectedItem(Year.now().getValue() - 18);
        monthCombo.setSelectedItem(Month.JANUARY);
        updateDays();
        accountTypeCombo.setSelectedIndex(0);
        branchCombo.setSelectedIndex(0);
        summaryArea.setText("");
        clearErrors();
        updateJointFieldState();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ignored) {
                // Default look and feel is acceptable if the system look and feel is unavailable.
            }
            new FirstBankUgandaApp().setVisible(true);
        });
    }
}
