package com.mycompany.habittracker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Collectors;

public class HabitTrackerApp extends JFrame {
    private List<Habit> habits;
    private JPanel habitsPanel;
    private JLabel streakLabel;
    private JLabel completedLabel;
    private JLabel productivityLabel;
    private JComboBox<String> filterCombo;
    private JPanel calendarPanel;
    private JPanel weeklyChartPanel;

    private final Color PRIMARY_COLOR = new Color(147, 51, 234);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color WARNING_COLOR = new Color(249, 115, 22);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color BACKGROUND_COLOR = new Color(250, 250, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private final Color[] CHART_COLORS = {
            new Color(147, 51, 234),   // Фиолетовый
            new Color(34, 197, 94),    // Зеленый
            new Color(249, 115, 22),   // Оранжевый
            new Color(59, 130, 246),   // Синий
            new Color(236, 72, 153),   // Розовый
            new Color(20, 184, 166)    // Бирюзовый
    };

    public HabitTrackerApp() {
        habits = new ArrayList<>();

        setTitle("Трекер привычек");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        createHeader();
        createMainContent();
        createBottomPanel();

        addSampleData();
    }

    private void createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)),
                new EmptyBorder(20, 30, 20, 30)
        ));

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Трекер привычек");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("ru"))));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(TEXT_SECONDARY);

        gbc.gridx = 0;
        gbc.gridy = 0;
        leftPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 0, 0);
        leftPanel.add(dateLabel, gbc);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        filterCombo = new JComboBox<>(new String[]{"Все привычки", "Активные", "Выполненные сегодня"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filterCombo.setPreferredSize(new Dimension(180, 40));
        filterCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(5, 5, 5, 5)
        ));
        filterCombo.addActionListener(e -> refreshHabitsList());

        JButton addButton = new JButton("+ Новая привычка");
        addButton.setBackground(PRIMARY_COLOR);
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setBorderPainted(false);
        addButton.setFocusPainted(false);
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.setPreferredSize(new Dimension(170, 40));
        addButton.addActionListener(e -> showAddHabitDialog());

        rightPanel.add(filterCombo);
        rightPanel.add(addButton);

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createMainContent() {
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setBackground(BACKGROUND_COLOR);
        mainSplitPane.setBorder(null);
        mainSplitPane.setDividerSize(10);
        mainSplitPane.setResizeWeight(0.5);

        JPanel leftPanel = createHabitsPanel();

        JPanel rightPanel = createChartsPanel();

        mainSplitPane.setLeftComponent(leftPanel);
        mainSplitPane.setRightComponent(rightPanel);

        add(mainSplitPane, BorderLayout.CENTER);
    }

    private JPanel createHabitsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 30, 20, 15));

        JLabel listTitle = new JLabel("Мои привычки");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        listTitle.setForeground(TEXT_PRIMARY);
        listTitle.setBorder(new EmptyBorder(0, 0, 15, 0));

        habitsPanel = new JPanel();
        habitsPanel.setLayout(new BoxLayout(habitsPanel, BoxLayout.Y_AXIS));
        habitsPanel.setBackground(BACKGROUND_COLOR);

        JScrollPane scrollPane = new JScrollPane(habitsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(listTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createChartsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 15, 20, 30));

        panel.add(createStatsCard());
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createCalendarCard());
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createWeeklyChartCard());

        return panel;
    }

    private JPanel createStatsCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("Статистика");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel streakPanel = new JPanel(new BorderLayout());
        streakPanel.setBackground(CARD_COLOR);
        streakPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel streakTitle = new JLabel("🔥 Текущая серия");
        streakTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        streakTitle.setForeground(TEXT_SECONDARY);

        streakLabel = new JLabel("0 дней");
        streakLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        streakLabel.setForeground(SUCCESS_COLOR);

        streakPanel.add(streakTitle, BorderLayout.NORTH);
        streakPanel.add(streakLabel, BorderLayout.WEST);

        JPanel completedPanel = new JPanel(new BorderLayout());
        completedPanel.setBackground(CARD_COLOR);
        completedPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        completedPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel completedTitle = new JLabel("✅ Выполнено сегодня");
        completedTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        completedTitle.setForeground(TEXT_SECONDARY);

        completedLabel = new JLabel("0/0");
        completedLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        completedLabel.setForeground(PRIMARY_COLOR);

        completedPanel.add(completedTitle, BorderLayout.NORTH);
        completedPanel.add(completedLabel, BorderLayout.WEST);

        // Продуктивность
        JPanel productivityPanel = new JPanel(new BorderLayout());
        productivityPanel.setBackground(CARD_COLOR);
        productivityPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        productivityPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel productivityTitle = new JLabel("📊 Продуктивность");
        productivityTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productivityTitle.setForeground(TEXT_SECONDARY);

        productivityLabel = new JLabel("0%");
        productivityLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        productivityLabel.setForeground(WARNING_COLOR);

        productivityPanel.add(productivityTitle, BorderLayout.NORTH);
        productivityPanel.add(productivityLabel, BorderLayout.WEST);

        card.add(streakPanel);
        card.add(completedPanel);
        card.add(productivityPanel);

        return card;
    }

    private JPanel createCalendarCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("Активность за неделю");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        calendarPanel = new JPanel(new GridLayout(2, 7, 10, 10));
        calendarPanel.setBackground(CARD_COLOR);

        updateCalendar();

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(calendarPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createWeeklyChartCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("📈 График выполнения за неделю");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        weeklyChartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawWeeklyChart(g);
            }
        };
        weeklyChartPanel.setPreferredSize(new Dimension(450, 300));
        weeklyChartPanel.setBackground(CARD_COLOR);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(weeklyChartPanel, BorderLayout.CENTER);

        return card;
    }

    private void drawWeeklyChart(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = weeklyChartPanel.getWidth();
        int height = weeklyChartPanel.getHeight();

        if (width <= 0 || height <= 0) {
            g2d.dispose();
            return;
        }

        LocalDate today = LocalDate.now();
        List<LocalDate> last7Days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            last7Days.add(today.minusDays(i));
        }

        int[] completions = new int[7];
        int maxCompletions = 0;

        for (int i = 0; i < 7; i++) {
            LocalDate date = last7Days.get(i);
            int count = 0;
            for (Habit habit : habits) {
                if (habit.isCompletedOnDate(date)) {
                    count++;
                }
            }
            completions[i] = count;
            maxCompletions = Math.max(maxCompletions, count);
        }

        if (maxCompletions == 0) maxCompletions = 1;

        int padding = 50;
        int bottomY = height - padding;
        int topY = padding;
        int chartHeight = height - 2 * padding;

        g2d.setColor(CARD_COLOR);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(new Color(229, 231, 235));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(padding, topY, padding, bottomY);
        g2d.drawLine(padding, bottomY, width - padding, bottomY);

        g2d.setColor(new Color(240, 240, 240));
        for (int i = 0; i <= 5; i++) {
            int y = bottomY - (i * chartHeight / 5);
            g2d.drawLine(padding, y, width - padding, y);
        }

        int barWidth = (width - 2 * padding - 100) / 7;
        int xStart = padding + 30;

        for (int i = 0; i < 7; i++) {
            int x = xStart + i * (barWidth + 15);
            int barHeight = (int) ((double) completions[i] / maxCompletions * chartHeight);

            if (barHeight > 0) {
                GradientPaint gradient = new GradientPaint(
                        x, bottomY - barHeight, CHART_COLORS[i % CHART_COLORS.length],
                        x + barWidth, bottomY, new Color(255, 255, 255, 200)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(x, bottomY - barHeight, barWidth, barHeight);

                g2d.setColor(CHART_COLORS[i % CHART_COLORS.length]);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRect(x, bottomY - barHeight, barWidth, barHeight);
            }

            g2d.setColor(TEXT_PRIMARY);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            String dateStr = last7Days.get(i).format(DateTimeFormatter.ofPattern("dd.MM"));
            int strWidth = g2d.getFontMetrics().stringWidth(dateStr);
            g2d.drawString(dateStr, x + barWidth / 2 - strWidth / 2, bottomY + 20);

            String dayStr = last7Days.get(i).getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("ru"));
            strWidth = g2d.getFontMetrics().stringWidth(dayStr);
            g2d.drawString(dayStr, x + barWidth / 2 - strWidth / 2, bottomY + 35);

            if (completions[i] > 0) {
                g2d.setColor(TEXT_PRIMARY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String valueStr = String.valueOf(completions[i]);
                strWidth = g2d.getFontMetrics().stringWidth(valueStr);
                g2d.drawString(valueStr, x + barWidth / 2 - strWidth / 2, bottomY - barHeight - 8);
            }
        }

        g2d.setColor(TEXT_SECONDARY);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int i = 0; i <= 5; i++) {
            int value = (maxCompletions * i) / 5;
            int y = bottomY - (i * chartHeight / 5);
            g2d.drawString(String.valueOf(value), padding - 25, y + 4);
        }

        g2d.dispose();
    }

    private void updateCalendar() {
        calendarPanel.removeAll();
        LocalDate today = LocalDate.now();

        String[] dayNames = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        for (String dayName : dayNames) {
            JLabel label = new JLabel(dayName, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(TEXT_SECONDARY);
            calendarPanel.add(label);
        }

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            calendarPanel.add(createDayCell(date));
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private JPanel createDayCell(LocalDate date) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(243, 244, 246));
        cell.setBorder(new EmptyBorder(10, 5, 10, 5));

        String dayNumber = String.valueOf(date.getDayOfMonth());

        JLabel numberLabel = new JLabel(dayNumber, SwingConstants.CENTER);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        numberLabel.setForeground(TEXT_PRIMARY);

        cell.add(numberLabel, BorderLayout.CENTER);

        int total = habits.size();
        if (total > 0) {
            int completed = 0;
            for (Habit habit : habits) {
                if (habit.isCompletedOnDate(date)) {
                    completed++;
                }
            }

            if (completed > 0) {
                JLabel checkLabel = new JLabel("✓", SwingConstants.CENTER);
                checkLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                checkLabel.setForeground(SUCCESS_COLOR);
                cell.add(checkLabel, BorderLayout.SOUTH);
            }
        }

        return cell;
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(BACKGROUND_COLOR);
        bottomPanel.setBorder(new EmptyBorder(0, 30, 20, 30));

        JLabel tipLabel = new JLabel("💡 Совет: Нажмите на кнопку, чтобы отметить выполнение привычки");
        tipLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tipLabel.setForeground(TEXT_SECONDARY);

        bottomPanel.add(tipLabel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createHabitCard(Habit habit) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(15, 20, 15, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel nameLabel = new JLabel("<html><b>" + habit.getName() + "</b></html>");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(TEXT_PRIMARY);

        String desc = habit.getDescription();
        if (desc.isEmpty()) {
            desc = " ";
        }
        if (desc.length() > 35) {
            desc = desc.substring(0, 35) + "...";
        }
        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_SECONDARY);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        statsPanel.setOpaque(false);

        JLabel streakStat = new JLabel(String.format("🔥 %d дней", habit.getCurrentStreak()));
        streakStat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        streakStat.setForeground(SUCCESS_COLOR);

        JLabel totalStat = new JLabel(String.format("✅ %d раз", habit.getTotalCompletions()));
        totalStat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        totalStat.setForeground(PRIMARY_COLOR);

        statsPanel.add(streakStat);
        statsPanel.add(totalStat);

        gbc.gridx = 0;
        gbc.gridy = 0;
        infoPanel.add(nameLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 5, 0);
        infoPanel.add(descLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        infoPanel.add(statsPanel, gbc);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(130, 90));
        rightPanel.setBorder(new EmptyBorder(0, 10, 0, 0));

        boolean completedToday = habit.isCompletedToday();

        JButton completeButton = new JButton();
        completeButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        completeButton.setBackground(completedToday ? SUCCESS_COLOR : new Color(229, 231, 235));
        completeButton.setForeground(completedToday ? Color.WHITE : TEXT_PRIMARY);
        completeButton.setBorderPainted(false);
        completeButton.setFocusPainted(false);
        completeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        completeButton.setPreferredSize(new Dimension(120, 60));

        if (completedToday) {
            completeButton.setText("<html><center>✓<br>Выполнено</center></html>");
        } else {
            completeButton.setText("<html><center>○<br>Отметить</center></html>");
        }

        completeButton.addActionListener(e -> {
            habit.toggleComplete();
            refreshHabitsList();
            updateStats();
            updateCalendar();
            repaintChart();
        });

        rightPanel.add(completeButton, BorderLayout.CENTER);

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    private void showAddHabitDialog() {
        JDialog dialog = new JDialog(this, "Новая привычка", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 15, 0);
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        JLabel nameLabel = new JLabel("Название привычки:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(10, 10, 10, 10)
        ));
        gbc.gridy = 1;
        formPanel.add(nameField, gbc);

        JLabel descLabel = new JLabel("Описание:");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridy = 2;
        formPanel.add(descLabel, gbc);

        JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        gbc.gridy = 3;
        formPanel.add(descScroll, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);
        buttonPanel.setBorder(new EmptyBorder(0, 30, 30, 30));

        JButton cancelButton = new JButton("Отмена");
        cancelButton.setBackground(new Color(229, 231, 235));
        cancelButton.setForeground(TEXT_PRIMARY);
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.setPreferredSize(new Dimension(100, 40));
        cancelButton.addActionListener(e -> dialog.dispose());

        JButton saveButton = new JButton("Сохранить");
        saveButton.setBackground(PRIMARY_COLOR);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(100, 40));
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Введите название привычки!",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Habit habit = new Habit(name, descArea.getText().trim());
            habits.add(habit);

            refreshHabitsList();
            updateStats();
            updateCalendar();
            repaintChart();
            dialog.dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void refreshHabitsList() {
        habitsPanel.removeAll();

        String filter = (String) filterCombo.getSelectedItem();
        List<Habit> filteredHabits = habits;

        if ("Активные".equals(filter)) {
            filteredHabits = habits.stream()
                    .filter(Habit::isActive)
                    .collect(Collectors.toList());
        } else if ("Выполненные сегодня".equals(filter)) {
            filteredHabits = habits.stream()
                    .filter(Habit::isCompletedToday)
                    .collect(Collectors.toList());
        }

        if (filteredHabits.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(BACKGROUND_COLOR);

            JLabel emptyLabel = new JLabel("Нет привычек для отображения");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setForeground(TEXT_SECONDARY);

            emptyPanel.add(emptyLabel);
            habitsPanel.add(emptyPanel);
        } else {
            for (Habit habit : filteredHabits) {
                habitsPanel.add(createHabitCard(habit));
                habitsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        habitsPanel.revalidate();
        habitsPanel.repaint();
    }

    private void updateStats() {
        int maxStreak = habits.stream()
                .mapToInt(Habit::getCurrentStreak)
                .max()
                .orElse(0);
        streakLabel.setText(maxStreak + " дней");

        long completedToday = habits.stream()
                .filter(Habit::isCompletedToday)
                .count();
        completedLabel.setText(completedToday + "/" + habits.size());

        int productivity = habits.isEmpty() ? 0 :
                (int) ((completedToday * 100) / habits.size());
        productivityLabel.setText(productivity + "%");
    }

    private void repaintChart() {
        if (weeklyChartPanel != null) {
            weeklyChartPanel.repaint();
        }
    }

    private void addSampleData() {
        Habit habit1 = new Habit("Утренняя зарядка", "15 минут зарядки после пробуждения");
        Habit habit2 = new Habit("Чтение книг", "30 минут чтения развивающей литературы");
        Habit habit3 = new Habit("Медитация", "10 минут медитации для осознанности");
        Habit habit4 = new Habit("Пить воду", "8 стаканов воды в течение дня");
        Habit habit5 = new Habit("Прогулка на свежем воздухе", "30 минут активной прогулки");
        Habit habit6 = new Habit("Здоровый сон", "Ложиться спать до 23:00");

        Random random = new Random();
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            if (random.nextBoolean()) {
                habit1.addCompletion(date);
            }
            if (random.nextInt(3) > 0) {
                habit2.addCompletion(date);
            }
            if (random.nextInt(4) > 0) {
                habit3.addCompletion(date);
            }
            if (random.nextInt(2) > 0) {
                habit4.addCompletion(date);
            }
            if (i < 4) {
                habit5.addCompletion(date);
            }
            if (i < 3) {
                habit6.addCompletion(date);
            }
        }

        habits.add(habit1);
        habits.add(habit2);
        habits.add(habit3);
        habits.add(habit4);
        habits.add(habit5);
        habits.add(habit6);

        refreshHabitsList();
        updateStats();
        updateCalendar();
        repaintChart();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            HabitTrackerApp app = new HabitTrackerApp();
            app.setVisible(true);
        });
    }
}