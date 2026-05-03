import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PoemGUI extends JFrame {
    private PoemService poemService;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private static final String MAIN_MENU = "主菜单";
    private static final String GAME_PANEL = "游戏界面";
    private static final String MANAGE_PANEL = "题库管理";
    private static final String LEADERBOARD_PANEL = "排行榜";
    
    public PoemGUI() {
        poemService = new PoemService();
        initUI();
    }
    
    private void initUI() {
        setTitle("诗词填空闯关游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        mainPanel.add(createMainMenuPanel(), MAIN_MENU);
        mainPanel.add(createGamePanel(), GAME_PANEL);
        mainPanel.add(createManagePanel(), MANAGE_PANEL);
        mainPanel.add(createLeaderboardPanel(), LEADERBOARD_PANEL);
        
        add(mainPanel);
        cardLayout.show(mainPanel, MAIN_MENU);
    }
    
    private JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));
        panel.setBackground(new Color(240, 248, 255));
        
        JLabel titleLabel = new JLabel("诗词填空闯关游戏", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 36));
        titleLabel.setForeground(new Color(70, 130, 180));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 20, 20));
        buttonPanel.setBorder(new EmptyBorder(60, 150, 60, 150));
        buttonPanel.setOpaque(false);
        
        JButton startGameBtn = createStyledButton("开始游戏", new Color(100, 149, 237));
        startGameBtn.addActionListener(e -> showStartGameDialog());
        
        JButton manageBtn = createStyledButton("题库管理", new Color(60, 179, 113));
        manageBtn.addActionListener(e -> {
            refreshPoemTable();
            cardLayout.show(mainPanel, MANAGE_PANEL);
        });
        
        JButton leaderboardBtn = createStyledButton("排行榜", new Color(255, 165, 0));
        leaderboardBtn.addActionListener(e -> {
            refreshLeaderboardTable();
            cardLayout.show(mainPanel, LEADERBOARD_PANEL);
        });
        
        JButton exitBtn = createStyledButton("退出游戏", new Color(205, 92, 92));
        exitBtn.addActionListener(e -> System.exit(0));
        
        buttonPanel.add(startGameBtn);
        buttonPanel.add(manageBtn);
        buttonPanel.add(leaderboardBtn);
        buttonPanel.add(exitBtn);
        
        panel.add(buttonPanel, BorderLayout.CENTER);
        
        JLabel infoLabel = new JLabel("版本 1.0 | 中华诗词文化", SwingConstants.CENTER);
        infoLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 18));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(200, 50));
        return button;
    }
    
    private void showStartGameDialog() {
        JDialog dialog = new JDialog(this, "游戏设置", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel nameLabel = new JLabel("玩家名称:");
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        JTextField nameField = new JTextField("玩家");
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        
        JLabel diffLabel = new JLabel("选择难度:");
        diffLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        JComboBox<String> diffCombo = new JComboBox<>(
            poemService.getAvailableDifficulties().toArray(new String[0]));
        diffCombo.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        
        JLabel countLabel = new JLabel("题目数量:");
        countLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        SpinnerNumberModel countModel = new SpinnerNumberModel(5, 1, 20, 1);
        JSpinner countSpinner = new JSpinner(countModel);
        countSpinner.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        
        JButton confirmBtn = new JButton("确认开始");
        confirmBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        confirmBtn.setBackground(new Color(100, 149, 237));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        
        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        cancelBtn.setBackground(new Color(200, 200, 200));
        cancelBtn.setFocusPainted(false);
        
        confirmBtn.addActionListener(e -> {
            String playerName = nameField.getText().trim();
            if (playerName.isEmpty()) {
                playerName = "玩家";
            }
            
            String difficulty = (String) diffCombo.getSelectedItem();
            int questionCount = (Integer) countSpinner.getValue();
            
            poemService.setPlayerName(playerName);
            poemService.startNewGame(difficulty, questionCount);
            
            dialog.dispose();
            startGame();
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(nameLabel);
        dialog.add(nameField);
        dialog.add(diffLabel);
        dialog.add(diffCombo);
        dialog.add(countLabel);
        dialog.add(countSpinner);
        dialog.add(confirmBtn);
        dialog.add(cancelBtn);
        
        dialog.setVisible(true);
    }
    
    private JPanel gamePanel;
    private JLabel questionLabel;
    private JLabel authorLabel;
    private JLabel difficultyLabel;
    private JTextField answerField;
    private JLabel scoreLabel;
    private JLabel progressLabel;
    private JTextArea resultArea;
    private JButton submitBtn;
    private JButton nextBtn;
    private JButton backToMenuBtn;
    
    private JPanel createGamePanel() {
        gamePanel = new JPanel(new BorderLayout());
        gamePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        gamePanel.setBackground(new Color(245, 245, 245));
        
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        topPanel.setOpaque(false);
        
        progressLabel = new JLabel("题目: 0/0", SwingConstants.CENTER);
        progressLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        progressLabel.setForeground(new Color(70, 130, 180));
        
        scoreLabel = new JLabel("得分: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        scoreLabel.setForeground(new Color(34, 139, 34));
        
        difficultyLabel = new JLabel("难度: -", SwingConstants.CENTER);
        difficultyLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        difficultyLabel.setForeground(new Color(255, 140, 0));
        
        topPanel.add(progressLabel);
        topPanel.add(scoreLabel);
        topPanel.add(difficultyLabel);
        
        gamePanel.add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        
        JPanel questionPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        questionPanel.setBorder(BorderFactory.createTitledBorder("当前题目"));
        questionPanel.setBackground(Color.WHITE);
        
        questionLabel = new JLabel("请点击开始游戏", SwingConstants.CENTER);
        questionLabel.setFont(new Font("宋体", Font.BOLD, 28));
        questionLabel.setForeground(new Color(139, 69, 19));
        
        authorLabel = new JLabel("作者: -", SwingConstants.CENTER);
        authorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        authorLabel.setForeground(Color.GRAY);
        
        questionPanel.add(questionLabel);
        questionPanel.add(authorLabel);
        
        centerPanel.add(questionPanel, BorderLayout.NORTH);
        
        JPanel answerPanel = new JPanel(new BorderLayout(10, 10));
        answerPanel.setBorder(new EmptyBorder(20, 50, 20, 50));
        answerPanel.setOpaque(false);
        
        JLabel answerLabel = new JLabel("请输入下句:", SwingConstants.CENTER);
        answerLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        
        answerField = new JTextField();
        answerField.setFont(new Font("宋体", Font.PLAIN, 24));
        answerField.setHorizontalAlignment(JTextField.CENTER);
        
        answerPanel.add(answerLabel, BorderLayout.NORTH);
        answerPanel.add(answerField, BorderLayout.CENTER);
        
        centerPanel.add(answerPanel, BorderLayout.CENTER);
        
        resultArea = new JTextArea();
        resultArea.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(BorderFactory.createTitledBorder("答题结果"));
        resultArea.setBackground(new Color(255, 250, 240));
        
        centerPanel.add(new JScrollPane(resultArea), BorderLayout.SOUTH);
        
        gamePanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setOpaque(false);
        
        submitBtn = createStyledButton("提交答案", new Color(60, 179, 113));
        submitBtn.addActionListener(e -> submitAnswer());
        
        nextBtn = createStyledButton("下一题", new Color(100, 149, 237));
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> nextQuestion());
        
        backToMenuBtn = createStyledButton("返回菜单", new Color(205, 92, 92));
        backToMenuBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, 
                "确定要返回主菜单吗？当前游戏进度将保存。", 
                "确认", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                poemService.finishGame();
                cardLayout.show(mainPanel, MAIN_MENU);
            }
        });
        
        bottomPanel.add(submitBtn);
        bottomPanel.add(nextBtn);
        bottomPanel.add(backToMenuBtn);
        
        gamePanel.add(bottomPanel, BorderLayout.SOUTH);
        
        return gamePanel;
    }
    
    private void startGame() {
        cardLayout.show(mainPanel, GAME_PANEL);
        displayCurrentQuestion();
        submitBtn.setEnabled(true);
        nextBtn.setEnabled(false);
        answerField.setText("");
        answerField.setEnabled(true);
        resultArea.setText("");
    }
    
    private void displayCurrentQuestion() {
        Poem poem = poemService.getCurrentQuestion();
        if (poem != null) {
            questionLabel.setText(poem.getUpperLine() + "，______");
            authorLabel.setText("作者: " + poem.getAuthor());
            difficultyLabel.setText("难度: " + poem.getDifficulty());
            progressLabel.setText("题目: " + (poemService.getCurrentQuestionIndex() + 1) + 
                                 "/" + poemService.getTotalQuestions());
            scoreLabel.setText("得分: " + poemService.getScore());
            answerField.setText("");
            answerField.setEnabled(true);
            resultArea.setText("");
        }
    }
    
    private void submitAnswer() {
        String userAnswer = answerField.getText().trim();
        if (userAnswer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入答案！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Poem poem = poemService.getCurrentQuestion();
        boolean isCorrect = poemService.submitAnswer(userAnswer);
        
        if (isCorrect) {
            resultArea.setText(GameUtil.getCorrectAnswerMessage(poem));
            resultArea.setForeground(new Color(34, 139, 34));
        } else {
            resultArea.setText(GameUtil.getWrongAnswerMessage(userAnswer, poem));
            resultArea.setForeground(new Color(220, 20, 60));
        }
        
        scoreLabel.setText("得分: " + poemService.getScore());
        submitBtn.setEnabled(false);
        answerField.setEnabled(false);
        
        if (poemService.hasMoreQuestions()) {
            nextBtn.setEnabled(true);
        } else {
            showGameOver();
        }
    }
    
    private void nextQuestion() {
        if (poemService.hasMoreQuestions()) {
            displayCurrentQuestion();
            submitBtn.setEnabled(true);
            nextBtn.setEnabled(false);
        }
    }
    
    private void showGameOver() {
        poemService.finishGame();
        
        int score = poemService.getScore();
        int total = poemService.getTotalQuestions();
        List<Poem> wrongPoems = poemService.getWrongPoems();
        
        StringBuilder message = new StringBuilder();
        message.append("游戏结束！\n\n");
        message.append("最终得分: ").append(score).append(" 分\n");
        message.append("答对题数: ").append(total - wrongPoems.size()).append("/").append(total).append("\n");
        message.append("正确率: ").append(String.format("%.1f%%", 
            (double)(total - wrongPoems.size()) / total * 100)).append("\n\n");
        
        if (!wrongPoems.isEmpty()) {
            message.append("错题回顾:\n");
            for (int i = 0; i < wrongPoems.size(); i++) {
                Poem p = wrongPoems.get(i);
                message.append(i + 1).append(". ").append(p.getUpperLine()).append("\n");
                message.append("   正确答案: ").append(p.getLowerLine()).append("\n");
            }
        }
        
        JOptionPane.showMessageDialog(this, message.toString(), "游戏结束", 
            JOptionPane.INFORMATION_MESSAGE);
        
        cardLayout.show(mainPanel, MAIN_MENU);
    }
    
    private JTable poemTable;
    private DefaultTableModel poemTableModel;
    private JTextField upperLineField;
    private JTextField lowerLineField;
    private JTextField authorField;
    private JComboBox<String> diffCombo;
    private int selectedPoemIndex = -1;
    
    private JPanel createManagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));
        
        String[] columnNames = {"上句", "下句", "作者", "难度"};
        poemTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        poemTable = new JTable(poemTableModel);
        poemTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        poemTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        poemTable.setRowHeight(25);
        poemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        poemTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = poemTable.getSelectedRow();
                if (selectedRow >= 0) {
                    selectedPoemIndex = selectedRow;
                    upperLineField.setText((String) poemTableModel.getValueAt(selectedRow, 0));
                    lowerLineField.setText((String) poemTableModel.getValueAt(selectedRow, 1));
                    authorField.setText((String) poemTableModel.getValueAt(selectedRow, 2));
                    diffCombo.setSelectedItem(poemTableModel.getValueAt(selectedRow, 3));
                }
            }
        });
        
        JScrollPane tableScrollPane = new JScrollPane(poemTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("诗词题库列表"));
        
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        JPanel editPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        editPanel.setBorder(BorderFactory.createTitledBorder("编辑诗词"));
        editPanel.setBackground(Color.WHITE);
        
        JLabel upperLabel = new JLabel("上句:");
        upperLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        upperLineField = new JTextField();
        upperLineField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JLabel lowerLabel = new JLabel("下句:");
        lowerLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        lowerLineField = new JTextField();
        lowerLineField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JLabel authorLabel = new JLabel("作者:");
        authorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        authorField = new JTextField();
        authorField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JLabel diffLabel = new JLabel("难度:");
        diffLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        diffCombo = new JComboBox<>(new String[]{"简单", "中等", "困难"});
        diffCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        editPanel.add(upperLabel);
        editPanel.add(upperLineField);
        editPanel.add(lowerLabel);
        editPanel.add(lowerLineField);
        editPanel.add(authorLabel);
        editPanel.add(authorField);
        editPanel.add(diffLabel);
        editPanel.add(diffCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        
        JButton addBtn = createSmallButton("添加", new Color(60, 179, 113));
        addBtn.addActionListener(e -> addPoem());
        
        JButton updateBtn = createSmallButton("修改", new Color(100, 149, 237));
        updateBtn.addActionListener(e -> updatePoem());
        
        JButton deleteBtn = createSmallButton("删除", new Color(205, 92, 92));
        deleteBtn.addActionListener(e -> deletePoem());
        
        JButton clearBtn = createSmallButton("清空", new Color(180, 180, 180));
        clearBtn.addActionListener(e -> clearEditFields());
        
        JButton backBtn = createSmallButton("返回菜单", new Color(128, 128, 128));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, MAIN_MENU));
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(backBtn);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setOpaque(false);
        southPanel.add(editPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(southPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JButton createSmallButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        return button;
    }
    
    private void refreshPoemTable() {
        poemService.refreshPoems();
        List<Poem> poems = poemService.getAllPoems();
        
        poemTableModel.setRowCount(0);
        for (Poem poem : poems) {
            poemTableModel.addRow(new Object[]{
                poem.getUpperLine(),
                poem.getLowerLine(),
                poem.getAuthor(),
                poem.getDifficulty()
            });
        }
        
        clearEditFields();
        selectedPoemIndex = -1;
    }
    
    private void clearEditFields() {
        upperLineField.setText("");
        lowerLineField.setText("");
        authorField.setText("");
        diffCombo.setSelectedIndex(0);
        poemTable.clearSelection();
        selectedPoemIndex = -1;
    }
    
    private void addPoem() {
        String upperLine = upperLineField.getText().trim();
        String lowerLine = lowerLineField.getText().trim();
        String author = authorField.getText().trim();
        String difficulty = (String) diffCombo.getSelectedItem();
        
        if (upperLine.isEmpty() || lowerLine.isEmpty()) {
            JOptionPane.showMessageDialog(this, "诗句不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (author.isEmpty()) {
            author = "未知";
        }
        
        Poem poem = new Poem(upperLine, lowerLine, author, difficulty);
        if (poemService.addPoem(poem)) {
            JOptionPane.showMessageDialog(this, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshPoemTable();
        } else {
            JOptionPane.showMessageDialog(this, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePoem() {
        if (selectedPoemIndex < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的诗词！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String upperLine = upperLineField.getText().trim();
        String lowerLine = lowerLineField.getText().trim();
        String author = authorField.getText().trim();
        String difficulty = (String) diffCombo.getSelectedItem();
        
        if (upperLine.isEmpty() || lowerLine.isEmpty()) {
            JOptionPane.showMessageDialog(this, "诗句不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Poem poem = new Poem(upperLine, lowerLine, author, difficulty);
        if (poemService.updatePoem(selectedPoemIndex, poem)) {
            JOptionPane.showMessageDialog(this, "修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshPoemTable();
        } else {
            JOptionPane.showMessageDialog(this, "修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deletePoem() {
        if (selectedPoemIndex < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的诗词！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(this, 
            "确定要删除这首诗词吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            if (poemService.deletePoem(selectedPoemIndex)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshPoemTable();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private JTable leaderboardTable;
    private DefaultTableModel leaderboardTableModel;
    
    private JPanel createLeaderboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));
        
        JLabel titleLabel = new JLabel("🏆 历史最高分排行榜 🏆", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 140, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columnNames = {"排名", "玩家", "得分", "答对/总题数", "正确率"};
        leaderboardTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        leaderboardTable = new JTable(leaderboardTableModel);
        leaderboardTable.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        leaderboardTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 16));
        leaderboardTable.setRowHeight(30);
        leaderboardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane tableScrollPane = new JScrollPane(leaderboardTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        
        JButton refreshBtn = createStyledButton("刷新排行榜", new Color(100, 149, 237));
        refreshBtn.addActionListener(e -> refreshLeaderboardTable());
        
        JButton backBtn = createStyledButton("返回菜单", new Color(128, 128, 128));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, MAIN_MENU));
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(backBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void refreshLeaderboardTable() {
        List<String> leaderboard = poemService.getLeaderboard();
        
        leaderboardTableModel.setRowCount(0);
        
        if (leaderboard.isEmpty()) {
            leaderboardTableModel.addRow(new Object[]{"-", "暂无记录", "-", "-", "-"});
            return;
        }
        
        for (int i = 0; i < leaderboard.size(); i++) {
            String record = leaderboard.get(i);
            String[] parts = record.split("\\|");
            
            if (parts.length >= 2) {
                String playerName = parts[0];
                int[] stats = PoemDataUtil.parseLeaderboardRecord(record);
                int score = stats[0];
                int correctCount = stats[1];
                int totalQuestions = stats[2];
                
                String rank = "";
                switch (i + 1) {
                    case 1: rank = "🥇 第1名"; break;
                    case 2: rank = "🥈 第2名"; break;
                    case 3: rank = "🥉 第3名"; break;
                    default: rank = "第" + (i + 1) + "名";
                }
                
                double accuracy = totalQuestions > 0 ? (double) correctCount / totalQuestions * 100 : 0;
                
                leaderboardTableModel.addRow(new Object[]{
                    rank,
                    playerName,
                    score + "分",
                    correctCount + "/" + totalQuestions,
                    String.format("%.1f%%", accuracy)
                });
            }
        }
    }
}
