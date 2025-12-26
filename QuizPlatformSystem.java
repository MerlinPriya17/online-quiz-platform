import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QuizPlatform {
    // --- Data Storage Maps ---
    private static Map<String, java.util.List<Question>> quizzes = new HashMap<>();
    private static Map<String, Set<String>> studentCompletedQuizzes = new HashMap<>();
    private static Map<String, String> instructorCredentials = new HashMap<>();
    private static Map<String, String> studentCredentials = new HashMap<>();
    private static Map<String, Set<String>> instructorQuizzes = new HashMap<>();

    // --- GUI Components and Application State ---
    private static JFrame frame;
    private static Preferences prefs = Preferences.userRoot().node("QuizApp");
    private static String instructorName = "";
    private static String studentName = "";

    public static void main(String[] args) {
        loadAllQuizzesFromFile();
        loadStudentCompletedQuizzesFromFile();
        loadInstructorCredentialsFromFile();
        loadStudentCredentialsFromFile();
        loadInstructorQuizzesFromFile();

        frame = new JFrame("AI-Powered Quiz Platform");
        frame.setSize(600, 600); // Initial frame size
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        showMainMenu();
    }

    static void showMainMenu() {
        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        JButton instructorBtn = new JButton("Instructor");
        JButton studentBtn = new JButton("Student");
        JButton exitBtn = new JButton("Exit");

        instructorBtn.addActionListener(e -> showLoginSignUpPanel("instructor"));
        studentBtn.addActionListener(e -> showLoginSignUpPanel("student"));
        exitBtn.addActionListener(e -> System.exit(0));

        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.add(instructorBtn);
        panel.add(studentBtn);
        panel.add(exitBtn);

        frame.setContentPane(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.revalidate();
    }

    static void showLoginSignUpPanel(String userType) {
        frame.getContentPane().removeAll();

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        JPanel loginFormPanel = new JPanel();
        loginFormPanel.setLayout(new BoxLayout(loginFormPanel, BoxLayout.Y_AXIS));
        loginFormPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        loginFormPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(userType.equals("instructor") ? "Instructor Login" : "Student Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginFormPanel.add(titleLabel);
        loginFormPanel.add(Box.createVerticalStrut(25));

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextField usernameField = new JTextField(20);
        usernameField.setMaximumSize(new Dimension(250, usernameField.getPreferredSize().height));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginFormPanel.add(usernameLabel);
        loginFormPanel.add(Box.createVerticalStrut(5));
        loginFormPanel.add(usernameField);
        loginFormPanel.add(Box.createVerticalStrut(15));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(250, passwordField.getPreferredSize().height));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginFormPanel.add(passwordLabel);
        loginFormPanel.add(Box.createVerticalStrut(5));
        loginFormPanel.add(passwordField);
        loginFormPanel.add(Box.createVerticalStrut(30));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.setOpaque(false);

        JButton loginBtn = new JButton("Login");
        JButton signUpBtn = new JButton("Sign Up");
        JButton backBtn = new JButton("Back to Main Menu");

        Dimension buttonSize = new Dimension(120, 40);
        Dimension backButtonSize = new Dimension(180, 30);

        loginBtn.setPreferredSize(buttonSize);
        signUpBtn.setPreferredSize(buttonSize);
        backBtn.setPreferredSize(backButtonSize);

        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        signUpBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setFont(new Font("Arial", Font.PLAIN, 12));

        buttonPanel.add(loginBtn);
        buttonPanel.add(signUpBtn);
        loginFormPanel.add(buttonPanel);
        loginFormPanel.add(Box.createVerticalStrut(20));

        JPanel backButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backButtonPanel.setOpaque(false);
        backButtonPanel.add(backBtn);
        loginFormPanel.add(backButtonPanel);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter both username and password.", "Login Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (userType.equals("instructor")) {
                if (instructorCredentials.containsKey(username) && instructorCredentials.get(username).equals(password)) {
                    instructorName = username;
                    prefs.put("instructorName", instructorName);
                    showInstructorDashboard();
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid instructor username or password. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                if (studentCredentials.containsKey(username) && studentCredentials.get(username).equals(password)) {
                    studentName = username;
                    prefs.put("studentName", studentName);
                    showStudentPanel();
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid student username or password. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        signUpBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please choose a username and password.", "Sign Up Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (userType.equals("instructor")) {
                if (instructorCredentials.containsKey(username)) {
                    JOptionPane.showMessageDialog(frame, "This instructor username is already taken. Please choose another.", "Sign Up Failed", JOptionPane.WARNING_MESSAGE);
                } else {
                    instructorCredentials.put(username, password);
                    saveInstructorCredentialsToFile();
                    JOptionPane.showMessageDialog(frame, "Instructor account created successfully! You can now log in.", "Sign Up Success", JOptionPane.INFORMATION_MESSAGE);
                    usernameField.setText("");
                    passwordField.setText("");
                }
            } else {
                if (studentCredentials.containsKey(username)) {
                    JOptionPane.showMessageDialog(frame, "This student username is already taken. Please choose another.", "Sign Up Failed", JOptionPane.WARNING_MESSAGE);
                } else {
                    studentCredentials.put(username, password);
                    saveStudentCredentialsToFile();
                    JOptionPane.showMessageDialog(frame, "Student account created successfully! You can now log in.", "Sign Up Success", JOptionPane.INFORMATION_MESSAGE);
                    usernameField.setText("");
                    passwordField.setText("");
                }
            }
        });

        backBtn.addActionListener(e -> showMainMenu());

        mainPanel.add(loginFormPanel);
        frame.setContentPane(mainPanel);
        frame.revalidate();
    }

    /**
     * Displays the instructor's dashboard, providing options to
     * create, edit, or delete quizzes. It also shows a list of quizzes
     * created by the currently logged-in instructor.
     */
    static void showInstructorDashboard() {
        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new BorderLayout());

        JLabel nameLabel = new JLabel("Instructor: " + instructorName + " - Quiz Management", SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(nameLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel quizListLabel = new JLabel("Your Quizzes:");
        quizListLabel.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(quizListLabel, BorderLayout.NORTH);

        Set<String> quizzesByInstructor = instructorQuizzes.getOrDefault(instructorName, new HashSet<>());
        DefaultListModel<String> quizListModel = new DefaultListModel<>();
        for (String quizName : quizzesByInstructor) {
            quizListModel.addElement(quizName);
        }
        JList<String> quizList = new JList<>(quizListModel);
        quizList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(quizList);
        scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, 400)); // Adjusted height to 400

        JPanel quizListContainer = new JPanel();
        quizListContainer.setLayout(new BoxLayout(quizListContainer, BoxLayout.Y_AXIS));
        quizListContainer.add(scrollPane);
        quizListContainer.add(Box.createVerticalStrut(16)); // Add a small gap below the list

        // New Panel for "Create Quiz" button
        JPanel createQuizButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton createNewQuizBtn = new JButton("Create Quiz");
        createNewQuizBtn.setPreferredSize(new Dimension(160, 30)); // Maintain consistent size
        createNewQuizBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        createQuizButtonPanel.add(createNewQuizBtn);
        quizListContainer.add(createQuizButtonPanel); // Add it to the quiz list container

        centerPanel.add(quizListContainer, BorderLayout.CENTER); // Add the container to the center

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Removed createNewQuizBtn from here
        JButton editQuizBtn = new JButton("Edit Quiz");
        JButton deleteQuizBtn = new JButton("Delete Selected Quiz");
        JButton viewStudentAnswersBtn = new JButton("View Student Answers");
        JButton backToMainBtn = new JButton("Back to Main Menu");

        Dimension smallerButtonSize = new Dimension(160, 30);

        editQuizBtn.setPreferredSize(smallerButtonSize);
        deleteQuizBtn.setPreferredSize(smallerButtonSize);
        viewStudentAnswersBtn.setPreferredSize(smallerButtonSize);
        backToMainBtn.setPreferredSize(new Dimension(160, 30));

        editQuizBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        deleteQuizBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        viewStudentAnswersBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        backToMainBtn.setFont(new Font("Arial", Font.PLAIN, 13));

        // Add remaining buttons to the button panel
        buttonPanel.add(editQuizBtn);
        buttonPanel.add(deleteQuizBtn);
        buttonPanel.add(viewStudentAnswersBtn);
        buttonPanel.add(backToMainBtn);

        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);

        createNewQuizBtn.addActionListener(e -> showQuizCreationPanel(null));

        editQuizBtn.addActionListener(e -> {
            String selectedQuiz = quizList.getSelectedValue();
            if (selectedQuiz != null) {
                showQuizCreationPanel(selectedQuiz);
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a quiz to edit.", "No Quiz Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteQuizBtn.addActionListener(e -> {
            String selectedQuiz = quizList.getSelectedValue();
            if (selectedQuiz != null) {
                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to delete quiz '" + selectedQuiz + "'? This action cannot be undone.",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    quizzes.remove(selectedQuiz);
                    if (instructorQuizzes.containsKey(instructorName)) {
                        instructorQuizzes.get(instructorName).remove(selectedQuiz);
                    }
                    saveAllQuizzesToFile();
                    saveInstructorQuizzesToFile();

                    // Delete associated student answer files
                    File currentDir = new File(".");
                    File[] files = currentDir.listFiles((dir, name) -> name.startsWith("answers_") && name.endsWith("_" + selectedQuiz + ".txt"));
                    if (files != null) {
                        for (File f : files) {
                            f.delete();
                        }
                    }

                    for (Map.Entry<String, Set<String>> entry : studentCompletedQuizzes.entrySet()) {
                        entry.getValue().remove(selectedQuiz);
                    }
                    saveStudentCompletedQuizzesToFile();

                    JOptionPane.showMessageDialog(frame, "Quiz '" + selectedQuiz + "' deleted successfully.", "Quiz Deleted", JOptionPane.INFORMATION_MESSAGE);
                    showInstructorDashboard();
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a quiz to delete.", "No Quiz Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        viewStudentAnswersBtn.addActionListener(e -> {
            String selectedQuiz = quizList.getSelectedValue();
            if (selectedQuiz != null) {
                showStudentAnswersForQuiz(selectedQuiz);
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a quiz to view student answers for.", "No Quiz Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        backToMainBtn.addActionListener(e -> showMainMenu());

        frame.setContentPane(panel);
        frame.revalidate();
        frame.setSize(800, 580);
        frame.setLocationRelativeTo(null);
    }

    static void showQuizCreationPanel(String quizToEditName) {
        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new BorderLayout());

        JLabel nameLabel = new JLabel("Instructor: " + instructorName + " - " +
                (quizToEditName == null ? "Create New Quiz" : "Edit Quiz: " + quizToEditName),
                SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(nameLabel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(13, 1));
        JTextField quizNameField = new JTextField();
        quizNameField.setEnabled(quizToEditName == null);
        if (quizToEditName != null) {
            quizNameField.setText(quizToEditName);
        }

        JTextField questionField = new JTextField();
        JTextField optionA = new JTextField();
        JTextField optionB = new JTextField();
        JTextField optionC = new JTextField();
        JTextField optionD = new JTextField();
        JTextField correctAnswer = new JTextField();
        JLabel counterLabel = new JLabel("Total Questions: 0");

        JButton addOrUpdateBtn = new JButton("Add/Update Question");
        JButton previousBtn = new JButton("Previous");
        JButton nextBtn = new JButton("Next");
        JButton finishBtn = new JButton("Finish Quiz");
        JButton backBtn = new JButton("Back to Dashboard");
        JButton exitBtn = new JButton("Exit");

        java.util.List<Question> currentQuestions = new java.util.ArrayList<>();
        final int[] currentIndex = {0};

        if (quizToEditName != null && quizzes.containsKey(quizToEditName)) {
            currentQuestions.addAll(quizzes.get(quizToEditName));
            if (!currentQuestions.isEmpty()) {
                populateFields(currentQuestions, currentIndex[0], questionField, optionA, optionB, optionC, optionD, correctAnswer);
            }
        }
        counterLabel.setText("Total Questions: " + currentQuestions.size());

        inputPanel.add(new JLabel("Quiz Name:"));
        inputPanel.add(quizNameField);
        inputPanel.add(new JLabel("Question:"));
        inputPanel.add(questionField);
        inputPanel.add(new JLabel("Options (A, B, C, D):"));
        inputPanel.add(optionA);
        inputPanel.add(optionB);
        inputPanel.add(optionC);
        inputPanel.add(optionD);
        inputPanel.add(new JLabel("Correct Option (A/B/C/D):"));
        inputPanel.add(correctAnswer);
        inputPanel.add(counterLabel);

        panel.add(inputPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addOrUpdateBtn);
        buttonPanel.add(previousBtn);
        buttonPanel.add(nextBtn);
        buttonPanel.add(finishBtn);
        buttonPanel.add(backBtn);
        buttonPanel.add(exitBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        addOrUpdateBtn.addActionListener(e -> {
            String quizName = quizNameField.getText().trim();
            if (quizName.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Quiz name cannot be empty!");
                return;
            }

            if (questionField.getText().trim().isEmpty() ||
                optionA.getText().trim().isEmpty() || optionB.getText().trim().isEmpty() ||
                optionC.getText().trim().isEmpty() || optionD.getText().trim().isEmpty() ||
                correctAnswer.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all question and option fields.", "Incomplete Question", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String correctAns = correctAnswer.getText().trim().toUpperCase();
            if (!correctAns.matches("[A-D]")) {
                JOptionPane.showMessageDialog(frame, "Correct option must be A, B, C, or D.", "Invalid Correct Answer", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Question q = new Question(
                questionField.getText(),
                optionA.getText(),
                optionB.getText(),
                optionC.getText(),
                optionD.getText(),
                correctAns
            );

            if (quizToEditName == null || !quizzes.containsKey(quizName)) {
                instructorQuizzes.putIfAbsent(instructorName, new HashSet<>());
                instructorQuizzes.get(instructorName).add(quizName);
            }

            quizzes.putIfAbsent(quizName, new java.util.ArrayList<>());
            java.util.List<Question> qList = quizzes.get(quizName);

            if (currentIndex[0] < qList.size()) {
                qList.set(currentIndex[0], q);
            } else {
                qList.add(q);
            }

            currentQuestions.clear();
            currentQuestions.addAll(qList);
            counterLabel.setText("Total Questions: " + currentQuestions.size());
            quizNameField.setEnabled(false);

            saveAllQuizzesToFile();
            saveInstructorQuizzesToFile();
            JOptionPane.showMessageDialog(frame, "Question saved/updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        previousBtn.addActionListener(e -> {
            if (currentIndex[0] > 0) {
                currentIndex[0]--;
                populateFields(currentQuestions, currentIndex[0], questionField, optionA, optionB, optionC, optionD, correctAnswer);
            }
        });

        nextBtn.addActionListener(e -> {
            if (currentIndex[0] + 1 < currentQuestions.size()) {
                currentIndex[0]++;
                populateFields(currentQuestions, currentIndex[0], questionField, optionA, optionB, optionC, optionD, correctAnswer);
            } else {
                currentIndex[0]++;
                questionField.setText("");
                optionA.setText("");
                optionB.setText("");
                optionC.setText("");
                optionD.setText("");
                correctAnswer.setText("");
            }
        });

        finishBtn.addActionListener(e -> {
            String quizName = quizNameField.getText().trim();
            if (!quizName.isEmpty()) {
                saveInstructorQuizToFile(quizName, quizzes.get(quizName));
                saveAllQuizzesToFile();
                saveInstructorQuizzesToFile();
            }
            JOptionPane.showMessageDialog(frame, "Quiz creation/editing finished.", "Quiz Saved", JOptionPane.INFORMATION_MESSAGE);
            showInstructorDashboard();
        });

        backBtn.addActionListener(e -> showInstructorDashboard());
        exitBtn.addActionListener(e -> System.exit(0));

        frame.setContentPane(panel);
        frame.revalidate();
    }

    static void populateFields(java.util.List<Question> questions, int index, JTextField questionField, JTextField a, JTextField b, JTextField c, JTextField d, JTextField correct) {
        if (index >= 0 && index < questions.size()) {
            Question q = questions.get(index);
            questionField.setText(q.text);
            a.setText(q.a);
            b.setText(q.b);
            c.setText(q.c);
            d.setText(q.d);
            correct.setText(q.correctAnswer);
        }
    }

    static void showStudentPanel() {
        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new BorderLayout());

        JLabel nameLabel = new JLabel("Student: " + studentName, SwingConstants.CENTER);
        panel.add(nameLabel, BorderLayout.NORTH);

        Set<String> availableQuizzes = new TreeSet<>(quizzes.keySet());
        if (availableQuizzes.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No quizzes are available yet. Please check back later.", "No Quizzes", JOptionPane.INFORMATION_MESSAGE);
            showMainMenu();
            return;
        }

        JComboBox<String> quizSelector = new JComboBox<>(availableQuizzes.toArray(new String[0]));
        JButton startBtn = new JButton("Start Quiz");
        JButton backBtn = new JButton("Back to Main Menu");

        JPanel top = new JPanel();
        top.add(new JLabel("Select a Quiz:"));
        top.add(quizSelector);

        JPanel bottom = new JPanel();
        bottom.add(startBtn);
        bottom.add(backBtn);

        panel.add(top, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> showMainMenu());

        startBtn.addActionListener(e -> {
            String selectedQuiz = (String) quizSelector.getSelectedItem();
            if (selectedQuiz != null && quizzes.containsKey(selectedQuiz)) {
                if (studentCompletedQuizzes.containsKey(studentName) && studentCompletedQuizzes.get(studentName).contains(selectedQuiz)) {
                    JOptionPane.showMessageDialog(frame, "You have already completed this quiz!", "Quiz Already Taken", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    takeQuiz(selectedQuiz);
                }
            } else {
                JOptionPane.showMessageDialog(frame, "No quiz selected or quiz not found.");
            }
        });

        frame.setContentPane(panel);
        frame.revalidate();
    }

    static void takeQuiz(String quizName) {
        java.util.List<Question> questions = quizzes.get(quizName);
        if (questions == null || questions.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No questions found for this quiz.");
            return;
        }

        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        JLabel questionLabel = new JLabel();
        JRadioButton[] options = new JRadioButton[4];
        ButtonGroup group = new ButtonGroup();
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1));
        JButton nextBtn = new JButton("Next");
        JLabel feedbackLabel = new JLabel("", SwingConstants.CENTER);
        feedbackLabel.setFont(feedbackLabel.getFont().deriveFont(16f));

        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            group.add(options[i]);
            optionsPanel.add(options[i]);
        }

        JButton backToStudentPanelBtn = new JButton("Back to Student Panel");
        backToStudentPanelBtn.addActionListener(e -> showStudentPanel());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(feedbackLabel, BorderLayout.CENTER);
        
        JPanel quizNavButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        quizNavButtons.add(backToStudentPanelBtn);
        quizNavButtons.add(nextBtn);
        bottomPanel.add(quizNavButtons, BorderLayout.SOUTH);

        panel.add(questionLabel, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        int[] index = {0};
        int[] score = {0};
        java.util.List<String> studentAnswers = new java.util.ArrayList<>();
        final boolean[] answered = {false};

        showQuestion(questions.get(index[0]), questionLabel, options, group);

        nextBtn.addActionListener(e -> {
            if (!answered[0]) {
                String selected = null;
                for (int i = 0; i < 4; i++) {
                    if (options[i].isSelected()) {
                        selected = String.valueOf((char) ('A' + i));
                        break;
                    }
                }

                if (selected == null) {
                    JOptionPane.showMessageDialog(frame, "Please select an option!");
                    return;
                }

                Question currentQuestion = questions.get(index[0]);
                studentAnswers.add(selected);

                if (selected.equalsIgnoreCase(currentQuestion.correctAnswer)) {
                    score[0]++;
                    feedbackLabel.setText("✅ Correct!");
                } else {
                    feedbackLabel.setText("❌ Incorrect! Correct: " + currentQuestion.correctAnswer);
                }

                answered[0] = true;
                nextBtn.setText(index[0] == questions.size() - 1 ? "Finish" : "Next Question");
            } else {
                index[0]++;
                if (index[0] < questions.size()) {
                    showQuestion(questions.get(index[0]), questionLabel, options, group);
                    feedbackLabel.setText("");
                    nextBtn.setText("Next");
                    answered[0] = false;
                } else {
                    saveStudentAnswersToFile(quizName, questions, studentAnswers, score[0]);
                    studentCompletedQuizzes.putIfAbsent(studentName, new HashSet<>());
                    studentCompletedQuizzes.get(studentName).add(quizName);
                    saveStudentCompletedQuizzesToFile();
                    showQuizSummary(questions, studentAnswers, score[0]);
                }
            }
        });

        frame.setContentPane(panel);
        frame.revalidate();
    }

    static void showQuestion(Question q, JLabel label, JRadioButton[] options, ButtonGroup group) {
        label.setText("<html><b>" + q.text + "</b></html>");
        options[0].setText("A. " + q.a);
        options[1].setText("B. " + q.b);
        options[2].setText("C. " + q.c);
        options[3].setText("D. " + q.d);
        group.clearSelection();
    }

    /**
     * Displays a summary of the completed quiz, including score and correct/incorrect answers.
     * The layout is aligned using BoxLayout for better visual organization, and the
     * correct answer is now aligned with the user's answer for each question.
     * The entire content panel is also centered for better margins.
     * @param questions The list of questions in the quiz.
     * @param studentAnswers The student's answers.
     * @param score The student's final score.
     */
    static void showQuizSummary(java.util.List<Question> questions, java.util.List<String> studentAnswers, int score) {
        frame.getContentPane().removeAll();

        // Create a parent panel with GridBagLayout to center the main content panel
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(245, 245, 245)); // Light background for the outer panel

        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS));
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50)); // Padding inside the white content area
        mainContentPanel.setBackground(Color.WHITE); // White background for the content area

        JLabel scoreLabel = new JLabel("<html>🎉 Quiz completed! Your score: " + score + "/" + questions.size() + "</html>");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 22));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Keep score centered
        mainContentPanel.add(scoreLabel);
        mainContentPanel.add(Box.createVerticalStrut(25));

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String userAnswer = studentAnswers.get(i);
            boolean isCorrect = userAnswer.equalsIgnoreCase(q.correctAnswer);

            // Create a dedicated panel for each question's details
            JPanel questionDetailPanel = new JPanel();
            questionDetailPanel.setLayout(new BoxLayout(questionDetailPanel, BoxLayout.Y_AXIS));
            questionDetailPanel.setAlignmentX(Component.LEFT_ALIGNMENT); // Align this panel to the left within mainContentPanel
            questionDetailPanel.setOpaque(false); // Inherit background from mainContentPanel

            JLabel questionTextLabel = new JLabel("<html><b>Q" + (i + 1) + ": " + q.text + "</b></html>");
            questionTextLabel.setFont(new Font("Arial", Font.BOLD, 14));
            questionTextLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // Align question text to the left
            questionDetailPanel.add(questionTextLabel);

            JLabel userAnswerLabel = new JLabel("<html>Your answer: " + userAnswer + " "
                                            + (isCorrect ? "<span style='color:green;'>&#10004; Correct</span>" : "<span style='color:red;'>&#10008; Incorrect</span>")
                                            + "</html>"); // <--- Corrected HTML tag wrapping
            userAnswerLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            userAnswerLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); // Indent "Your answer"
            userAnswerLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // Align "Your answer" to the left
            questionDetailPanel.add(userAnswerLabel);

            JLabel correctAnswerLabel = new JLabel("<html>Correct answer: " + q.correctAnswer + "</html>"); // Added HTML tag wrapping for consistency
            correctAnswerLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            correctAnswerLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); // Indent "Correct answer"
            correctAnswerLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // Align "Correct answer" to the left
            questionDetailPanel.add(correctAnswerLabel);

            mainContentPanel.add(questionDetailPanel);
            mainContentPanel.add(Box.createVerticalStrut(15)); // Space between questions
        }

        mainContentPanel.add(Box.createVerticalStrut(20));

        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.setFont(new Font("Arial", Font.BOLD, 16));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        backBtn.addActionListener(e -> showMainMenu());
        mainContentPanel.add(backBtn);

        // Wrap mainContentPanel in a JScrollPane
        JScrollPane scrollPane = new JScrollPane(mainContentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false); // Make scroll pane transparent
        scrollPane.getViewport().setOpaque(false); // Make viewport transparent

        // Add the scroll pane to the outer panel, which is using GridBagLayout for centering
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH; // Allow it to grow and fill the outer panel

        // Add padding around the scroll pane to create an "outer margin"
        gbc.insets = new Insets(20, 20, 20, 20); // Top, Left, Bottom, Right padding

        outerPanel.add(scrollPane, gbc);

        frame.setContentPane(outerPanel);
        frame.revalidate();
        frame.setSize(780, 680); // Slightly larger frame for even better margin appearance
        frame.setLocationRelativeTo(null);
    }

    /**
     * New method to show students who have completed a specific quiz.
     * @param quizName The name of the quiz selected by the instructor.
     */
    static void showStudentAnswersForQuiz(String quizName) {
        frame.getContentPane().removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Student Answers for Quiz: " + quizName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);

        DefaultListModel<String> studentListModel = new DefaultListModel<>();
        // Find all student answer files for this quiz
        File currentDir = new File(".");
        File[] files = currentDir.listFiles((dir, name) -> name.startsWith("answers_") && name.endsWith("_" + quizName + ".txt"));

        Map<String, String> studentAnswerFiles = new HashMap<>(); // studentName -> fileName
        if (files != null) {
            // Sort student names alphabetically
            java.util.List<String> studentNames = new java.util.ArrayList<>();
            for (File file : files) {
                String fileName = file.getName();
                String studentIdentifier = fileName.substring("answers_".length(), fileName.length() - ("_" + quizName + ".txt").length());
                studentNames.add(studentIdentifier);
                studentAnswerFiles.put(studentIdentifier, fileName);
            }
            Collections.sort(studentNames); // Sort the student names

            for (String student : studentNames) {
                studentListModel.addElement(student);
            }
        }

        if (studentListModel.isEmpty()) {
            panel.add(new JLabel("No students have completed this quiz yet.", SwingConstants.CENTER), BorderLayout.CENTER);
            
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            JButton backBtn = new JButton("Back to Dashboard");
            backBtn.addActionListener(e -> showInstructorDashboard());
            bottomPanel.add(backBtn);
            panel.add(bottomPanel, BorderLayout.SOUTH);

            frame.setContentPane(panel);
            frame.revalidate();
            frame.setSize(600, 300);
            frame.setLocationRelativeTo(null);
            return;
        }

        JList<String> studentList = new JList<>(studentListModel);
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(studentList);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton viewDetailsBtn = new JButton("View Selected Student's Answers");
        JButton backBtn = new JButton("Back to Dashboard");

        // Adjust button size for this panel too for consistency if desired
        Dimension viewDetailsButtonSize = new Dimension(250, 35);
        viewDetailsBtn.setPreferredSize(viewDetailsButtonSize);
        backBtn.setPreferredSize(new Dimension(180, 35));

        viewDetailsBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));


        viewDetailsBtn.addActionListener(e -> {
            String selectedStudent = studentList.getSelectedValue();
            if (selectedStudent != null) {
                String fileName = studentAnswerFiles.get(selectedStudent);
                if (fileName != null) {
                    displayStudentDetailedAnswers(fileName, selectedStudent, quizName);
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a student to view their answers.", "No Student Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> showInstructorDashboard());

        buttonPanel.add(viewDetailsBtn);
        buttonPanel.add(backBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        frame.setContentPane(panel);
        frame.revalidate();
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);
    }

    /**
     * Displays the detailed answers of a specific student for a given quiz.
     * @param fileName The path to the student's answer file.
     * @param studentName The name of the student.
     * @param quizName The name of the quiz.
     */
    static void displayStudentDetailedAnswers(String fileName, String studentName, String quizName) {
        frame.getContentPane().removeAll();
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(245, 245, 245));

        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS));
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        mainContentPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("<html><b>Answers for " + studentName + " on Quiz: " + quizName + "</b></html>");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainContentPanel.add(titleLabel);
        mainContentPanel.add(Box.createVerticalStrut(25));

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            StringBuilder currentQuestionDetails = new StringBuilder();
            boolean firstScoreLineProcessed = false; // Flag to ensure score is handled once

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) { // End of a question block
                    if (currentQuestionDetails.length() > 0) {
                        JLabel questionDetailLabel = new JLabel("<html>" + currentQuestionDetails.toString().replace("\n", "<br>") + "</html>");
                        questionDetailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                        questionDetailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        mainContentPanel.add(questionDetailLabel);
                        mainContentPanel.add(Box.createVerticalStrut(15));
                        currentQuestionDetails = new StringBuilder(); // Reset for next question
                    }
                } else {
                    if (line.startsWith("Score:") && !firstScoreLineProcessed) {
                        JLabel scoreLabel = new JLabel("<html>" + line + "</html>");
                        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
                        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                        mainContentPanel.add(scoreLabel);
                        mainContentPanel.add(Box.createVerticalStrut(10));
                        firstScoreLineProcessed = true; // Mark as processed
                    } else if (line.startsWith("Your Answer:")) {
                        currentQuestionDetails.append("&nbsp;&nbsp;&nbsp;&nbsp;").append(line).append("\n"); // Indent
                    } else if (line.startsWith("Correct Answer:")) {
                        currentQuestionDetails.append("&nbsp;&nbsp;&nbsp;&nbsp;").append(line).append("\n"); // Indent
                    } else if (!line.startsWith("Student:") && !line.startsWith("Quiz:") && !line.startsWith("Score:")) { // Ignore initial header lines and subsequent score lines
                        currentQuestionDetails.append(line).append("\n");
                    }
                }
            }
            // Add the last question if the file doesn't end with a blank line
            if (currentQuestionDetails.length() > 0) {
                JLabel questionDetailLabel = new JLabel("<html>" + currentQuestionDetails.toString().replace("\n", "<br>") + "</html>");
                questionDetailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                questionDetailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                mainContentPanel.add(questionDetailLabel);
                mainContentPanel.add(Box.createVerticalStrut(15));
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error reading student answers: " + e.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            showStudentAnswersForQuiz(quizName); // Go back to the student list for this quiz
            return;
        }

        mainContentPanel.add(Box.createVerticalStrut(20));
        JButton backBtn = new JButton("Back to Student List");
        backBtn.setFont(new Font("Arial", Font.BOLD, 16));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> showStudentAnswersForQuiz(quizName));
        mainContentPanel.add(backBtn);

        JScrollPane scrollPane = new JScrollPane(mainContentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(20, 20, 20, 20);

        outerPanel.add(scrollPane, gbc);
        frame.setContentPane(outerPanel);
        frame.revalidate();
        frame.setSize(800, 700);
        frame.setLocationRelativeTo(null);
    }


    // --- File Operations and Data Loading/Saving ---

    static void saveInstructorQuizToFile(String quizName, java.util.List<Question> questions) {
        try (PrintWriter writer = new PrintWriter("quiz_" + quizName + ".txt")) {
            for (Question q : questions) {
                writer.println("Q: " + q.text);
                writer.println("A: " + q.a);
                writer.println("B: " + q.b);
                writer.println("C: " + q.c);
                writer.println("D: " + q.d);
                writer.println("Correct: " + q.correctAnswer);
                writer.println();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving quiz to text file: " + e.getMessage());
        }
    }

    static void saveStudentAnswersToFile(String quizName, java.util.List<Question> questions, java.util.List<String> answers, int score) {
        try (PrintWriter writer = new PrintWriter("answers_" + studentName + "_" + quizName + ".txt")) {
            writer.println("Student: " + studentName);
            writer.println("Quiz: " + quizName);
            writer.println("Score: " + score + "/" + questions.size());
            writer.println();

            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                String a = answers.get(i);
                writer.println("Q: " + q.text);
                writer.println("Your Answer: " + a);
                writer.println("Correct Answer: " + q.correctAnswer);
                writer.println();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving student answers: " + e.getMessage());
        }
    }

    static void saveAllQuizzesToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("quizzes.ser"))) {
            oos.writeObject(quizzes);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving quizzes: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static void loadAllQuizzesFromFile() {
        File file = new File("quizzes.ser");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                quizzes = (Map<String, java.util.List<Question>>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error loading quizzes: " + e.getMessage());
            }
        }
    }

    static void saveStudentCompletedQuizzesToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("studentCompletedQuizzes.ser"))) {
            oos.writeObject(studentCompletedQuizzes);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving student completed quizzes: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static void loadStudentCompletedQuizzesFromFile() {
        File file = new File("studentCompletedQuizzes.ser");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                studentCompletedQuizzes = (Map<String, Set<String>>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error loading student completed quizzes: " + e.getMessage());
            }
        }
    }

    static void saveInstructorCredentialsToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("instructorCredentials.ser"))) {
            oos.writeObject(instructorCredentials);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving instructor credentials: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static void loadInstructorCredentialsFromFile() {
        File file = new File("instructorCredentials.ser");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                instructorCredentials = (Map<String, String>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error loading instructor credentials: " + e.getMessage());
            }
        }
    }

    static void saveStudentCredentialsToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("studentCredentials.ser"))) {
            oos.writeObject(studentCredentials);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving student credentials: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static void loadStudentCredentialsFromFile() {
        File file = new File("studentCredentials.ser");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                studentCredentials = (Map<String, String>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error loading student credentials: " + e.getMessage());
            }
        }
    }

    static void saveInstructorQuizzesToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("instructorQuizzes.ser"))) {
            oos.writeObject(instructorQuizzes);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving instructor quiz mapping: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static void loadInstructorQuizzesFromFile() {
        File file = new File("instructorQuizzes.ser");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                instructorQuizzes = (Map<String, Set<String>>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error loading instructor quiz mapping: " + e.getMessage());
            }
        }
    }

    static class Question implements Serializable {
        String text, a, b, c, d, correctAnswer;

        public Question(String text, String a, String b, String c, String d, String correctAnswer) {
            this.text = text;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.correctAnswer = correctAnswer;
        }
    }
}