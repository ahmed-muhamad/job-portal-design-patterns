package com.jobportal.ui;

import com.jobportal.enums.ApplicationStatus;
import com.jobportal.factory.UserFactory;
import com.jobportal.models.*;
import com.jobportal.services.ApplicationService;
import com.jobportal.services.AuthService;
import com.jobportal.services.DataManager;
import com.jobportal.services.JobService;
import com.jobportal.strategy.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Modern Dark-Themed Job Portal UI
 */
public class FrontendSwing extends JFrame {
    private final AuthService authService = new AuthService();
    private final JobService jobService = new JobService();
    private final ApplicationService applicationService = new ApplicationService();
    private final DataManager dm = DataManager.getInstance();

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    private User currentUser;
    private ApplicantPanel applicantPanel;
    private CompanyPanel companyPanel;

    public FrontendSwing() {
        setTitle("Job Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        
        // Set system look and feel for better integration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        cardPanel.setBackground(ModernTheme.BACKGROUND_DARK);
        cardPanel.add(new LoginPanel(), "login");
        cardPanel.add(new RegisterPanel(), "register");
        applicantPanel = new ApplicantPanel();
        cardPanel.add(applicantPanel, "applicant");
        companyPanel = new CompanyPanel();
        cardPanel.add(companyPanel, "company");

        add(cardPanel);
        showLogin();
    }

    private void showLogin() {
        cards.show(cardPanel, "login");
    }

    private void showRegister() {
        cards.show(cardPanel, "register");
    }

    private void showApplicant(Applicant a) {
        this.currentUser = a;
        applicantPanel.setApplicant(a);
        applicantPanel.refreshAll();
        cards.show(cardPanel, "applicant");
    }

    private void showCompany(Company c) {
        this.currentUser = c;
        companyPanel.setCompany(c);
        companyPanel.refreshAll();
        cards.show(cardPanel, "company");
    }

    // ==================== LOGIN PANEL ====================
    class LoginPanel extends JPanel {
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JComboBox<String> typeCombo;

        public LoginPanel() {
            setLayout(new GridBagLayout());
            setBackground(ModernTheme.BACKGROUND_DARK);
            
            JPanel loginCard = ModernComponents.createCard();
            loginCard.setLayout(new GridBagLayout());
            loginCard.setPreferredSize(new Dimension(620, 520));
            loginCard.setBackground(ModernTheme.SURFACE_DARK);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(0, 30, 0, 30);
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Logo/Title
            JLabel titleLabel = ModernComponents.createLabel("Job Portal", ModernTheme.FONT_TITLE, ModernTheme.PRIMARY);
            loginCard.add(titleLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(10, 30, 40, 30);
            JLabel subtitleLabel = ModernComponents.createLabel("Sign in to your account", 
                                                               ModernTheme.FONT_SMALL, ModernTheme.TEXT_SECONDARY);
            loginCard.add(subtitleLabel, gbc);

            // Username field
            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 8, 30);
            gbc.anchor = GridBagConstraints.WEST;
            JLabel usernameLabel = ModernComponents.createLabel("Username", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            loginCard.add(usernameLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 20, 30);
            usernameField = ModernComponents.createTextField(25);
            usernameField.setPreferredSize(new Dimension(520, 40));
            loginCard.add(usernameField, gbc);

            // Password field
            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 8, 30);
            JLabel passwordLabel = ModernComponents.createLabel("Password", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            loginCard.add(passwordLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 20, 30);
            passwordField = ModernComponents.createPasswordField(25);
            passwordField.setPreferredSize(new Dimension(520, 40));
            loginCard.add(passwordField, gbc);

            // User type
            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 8, 30);
            JLabel typeLabel = ModernComponents.createLabel("Account Type", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            loginCard.add(typeLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 30, 30);
            typeCombo = ModernComponents.createComboBox(new String[]{"APPLICANT", "COMPANY"});
            typeCombo.setPreferredSize(new Dimension(520, 40));
            loginCard.add(typeCombo, gbc);

            // Buttons
            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 15, 30);
            JButton loginBtn = ModernComponents.createButton("Sign In", true);
            loginBtn.setPreferredSize(new Dimension(520, 40));
            loginBtn.addActionListener(e -> doLogin());
            loginCard.add(loginBtn, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 30, 30, 30);
            JButton registerBtn = ModernComponents.createButton("Create Account", false);
            registerBtn.setPreferredSize(new Dimension(520, 40));
            registerBtn.addActionListener(e -> showRegister());
            loginCard.add(registerBtn, gbc);

            add(loginCard);
        }

        private void doLogin() {
            String username = usernameField.getText().trim();
            String pw = new String(passwordField.getPassword());
            String selectedType = (String) typeCombo.getSelectedItem();
            
            if (username.isEmpty() || pw.isEmpty()) {
                showModernError("Please enter username and password");
                return;
            }
            
            try {
                User u = authService.login(username, pw);
                
                // Verify user type matches selection
                if (selectedType.equals("APPLICANT") && !(u instanceof Applicant)) {
                    showModernError("This account is not an applicant account");
                    return;
                } else if (selectedType.equals("COMPANY") && !(u instanceof Company)) {
                    showModernError("This account is not a company account");
                    return;
                }
                
                if (u instanceof Applicant) {
                    showApplicant((Applicant) u);
                } else if (u instanceof Company) {
                    showCompany((Company) u);
                }
            } catch (Exception ex) {
                showModernError(ex.getMessage());
            }
        }
    }

    // ==================== REGISTER PANEL ====================
    class RegisterPanel extends JPanel {
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JPasswordField confirmPasswordField;
        private JTextField emailField;
        private JTextField displayNameField;
        private JComboBox<String> typeCombo;

        public RegisterPanel() {
            setLayout(new GridBagLayout());
            setBackground(ModernTheme.BACKGROUND_DARK);
            
            JPanel registerCard = ModernComponents.createCard();
            registerCard.setLayout(new GridBagLayout());
            registerCard.setPreferredSize(new Dimension(520, 720));
            registerCard.setBackground(ModernTheme.SURFACE_DARK);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(0, 40, 0, 40);
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Logo/Title
            JLabel titleLabel = ModernComponents.createLabel("Create Account", ModernTheme.FONT_TITLE, ModernTheme.PRIMARY);
            registerCard.add(titleLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(10, 40, 30, 40);
            JLabel subtitleLabel = ModernComponents.createLabel("Join the Job Portal today", 
                                                               ModernTheme.FONT_SMALL, ModernTheme.TEXT_SECONDARY);
            registerCard.add(subtitleLabel, gbc);

            // Account Type
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            gbc.anchor = GridBagConstraints.WEST;
            JLabel typeLabel = ModernComponents.createLabel("Account Type", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(typeLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            typeCombo = ModernComponents.createComboBox(new String[]{"APPLICANT", "COMPANY"});
            typeCombo.setPreferredSize(new Dimension(420, 45));
            registerCard.add(typeCombo, gbc);

            // Username field
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            JLabel usernameLabel = ModernComponents.createLabel("Username", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(usernameLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            usernameField = ModernComponents.createTextField(25);
            usernameField.setPreferredSize(new Dimension(420, 45));
            registerCard.add(usernameField, gbc);

            // Display Name field
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            JLabel displayNameLabel = ModernComponents.createLabel("Display Name", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(displayNameLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            displayNameField = ModernComponents.createTextField(25);
            displayNameField.setPreferredSize(new Dimension(420, 45));
            registerCard.add(displayNameField, gbc);

            // Email field
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            JLabel emailLabel = ModernComponents.createLabel("Email (optional)", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(emailLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            emailField = ModernComponents.createTextField(25);
            emailField.setPreferredSize(new Dimension(420, 45));
            registerCard.add(emailField, gbc);

            // Password field
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            JLabel passwordLabel = ModernComponents.createLabel("Password", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(passwordLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            passwordField = ModernComponents.createPasswordField(25);
            passwordField.setPreferredSize(new Dimension(420, 45));
            registerCard.add(passwordField, gbc);

            // Confirm Password field
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 8, 40);
            JLabel confirmPasswordLabel = ModernComponents.createLabel("Confirm Password", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
            registerCard.add(confirmPasswordLabel, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 25, 40);
            confirmPasswordField = ModernComponents.createPasswordField(25);
            confirmPasswordField.setPreferredSize(new Dimension(420, 45));
            registerCard.add(confirmPasswordField, gbc);

            // Buttons
            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 15, 40);
            JButton createBtn = ModernComponents.createButton("Create Account", true);
            createBtn.setPreferredSize(new Dimension(420, 45));
            createBtn.addActionListener(e -> doRegister());
            registerCard.add(createBtn, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 40, 30, 40);
            JButton backBtn = ModernComponents.createButton("Back to Login", false);
            backBtn.setPreferredSize(new Dimension(420, 45));
            backBtn.addActionListener(e -> showLogin());
            registerCard.add(backBtn, gbc);

            add(registerCard);
        }

        private void doRegister() {
            String username = usernameField.getText().trim();
            String pw = new String(passwordField.getPassword());
            String confirmPw = new String(confirmPasswordField.getPassword());
            String type = (String) typeCombo.getSelectedItem();
            String email = emailField.getText().trim();
            String displayName = displayNameField.getText().trim();
            
            if (username.isEmpty() || pw.isEmpty()) {
                showModernError("Please enter username and password");
                return;
            }
            
            if (!pw.equals(confirmPw)) {
                showModernError("Passwords do not match");
                return;
            }
            
            if (displayName.isEmpty()) {
                displayName = username;
            }
            
            try {
                User u = authService.register(UserFactory.UserType.valueOf(type), username, pw, 
                                             email, displayName);
                showModernSuccess("Account created successfully!");
                if (u instanceof Applicant) showApplicant((Applicant) u);
                else showCompany((Company) u);
            } catch (Exception ex) {
                showModernError(ex.getMessage());
            }
        }
    }

    // ==================== APPLICANT PANEL ====================
    class ApplicantPanel extends JPanel {
        private Applicant applicant;
        private JTextField searchKeyword;
        private JTextField searchLocation;
        private JComboBox<String> jobTypeCombo;
        private JPanel jobsPanel;
        private JPanel savedJobsPanel;

        public ApplicantPanel() {
            setLayout(new BorderLayout());
            setBackground(ModernTheme.BACKGROUND_DARK);

            // Top bar with search and user info
            JPanel topBar = createTopBar();
            add(topBar, BorderLayout.NORTH);

            // Main content area
            JPanel mainContent = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainContent.setLayout(new BorderLayout(20, 20));
            mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Search panel
            JPanel searchPanel = createSearchPanel();
            mainContent.add(searchPanel, BorderLayout.NORTH);

            // Jobs display (split into available and saved)
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            splitPane.setBackground(ModernTheme.BACKGROUND_DARK);
            splitPane.setBorder(null);
            splitPane.setDividerLocation(700);

            jobsPanel = new JPanel();
            jobsPanel.setLayout(new BoxLayout(jobsPanel, BoxLayout.Y_AXIS));
            jobsPanel.setBackground(ModernTheme.BACKGROUND_DARK);
            JScrollPane jobsScroll = ModernComponents.createScrollPane(jobsPanel);

            JPanel leftPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            leftPanel.setLayout(new BorderLayout());
            JLabel jobsTitle = ModernComponents.createLabel("Available Jobs", ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
            leftPanel.add(jobsTitle, BorderLayout.NORTH);
            leftPanel.add(Box.createVerticalStrut(10));
            leftPanel.add(jobsScroll, BorderLayout.CENTER);

            savedJobsPanel = new JPanel();
            savedJobsPanel.setLayout(new BoxLayout(savedJobsPanel, BoxLayout.Y_AXIS));
            savedJobsPanel.setBackground(ModernTheme.BACKGROUND_DARK);
            JScrollPane savedScroll = ModernComponents.createScrollPane(savedJobsPanel);

            JPanel rightPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            rightPanel.setLayout(new BorderLayout());
            JLabel savedTitle = ModernComponents.createLabel("Saved Jobs", ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
            rightPanel.add(savedTitle, BorderLayout.NORTH);
            rightPanel.add(Box.createVerticalStrut(10));
            rightPanel.add(savedScroll, BorderLayout.CENTER);

            splitPane.setLeftComponent(leftPanel);
            splitPane.setRightComponent(rightPanel);

            mainContent.add(splitPane, BorderLayout.CENTER);
            add(mainContent, BorderLayout.CENTER);
        }

        private JPanel createTopBar() {
            JPanel topBar = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            topBar.setLayout(new BorderLayout());
            topBar.setBorder(new EmptyBorder(15, 20, 15, 20));

            JLabel welcomeLabel = ModernComponents.createLabel("Job Portal", ModernTheme.FONT_HEADING, ModernTheme.PRIMARY);
            topBar.add(welcomeLabel, BorderLayout.WEST);

            JPanel rightPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            rightPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

            // Notifications button (Observer Pattern)
            JButton notificationsBtn = ModernComponents.createButton(
                "🔔 Notifications" + (applicant != null ? " (" + applicant.getNotifications().size() + ")" : ""), false);
            notificationsBtn.addActionListener(e -> showNotificationsDialog());
            rightPanel.add(notificationsBtn);

            JButton applicationsBtn = ModernComponents.createButton("My Applications", false);
            applicationsBtn.addActionListener(e -> showMyApplicationsDialog());
            rightPanel.add(applicationsBtn);

            JButton profileBtn = ModernComponents.createButton("Profile", false);
            profileBtn.addActionListener(e -> showProfileDialog());
            rightPanel.add(profileBtn);

            JButton logoutBtn = ModernComponents.createButton("Logout", false);
            logoutBtn.addActionListener(e -> {
                currentUser = null;
                showLogin();
            });
            rightPanel.add(logoutBtn);

            topBar.add(rightPanel, BorderLayout.EAST);
            return topBar;
        }

        private JPanel createSearchPanel() {
            JPanel searchPanel = ModernComponents.createCard();
            searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));

            searchKeyword = ModernComponents.createTextField(30);
            searchKeyword.setPreferredSize(new Dimension(250, 38));
            searchLocation = ModernComponents.createTextField(25);
            searchLocation.setPreferredSize(new Dimension(200, 38));
            jobTypeCombo = ModernComponents.createComboBox(new String[]{"All Types", "Full-time", "Part-time", "Contract", "Internship"});
            jobTypeCombo.setPreferredSize(new Dimension(150, 38));

            // Strategy Pattern: Search strategy selector
            JComboBox<String> strategyCombo = ModernComponents.createComboBox(new String[]{"Default", "By Salary", "By Relevance"});
            strategyCombo.setPreferredSize(new Dimension(140, 38));
            strategyCombo.addActionListener(e -> {
                String selected = (String) strategyCombo.getSelectedItem();
                if (selected != null) {
                    switch (selected) {
                        case "By Salary":
                            jobService.setSearchStrategy(new SalaryPrioritySearchStrategy());
                            break;
                        case "By Relevance":
                            jobService.setSearchStrategy(new RelevanceSearchStrategy());
                            break;
                        default:
                            jobService.setSearchStrategy(new DefaultSearchStrategy());
                            break;
                    }
                }
            });

            searchPanel.add(ModernComponents.createLabel("Keyword:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            searchPanel.add(searchKeyword);
            searchPanel.add(ModernComponents.createLabel("Location:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            searchPanel.add(searchLocation);
            searchPanel.add(ModernComponents.createLabel("Type:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            searchPanel.add(jobTypeCombo);
            searchPanel.add(ModernComponents.createLabel("Sort:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            searchPanel.add(strategyCombo);

            JButton searchBtn = ModernComponents.createButton("Search", true);
            searchBtn.addActionListener(e -> doSearch());
            searchPanel.add(searchBtn);

            JButton clearBtn = ModernComponents.createButton("Clear", false);
            clearBtn.addActionListener(e -> {
                searchKeyword.setText("");
                searchLocation.setText("");
                jobTypeCombo.setSelectedIndex(0);
                strategyCombo.setSelectedIndex(0);
                jobService.setSearchStrategy(new DefaultSearchStrategy());
                refreshAll();
            });
            searchPanel.add(clearBtn);

            return searchPanel;
        }

        public void setApplicant(Applicant a) {
            this.applicant = a;
        }

        public void refreshAll() {
            // Refresh saved jobs
            savedJobsPanel.removeAll();
            for (String jid : applicant.getSavedJobIds()) {
                Job j = jobService.getJobById(jid);
                if (j != null && j.isActive()) {
                    savedJobsPanel.add(createJobCard(j, true));
                    savedJobsPanel.add(Box.createVerticalStrut(10));
                }
            }
            savedJobsPanel.revalidate();
            savedJobsPanel.repaint();

            // Refresh available jobs
            jobsPanel.removeAll();
            List<Job> allJobs = jobService.getAllJobs();
            for (Job j : allJobs) {
                if (j.isActive()) {
                    jobsPanel.add(createJobCard(j, false));
                    jobsPanel.add(Box.createVerticalStrut(10));
                }
            }
            jobsPanel.revalidate();
            jobsPanel.repaint();
        }

        private void doSearch() {
            String k = searchKeyword.getText().trim();
            String loc = searchLocation.getText().trim();
            String jt = (String) jobTypeCombo.getSelectedItem();
            if (jt != null && (jt.isEmpty() || jt.equals("All Types"))) jt = null;
            
            List<Job> results = jobService.search(k, loc, jt, 0, 0);
            
            jobsPanel.removeAll();
            if (results.isEmpty()) {
                JLabel noResults = ModernComponents.createLabel("No jobs found matching your criteria", 
                                                               ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
                jobsPanel.add(noResults);
            } else {
                for (Job j : results) {
                    if (j.isActive()) {
                        jobsPanel.add(createJobCard(j, false));
                        jobsPanel.add(Box.createVerticalStrut(10));
                    }
                }
            }
            jobsPanel.revalidate();
            jobsPanel.repaint();
        }

        private JPanel createJobCard(Job job, boolean isSaved) {
            JPanel card = ModernComponents.createCard();
            card.setLayout(new BorderLayout(15, 10));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Add hover effect
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(ModernTheme.SURFACE_ELEVATED);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(ModernTheme.SURFACE_DARK);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    showJobDetailsDialog(job);
                }
            });

            // Left: Job info
            JPanel infoPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setOpaque(false);

            JLabel titleLabel = ModernComponents.createLabel(job.getTitle(), ModernTheme.FONT_SUBHEADING, ModernTheme.TEXT_PRIMARY);
            infoPanel.add(titleLabel);
            infoPanel.add(Box.createVerticalStrut(5));

            JLabel companyLabel = ModernComponents.createLabel(job.getCompanyName(), ModernTheme.FONT_BODY, ModernTheme.PRIMARY);
            infoPanel.add(companyLabel);
            infoPanel.add(Box.createVerticalStrut(8));

            String details = String.format("📍 %s  •  💼 %s  •  💰 $%.0f - $%.0f", 
                                         job.getLocation() != null ? job.getLocation() : "Remote",
                                         job.getJobType() != null ? job.getJobType() : "Full-time",
                                         job.getMinSalary(), job.getMaxSalary());
            JLabel detailsLabel = ModernComponents.createLabel(details, ModernTheme.FONT_SMALL, ModernTheme.TEXT_SECONDARY);
            infoPanel.add(detailsLabel);

            card.add(infoPanel, BorderLayout.CENTER);

            // Right: Action buttons
            JPanel actionPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            actionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            actionPanel.setOpaque(false);

            if (isSaved) {
                JButton unsaveBtn = ModernComponents.createButton("Remove", false);
                unsaveBtn.addActionListener(e -> {
                    applicant.unsaveJob(job.getId());
                    dm.saveToFile();
                    refreshAll();
                });
                actionPanel.add(unsaveBtn);
            } else {
                JButton saveBtn = ModernComponents.createButton("Save", false);
                saveBtn.addActionListener(e -> {
                    applicant.saveJob(job.getId());
                    dm.saveToFile();
                    refreshAll();
                    showModernSuccess("Job saved!");
                });
                actionPanel.add(saveBtn);
            }

            JButton applyBtn = ModernComponents.createButton("Apply", true);
            applyBtn.addActionListener(e -> {
                showApplyDialog(job);
            });
            actionPanel.add(applyBtn);

            card.add(actionPanel, BorderLayout.EAST);

            return card;
        }

        private void showJobDetailsDialog(Job job) {
            JDialog dialog = new JDialog(FrontendSwing.this, "Job Details", true);
            dialog.setSize(700, 600);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Title section
            JPanel headerPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
            
            JLabel titleLabel = ModernComponents.createLabel(job.getTitle(), ModernTheme.FONT_TITLE, ModernTheme.TEXT_PRIMARY);
            headerPanel.add(titleLabel);
            headerPanel.add(Box.createVerticalStrut(5));
            
            JLabel companyLabel = ModernComponents.createLabel(job.getCompanyName(), ModernTheme.FONT_HEADING, ModernTheme.PRIMARY);
            headerPanel.add(companyLabel);
            headerPanel.add(Box.createVerticalStrut(15));

            mainPanel.add(headerPanel, BorderLayout.NORTH);

            // Details
            JTextArea detailsArea = ModernComponents.createTextArea(20, 50);
            detailsArea.setEditable(false);
            StringBuilder sb = new StringBuilder();
            sb.append("📍 Location: ").append(job.getLocation() != null ? job.getLocation() : "Remote").append("\n");
            sb.append("💼 Type: ").append(job.getJobType() != null ? job.getJobType() : "Full-time").append("\n");
            sb.append("💰 Salary: $").append(String.format("%.0f - %.0f", job.getMinSalary(), job.getMaxSalary())).append("\n\n");
            sb.append("Description:\n").append(job.getDescription() != null ? job.getDescription() : "No description provided").append("\n\n");
            if (job.getResponsibilities() != null && !job.getResponsibilities().isEmpty()) {
                sb.append("Responsibilities:\n").append(job.getResponsibilities()).append("\n\n");
            }
            if (job.getQualifications() != null && !job.getQualifications().isEmpty()) {
                sb.append("Qualifications:\n").append(job.getQualifications()).append("\n");
            }
            detailsArea.setText(sb.toString());
            
            JScrollPane scrollPane = ModernComponents.createScrollPane(detailsArea);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            // Observer Pattern: Subscribe/Unsubscribe button
            boolean isSubscribed = applicant.getSavedJobIds().contains(job.getId());
            JButton subscribeBtn = ModernComponents.createButton(
                isSubscribed ? "🔔 Unsubscribe" : "🔔 Subscribe to Updates", false);
            subscribeBtn.addActionListener(e -> {
                if (applicant.getSavedJobIds().contains(job.getId())) {
                    jobService.unsubscribeApplicantFromJob(applicant, job.getId());
                    applicant.unsaveJob(job.getId());
                    showModernSuccess("Unsubscribed from job updates");
                } else {
                    jobService.subscribeApplicantToJob(applicant, job.getId());
                    applicant.saveJob(job.getId());
                    showModernSuccess("You'll be notified of any job updates!");
                }
                dm.saveToFile();
                dialog.dispose();
                refreshAll();
            });
            buttonPanel.add(subscribeBtn);
            
            JButton applyBtn = ModernComponents.createButton("Apply Now", true);
            applyBtn.addActionListener(e -> {
                dialog.dispose();
                showApplyDialog(job);
            });
            buttonPanel.add(applyBtn);
            
            JButton closeBtn = ModernComponents.createButton("Close", false);
            closeBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showApplyDialog(Job job) {
            String resume = applicant.getProfile().getResumeText();
            if (resume == null || resume.isEmpty()) {
                resume = showModernTextInput("Please paste your resume:", "");
                if (resume == null || resume.isEmpty()) return;
            }
            
            try {
                applicationService.applyToJob(applicant, job.getId(), resume);
                showModernSuccess("Application submitted successfully!");
            } catch (Exception ex) {
                showModernError(ex.getMessage());
            }
        }

        private void showProfileDialog() {
            JDialog dialog = new JDialog(FrontendSwing.this, "Edit Profile", true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel formPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

            // Summary
            formPanel.add(ModernComponents.createLabel("Summary:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField summaryField = ModernComponents.createTextField(40);
            summaryField.setText(applicant.getProfile().getSummary());
            summaryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(summaryField);
            formPanel.add(Box.createVerticalStrut(20));

            // Resume
            formPanel.add(ModernComponents.createLabel("Resume:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextArea resumeArea = ModernComponents.createTextArea(15, 40);
            resumeArea.setText(applicant.getProfile().getResumeText());
            JScrollPane scrollPane = ModernComponents.createScrollPane(resumeArea);
            formPanel.add(scrollPane);

            mainPanel.add(formPanel, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton saveBtn = ModernComponents.createButton("Save", true);
            saveBtn.addActionListener(e -> {
                applicant.getProfile().setSummary(summaryField.getText());
                applicant.getProfile().setResumeText(resumeArea.getText());
                dm.saveToFile();
                showModernSuccess("Profile updated!");
                dialog.dispose();
            });
            buttonPanel.add(saveBtn);
            
            JButton cancelBtn = ModernComponents.createButton("Cancel", false);
            cancelBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(cancelBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showNotificationsDialog() {
            JDialog dialog = new JDialog(FrontendSwing.this, "Notifications", true);
            dialog.setSize(700, 500);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel titleLabel = ModernComponents.createLabel("Your Notifications", ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
            mainPanel.add(titleLabel, BorderLayout.NORTH);

            // Notifications list
            JPanel notifPanel = new JPanel();
            notifPanel.setLayout(new BoxLayout(notifPanel, BoxLayout.Y_AXIS));
            notifPanel.setBackground(ModernTheme.BACKGROUND_DARK);

            List<String> notifications = applicant.getNotifications();
            if (notifications.isEmpty()) {
                JLabel emptyLabel = ModernComponents.createLabel("No notifications yet", 
                    ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
                notifPanel.add(emptyLabel);
            } else {
                for (int i = notifications.size() - 1; i >= 0; i--) { // Show newest first
                    String notif = notifications.get(i);
                    JPanel notifCard = ModernComponents.createCard();
                    notifCard.setLayout(new BorderLayout());
                    notifCard.setBorder(new EmptyBorder(10, 15, 10, 15));
                    notifCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                    
                    JTextArea notifText = new JTextArea(notif);
                    notifText.setWrapStyleWord(true);
                    notifText.setLineWrap(true);
                    notifText.setEditable(false);
                    notifText.setOpaque(false);
                    notifText.setForeground(ModernTheme.TEXT_PRIMARY);
                    notifText.setFont(ModernTheme.FONT_BODY);
                    notifCard.add(notifText, BorderLayout.CENTER);
                    
                    notifPanel.add(notifCard);
                    notifPanel.add(Box.createVerticalStrut(10));
                }
            }

            JScrollPane scrollPane = ModernComponents.createScrollPane(notifPanel);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton clearBtn = ModernComponents.createButton("Clear All", false);
            clearBtn.addActionListener(e -> {
                applicant.getNotifications().clear();
                dm.saveToFile();
                showModernSuccess("All notifications cleared");
                dialog.dispose();
                refreshAll(); // Refresh to update notification count
            });
            buttonPanel.add(clearBtn);
            
            JButton closeBtn = ModernComponents.createButton("Close", true);
            closeBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showMyApplicationsDialog() {
            JDialog dialog = new JDialog(FrontendSwing.this, "My Applications", true);
            dialog.setSize(800, 600);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JLabel titleLabel = ModernComponents.createLabel("My Applications", ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
            mainPanel.add(titleLabel, BorderLayout.NORTH);

            // Applications list
            JPanel appsPanel = new JPanel();
            appsPanel.setLayout(new BoxLayout(appsPanel, BoxLayout.Y_AXIS));
            appsPanel.setBackground(ModernTheme.BACKGROUND_DARK);

            List<Application> myApps = dm.getApplicationsForApplicant(applicant.getId());
            if (myApps.isEmpty()) {
                JLabel emptyLabel = ModernComponents.createLabel("You haven't applied to any jobs yet", 
                    ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
                appsPanel.add(emptyLabel);
            } else {
                for (Application app : myApps) {
                    JPanel appCard = ModernComponents.createCard();
                    appCard.setLayout(new BorderLayout(15, 10));
                    appCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
                    
                    Job job = dm.getJob(app.getJobId());
                    String jobTitle = job != null ? job.getTitle() : "Unknown Job";
                    String companyName = job != null ? job.getCompanyName() : "Unknown Company";
                    
                    JPanel infoPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
                    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
                    infoPanel.setOpaque(false);
                    
                    JLabel titleLabel2 = ModernComponents.createLabel(jobTitle, ModernTheme.FONT_SUBHEADING, ModernTheme.TEXT_PRIMARY);
                    infoPanel.add(titleLabel2);
                    infoPanel.add(Box.createVerticalStrut(5));
                    
                    JLabel companyLabel = ModernComponents.createLabel(companyName, ModernTheme.FONT_BODY, ModernTheme.PRIMARY);
                    infoPanel.add(companyLabel);
                    infoPanel.add(Box.createVerticalStrut(5));
                    
                    // Status with color coding
                    String statusText = "Status: " + app.getStatus().toString();
                    Color statusColor = ModernTheme.TEXT_SECONDARY;
                    switch (app.getStatus()) {
                        case SUBMITTED:
                            statusColor = ModernTheme.WARNING;
                            break;
                        case HIRED:
                            statusColor = ModernTheme.SUCCESS;
                            break;
                        case REJECTED:
                            statusColor = ModernTheme.ERROR;
                            break;
                    }
                    JLabel statusLabel = ModernComponents.createLabel(statusText, ModernTheme.FONT_SMALL, statusColor);
                    infoPanel.add(statusLabel);
                    
                    appCard.add(infoPanel, BorderLayout.CENTER);
                    
                    // View job button
                    JPanel actionPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
                    actionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
                    actionPanel.setOpaque(false);
                    
                    if (job != null) {
                        JButton viewJobBtn = ModernComponents.createButton("View Job", false);
                        viewJobBtn.addActionListener(e -> showJobDetailsDialog(job));
                        actionPanel.add(viewJobBtn);
                    }
                    
                    appCard.add(actionPanel, BorderLayout.EAST);
                    
                    appsPanel.add(appCard);
                    appsPanel.add(Box.createVerticalStrut(10));
                }
            }

            JScrollPane scrollPane = ModernComponents.createScrollPane(appsPanel);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            // Close button
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton closeBtn = ModernComponents.createButton("Close", true);
            closeBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }
    }

    // ==================== COMPANY PANEL ====================
    class CompanyPanel extends JPanel {
        private Company company;
        private JPanel jobsPanel;

        public CompanyPanel() {
            setLayout(new BorderLayout());
            setBackground(ModernTheme.BACKGROUND_DARK);

            // Top bar
            JPanel topBar = createTopBar();
            add(topBar, BorderLayout.NORTH);

            // Main content
            JPanel mainContent = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainContent.setLayout(new BorderLayout(20, 20));
            mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Posted jobs section
            JPanel headerPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            headerPanel.setLayout(new BorderLayout());
            
            JLabel jobsTitle = ModernComponents.createLabel("Posted Jobs", ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
            headerPanel.add(jobsTitle, BorderLayout.WEST);

            JButton postJobBtn = ModernComponents.createButton("+ Post New Job", true);
            postJobBtn.addActionListener(e -> showPostJobDialog());
            headerPanel.add(postJobBtn, BorderLayout.EAST);

            mainContent.add(headerPanel, BorderLayout.NORTH);

            // Jobs list
            jobsPanel = new JPanel();
            jobsPanel.setLayout(new BoxLayout(jobsPanel, BoxLayout.Y_AXIS));
            jobsPanel.setBackground(ModernTheme.BACKGROUND_DARK);
            JScrollPane scrollPane = ModernComponents.createScrollPane(jobsPanel);
            mainContent.add(scrollPane, BorderLayout.CENTER);

            add(mainContent, BorderLayout.CENTER);
        }

        private JPanel createTopBar() {
            JPanel topBar = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            topBar.setLayout(new BorderLayout());
            topBar.setBorder(new EmptyBorder(15, 20, 15, 20));

            JLabel welcomeLabel = ModernComponents.createLabel("Company Dashboard", ModernTheme.FONT_HEADING, ModernTheme.PRIMARY);
            topBar.add(welcomeLabel, BorderLayout.WEST);

            JPanel rightPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            rightPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

            JButton profileBtn = ModernComponents.createButton("Profile", false);
            profileBtn.addActionListener(e -> showCompanyProfileDialog());
            rightPanel.add(profileBtn);

            JButton logoutBtn = ModernComponents.createButton("Logout", false);
            logoutBtn.addActionListener(e -> {
                currentUser = null;
                showLogin();
            });
            rightPanel.add(logoutBtn);

            topBar.add(rightPanel, BorderLayout.EAST);
            return topBar;
        }

        public void setCompany(Company c) {
            this.company = c;
        }

        public void refreshAll() {
            jobsPanel.removeAll();
            for (String jid : company.getPostedJobIds()) {
                Job j = jobService.getJobById(jid);
                if (j != null) {
                    jobsPanel.add(createCompanyJobCard(j));
                    jobsPanel.add(Box.createVerticalStrut(10));
                }
            }
            jobsPanel.revalidate();
            jobsPanel.repaint();
        }

        private JPanel createCompanyJobCard(Job job) {
            JPanel card = ModernComponents.createCard();
            card.setLayout(new BorderLayout(15, 10));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

            // Job info
            JPanel infoPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setOpaque(false);

            JLabel titleLabel = ModernComponents.createLabel(job.getTitle(), ModernTheme.FONT_SUBHEADING, ModernTheme.TEXT_PRIMARY);
            infoPanel.add(titleLabel);
            infoPanel.add(Box.createVerticalStrut(5));

            String statusText = job.isActive() ? "✅ Active" : "❌ Inactive";
            Color statusColor = job.isActive() ? ModernTheme.ACCENT : ModernTheme.ERROR;
            JLabel statusLabel = ModernComponents.createLabel(statusText, ModernTheme.FONT_BODY, statusColor);
            infoPanel.add(statusLabel);
            infoPanel.add(Box.createVerticalStrut(8));

            String details = String.format("📍 %s  •  💼 %s  •  💰 $%.0f - $%.0f", 
                                         job.getLocation() != null ? job.getLocation() : "Remote",
                                         job.getJobType() != null ? job.getJobType() : "Full-time",
                                         job.getMinSalary(), job.getMaxSalary());
            JLabel detailsLabel = ModernComponents.createLabel(details, ModernTheme.FONT_SMALL, ModernTheme.TEXT_SECONDARY);
            infoPanel.add(detailsLabel);

            card.add(infoPanel, BorderLayout.CENTER);

            // Action buttons
            JPanel actionPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            actionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            actionPanel.setOpaque(false);

            JButton viewAppsBtn = ModernComponents.createButton("Applications", true);
            viewAppsBtn.addActionListener(e -> showApplicationsDialog(job));
            actionPanel.add(viewAppsBtn);

            JButton editBtn = ModernComponents.createButton("Edit", false);
            editBtn.addActionListener(e -> showEditJobDialog(job));
            actionPanel.add(editBtn);

            JButton deleteBtn = ModernComponents.createButton("Delete", false);
            deleteBtn.setForeground(ModernTheme.ERROR);
            deleteBtn.addActionListener(e -> {
                if (showModernConfirm("Are you sure you want to delete this job?")) {
                    jobService.removeJob(company, job.getId());
                    dm.saveToFile();
                    refreshAll();
                    showModernSuccess("Job deleted!");
                }
            });
            actionPanel.add(deleteBtn);

            card.add(actionPanel, BorderLayout.EAST);

            return card;
        }

        private void showPostJobDialog() {
            JDialog dialog = new JDialog(FrontendSwing.this, "Post New Job", true);
            dialog.setSize(700, 650);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel formPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

            // Title
            formPanel.add(ModernComponents.createLabel("Job Title:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField titleField = ModernComponents.createTextField(40);
            titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(titleField);
            formPanel.add(Box.createVerticalStrut(15));

            // Location
            formPanel.add(ModernComponents.createLabel("Location:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField locationField = ModernComponents.createTextField(40);
            locationField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(locationField);
            formPanel.add(Box.createVerticalStrut(15));

            // Type
            formPanel.add(ModernComponents.createLabel("Job Type:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JComboBox<String> typeCombo = ModernComponents.createComboBox(new String[]{"Full-time", "Part-time", "Contract", "Internship"});
            typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(typeCombo);
            formPanel.add(Box.createVerticalStrut(15));

            // Salary
            JPanel salaryPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            salaryPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
            salaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            salaryPanel.add(ModernComponents.createLabel("Min Salary:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            JTextField minSalaryField = ModernComponents.createTextField(10);
            salaryPanel.add(minSalaryField);
            salaryPanel.add(ModernComponents.createLabel("Max Salary:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            JTextField maxSalaryField = ModernComponents.createTextField(10);
            salaryPanel.add(maxSalaryField);
            formPanel.add(salaryPanel);
            formPanel.add(Box.createVerticalStrut(15));

            // Description
            formPanel.add(ModernComponents.createLabel("Description:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextArea descArea = ModernComponents.createTextArea(10, 40);
            JScrollPane scrollPane = ModernComponents.createScrollPane(descArea);
            formPanel.add(scrollPane);

            mainPanel.add(formPanel, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton postBtn = ModernComponents.createButton("Post Job", true);
            postBtn.addActionListener(e -> {
                try {
                    double minSal = Double.parseDouble(minSalaryField.getText().trim());
                    double maxSal = Double.parseDouble(maxSalaryField.getText().trim());
                    
                    Job j = jobService.postJob(titleField.getText(), company, locationField.getText(),
                                              descArea.getText(), (String) typeCombo.getSelectedItem(),
                                              minSal, maxSal);
                    dm.saveToFile();
                    refreshAll();
                    showModernSuccess("Job posted successfully!");
                    dialog.dispose();
                } catch (NumberFormatException ex) {
                    showModernError("Please enter valid salary amounts");
                }
            });
            buttonPanel.add(postBtn);
            
            JButton cancelBtn = ModernComponents.createButton("Cancel", false);
            cancelBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(cancelBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showEditJobDialog(Job job) {
            JDialog dialog = new JDialog(FrontendSwing.this, "Edit Job", true);
            dialog.setSize(700, 650);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel formPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

            // Pre-populate fields
            formPanel.add(ModernComponents.createLabel("Job Title:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField titleField = ModernComponents.createTextField(40);
            titleField.setText(job.getTitle());
            titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(titleField);
            formPanel.add(Box.createVerticalStrut(15));

            formPanel.add(ModernComponents.createLabel("Location:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField locationField = ModernComponents.createTextField(40);
            locationField.setText(job.getLocation());
            locationField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(locationField);
            formPanel.add(Box.createVerticalStrut(15));

            formPanel.add(ModernComponents.createLabel("Job Type:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JComboBox<String> typeCombo = ModernComponents.createComboBox(new String[]{"Full-time", "Part-time", "Contract", "Internship"});
            typeCombo.setSelectedItem(job.getJobType());
            typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(typeCombo);
            formPanel.add(Box.createVerticalStrut(15));

            JPanel salaryPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            salaryPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
            salaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            salaryPanel.add(ModernComponents.createLabel("Min Salary:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            JTextField minSalaryField = ModernComponents.createTextField(10);
            minSalaryField.setText(String.valueOf((int) job.getMinSalary()));
            salaryPanel.add(minSalaryField);
            salaryPanel.add(ModernComponents.createLabel("Max Salary:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            JTextField maxSalaryField = ModernComponents.createTextField(10);
            maxSalaryField.setText(String.valueOf((int) job.getMaxSalary()));
            salaryPanel.add(maxSalaryField);
            formPanel.add(salaryPanel);
            formPanel.add(Box.createVerticalStrut(15));

            formPanel.add(ModernComponents.createLabel("Description:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextArea descArea = ModernComponents.createTextArea(10, 40);
            descArea.setText(job.getDescription());
            JScrollPane scrollPane = ModernComponents.createScrollPane(descArea);
            formPanel.add(scrollPane);

            mainPanel.add(formPanel, BorderLayout.CENTER);

            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton saveBtn = ModernComponents.createButton("Save Changes", true);
            saveBtn.addActionListener(e -> {
                try {
                    job.setTitle(titleField.getText());
                    job.setLocation(locationField.getText());
                    job.setJobType((String) typeCombo.getSelectedItem());
                    job.setMinSalary(Double.parseDouble(minSalaryField.getText().trim()));
                    job.setMaxSalary(Double.parseDouble(maxSalaryField.getText().trim()));
                    job.setDescription(descArea.getText());
                    jobService.editJob(job);
                    dm.saveToFile();
                    refreshAll();
                    showModernSuccess("Job updated successfully!");
                    dialog.dispose();
                } catch (NumberFormatException ex) {
                    showModernError("Please enter valid salary amounts");
                }
            });
            buttonPanel.add(saveBtn);
            
            JButton cancelBtn = ModernComponents.createButton("Cancel", false);
            cancelBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(cancelBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showApplicationsDialog(Job job) {
            JDialog dialog = new JDialog(FrontendSwing.this, "Applications for " + job.getTitle(), true);
            dialog.setSize(800, 600);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel appsPanel = new JPanel();
            appsPanel.setLayout(new BoxLayout(appsPanel, BoxLayout.Y_AXIS));
            appsPanel.setBackground(ModernTheme.BACKGROUND_DARK);

            List<Application> apps = dm.getApplicationsForJob(job.getId());
            if (apps.isEmpty()) {
                JLabel noApps = ModernComponents.createLabel("No applications yet", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY);
                appsPanel.add(noApps);
            } else {
                for (Application app : apps) {
                    appsPanel.add(createApplicationCard(app));
                    appsPanel.add(Box.createVerticalStrut(10));
                }
            }

            JScrollPane scrollPane = ModernComponents.createScrollPane(appsPanel);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            JButton closeBtn = ModernComponents.createButton("Close", false);
            closeBtn.addActionListener(e -> dialog.dispose());
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.add(closeBtn);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private JPanel createApplicationCard(Application app) {
            JPanel card = ModernComponents.createCard();
            card.setLayout(new BorderLayout(15, 10));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

            User applicantUser = dm.getUserById(app.getApplicantId());
            String applicantName = applicantUser != null ? applicantUser.getDisplayName() : "Unknown";

            JPanel infoPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setOpaque(false);

            JLabel nameLabel = ModernComponents.createLabel(applicantName, ModernTheme.FONT_SUBHEADING, ModernTheme.TEXT_PRIMARY);
            infoPanel.add(nameLabel);
            infoPanel.add(Box.createVerticalStrut(5));

            String statusText = "Status: " + app.getStatus().toString();
            Color statusColor = ModernTheme.TEXT_SECONDARY;
            switch (app.getStatus()) {
                case SUBMITTED:
                    statusColor = ModernTheme.WARNING;
                    break;
                case HIRED:
                    statusColor = ModernTheme.SUCCESS;
                    break;
                case REJECTED:
                    statusColor = ModernTheme.ERROR;
                    break;
            }
            JLabel statusLabel = ModernComponents.createLabel(statusText, ModernTheme.FONT_SMALL, statusColor);
            infoPanel.add(statusLabel);

            card.add(infoPanel, BorderLayout.CENTER);

            JPanel actionPanel = ModernComponents.createPanel(ModernTheme.SURFACE_DARK);
            actionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            actionPanel.setOpaque(false);

            // Add Accept/Reject buttons based on status
            if (app.getStatus() == ApplicationStatus.SUBMITTED) {
                JButton acceptBtn = ModernComponents.createButton("Accept", true);
                acceptBtn.addActionListener(e -> {
                    applicationService.setApplicationStatus(app.getId(), ApplicationStatus.HIRED);
                    dm.saveToFile();
                    showModernSuccess("Application accepted!");
                    // Refresh the dialog
                    SwingUtilities.getWindowAncestor(card).dispose();
                    showApplicationsDialog(jobService.getJobById(app.getJobId()));
                });
                actionPanel.add(acceptBtn);

                JButton rejectBtn = ModernComponents.createButton("Reject", false);
                rejectBtn.addActionListener(e -> {
                    applicationService.setApplicationStatus(app.getId(), ApplicationStatus.REJECTED);
                    dm.saveToFile();
                    showModernSuccess("Application rejected");
                    // Refresh the dialog
                    SwingUtilities.getWindowAncestor(card).dispose();
                    showApplicationsDialog(jobService.getJobById(app.getJobId()));
                });
                actionPanel.add(rejectBtn);
            }

            JButton viewBtn = ModernComponents.createButton("View Resume", false);
            viewBtn.addActionListener(e -> showResumeDialog(app));
            actionPanel.add(viewBtn);

            card.add(actionPanel, BorderLayout.EAST);

            return card;
        }

        private void showResumeDialog(Application app) {
            JDialog dialog = new JDialog(FrontendSwing.this, "Resume", true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JTextArea resumeArea = ModernComponents.createTextArea(20, 50);
            resumeArea.setText(app.getResumeText());
            resumeArea.setEditable(false);
            JScrollPane scrollPane = ModernComponents.createScrollPane(resumeArea);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            JButton closeBtn = ModernComponents.createButton("Close", false);
            closeBtn.addActionListener(e -> dialog.dispose());
            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.add(closeBtn);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }

        private void showCompanyProfileDialog() {
            JDialog dialog = new JDialog(FrontendSwing.this, "Company Profile", true);
            dialog.setSize(600, 400);
            dialog.setLocationRelativeTo(FrontendSwing.this);
            
            JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JPanel formPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

            formPanel.add(ModernComponents.createLabel("Contact Email:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextField emailField = ModernComponents.createTextField(40);
            emailField.setText(company.getProfile().getContactEmail());
            emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            formPanel.add(emailField);
            formPanel.add(Box.createVerticalStrut(20));

            formPanel.add(ModernComponents.createLabel("Company Description:", ModernTheme.FONT_BODY, ModernTheme.TEXT_SECONDARY));
            formPanel.add(Box.createVerticalStrut(8));
            JTextArea descArea = ModernComponents.createTextArea(10, 40);
            descArea.setText(company.getProfile().getDescription());
            JScrollPane scrollPane = ModernComponents.createScrollPane(descArea);
            formPanel.add(scrollPane);

            mainPanel.add(formPanel, BorderLayout.CENTER);

            JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            
            JButton saveBtn = ModernComponents.createButton("Save", true);
            saveBtn.addActionListener(e -> {
                company.getProfile().setContactEmail(emailField.getText());
                company.getProfile().setDescription(descArea.getText());
                dm.saveToFile();
                showModernSuccess("Profile updated!");
                dialog.dispose();
            });
            buttonPanel.add(saveBtn);
            
            JButton cancelBtn = ModernComponents.createButton("Cancel", false);
            cancelBtn.addActionListener(e -> dialog.dispose());
            buttonPanel.add(cancelBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setContentPane(mainPanel);
            dialog.setVisible(true);
        }
    }

    // ==================== UTILITY METHODS ====================
    private void showModernError(String message) {
        UIManager.put("OptionPane.background", ModernTheme.SURFACE_DARK);
        UIManager.put("Panel.background", ModernTheme.SURFACE_DARK);
        UIManager.put("OptionPane.messageForeground", ModernTheme.TEXT_PRIMARY);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showModernSuccess(String message) {
        UIManager.put("OptionPane.background", ModernTheme.SURFACE_DARK);
        UIManager.put("Panel.background", ModernTheme.SURFACE_DARK);
        UIManager.put("OptionPane.messageForeground", ModernTheme.TEXT_PRIMARY);
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean showModernConfirm(String message) {
        UIManager.put("OptionPane.background", ModernTheme.SURFACE_DARK);
        UIManager.put("Panel.background", ModernTheme.SURFACE_DARK);
        UIManager.put("OptionPane.messageForeground", ModernTheme.TEXT_PRIMARY);
        return JOptionPane.showConfirmDialog(this, message, "Confirm", 
                                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private String showModernInput(String message, String defaultValue) {
        UIManager.put("OptionPane.background", ModernTheme.SURFACE_DARK);
        UIManager.put("Panel.background", ModernTheme.SURFACE_DARK);
        UIManager.put("OptionPane.messageForeground", ModernTheme.TEXT_PRIMARY);
        return JOptionPane.showInputDialog(this, message, defaultValue);
    }

    private String showModernTextInput(String title, String defaultValue) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = ModernComponents.createLabel(title, ModernTheme.FONT_HEADING, ModernTheme.TEXT_PRIMARY);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JTextArea textArea = ModernComponents.createTextArea(15, 50);
        textArea.setText(defaultValue);
        JScrollPane scrollPane = ModernComponents.createScrollPane(textArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        final String[] result = {null};
        
        JPanel buttonPanel = ModernComponents.createPanel(ModernTheme.BACKGROUND_DARK);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        JButton okBtn = ModernComponents.createButton("OK", true);
        okBtn.addActionListener(e -> {
            result[0] = textArea.getText();
            dialog.dispose();
        });
        buttonPanel.add(okBtn);
        
        JButton cancelBtn = ModernComponents.createButton("Cancel", false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
        
        return result[0];
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        DataManager.getInstance();
        SwingUtilities.invokeLater(() -> {
            FrontendSwing app = new FrontendSwing();
            app.setVisible(true);
        });
    }
}
