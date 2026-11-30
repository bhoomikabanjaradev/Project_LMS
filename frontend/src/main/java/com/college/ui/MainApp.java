package com.college.ui;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.prefs.Preferences;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final ApiClient apiClient = new ApiClient();
    private final ObservableList<BookDto> books = FXCollections.observableArrayList();
    private final BorderPane root = new BorderPane();
    private final VBox content = new VBox(18);
    private final Label connectionLabel = new Label("Backend: checking...");

    private final String dark = "#0b1615";
    private final String emerald = "#047857";
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        if (!showLogin()) { javafx.application.Platform.exit(); return; }
        root.getStyleClass().add("app-root");

        createSidebar();
        content.getStyleClass().add("page-content");
        root.setCenter(content);

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(
                getClass().getResource("/css/app.css").toExternalForm()
        );

        stage.setTitle("Libra | Smart Library");
        stage.setMinWidth(1050);
        stage.setMinHeight(700);
        stage.setScene(scene);

        refreshBooks();
        showDashboard();

        stage.show();
    }

    private boolean showLogin() {
        Stage loginStage = new Stage();
        loginStage.initOwner(primaryStage);
        loginStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        loginStage.setTitle("Library Management System | Sign In");
        loginStage.setMinWidth(980);
        loginStage.setMinHeight(650);

        Preferences preferences = Preferences.userNodeForPackage(MainApp.class);
        BorderPane page = new BorderPane();
        page.getStyleClass().add("login-page");

        VBox brandPanel = new VBox(18);
        brandPanel.getStyleClass().add("login-brand-panel");
        brandPanel.setAlignment(Pos.CENTER);
        brandPanel.setPadding(new Insets(45, 38, 45, 38));
        Label emblem = new Label("✺  📖  ✺");
        emblem.getStyleClass().add("login-emblem");
        Label brandTitle = new Label("Library Management\nSystem");
        brandTitle.getStyleClass().add("login-brand-title");
        brandTitle.setWrapText(true);
        brandTitle.setAlignment(Pos.CENTER);
        Label tagline = new Label("LEARN   •   BORROW   •   GROW");
        tagline.getStyleClass().add("login-tagline");
        Region brandSpacer = new Region();
        VBox.setVgrow(brandSpacer, Priority.ALWAYS);
        Label quote = new Label("“A library is not a luxury\nbut one of the necessities of life.”");
        quote.getStyleClass().add("login-quote");
        quote.setWrapText(true);
        quote.setAlignment(Pos.CENTER);
        Label brandFoot = new Label("YOUR KNOWLEDGE PARTNER");
        brandFoot.getStyleClass().add("login-brand-foot");
        brandPanel.getChildren().addAll(emblem, brandTitle, tagline, brandSpacer, quote, brandFoot);
        page.setLeft(brandPanel);

        VBox formPanel = new VBox(17);
        formPanel.getStyleClass().add("login-form-panel");
        formPanel.setAlignment(Pos.CENTER);
        formPanel.setPadding(new Insets(42, 56, 38, 56));
        formPanel.setMaxWidth(620);

        VBox heading = new VBox(7);
        heading.setAlignment(Pos.CENTER_LEFT);
        Label headingTitle = new Label("Welcome back");
        headingTitle.getStyleClass().add("login-heading");
        Label headingSub = new Label("Sign in to access your library account");
        headingSub.getStyleClass().add("login-subheading");
        heading.getChildren().addAll(headingTitle, headingSub);

        Label roleLabel = new Label("SELECT YOUR ROLE");
        roleLabel.getStyleClass().add("login-field-label");
        ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList(
                "Admin / Librarian", "Student", "Teacher"));
        role.getSelectionModel().selectFirst();
        role.setMaxWidth(Double.MAX_VALUE);
        role.getStyleClass().add("login-input");

        Label usernameLabel = new Label("USERNAME");
        usernameLabel.getStyleClass().add("login-field-label");
        TextField username = new TextField(preferences.get("lastUsername", ""));
        username.setPromptText("Enter your username");
        username.getStyleClass().add("login-input");
        username.setMaxWidth(Double.MAX_VALUE);

        Label passwordLabel = new Label("PASSWORD");
        passwordLabel.getStyleClass().add("login-field-label");
        PasswordField password = new PasswordField();
        password.setPromptText("Enter your password");
        password.getStyleClass().add("login-input");
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Enter your password");
        visiblePassword.getStyleClass().add("login-input");
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);
        visiblePassword.textProperty().bindBidirectional(password.textProperty());
        CheckBox showPassword = new CheckBox("Show password");
        showPassword.getStyleClass().add("login-check");
        showPassword.selectedProperty().addListener((obs, oldValue, selected) -> {
            password.setManaged(!selected); password.setVisible(!selected);
            visiblePassword.setManaged(selected); visiblePassword.setVisible(selected);
        });
        StackPane passwordBox = new StackPane(password, visiblePassword);
        passwordBox.setMaxWidth(Double.MAX_VALUE);

        CheckBox remember = new CheckBox("Remember username");
        remember.setSelected(!username.getText().isBlank());
        remember.getStyleClass().add("login-check");
        Hyperlink forgot = new Hyperlink("Forgot password?");
        forgot.getStyleClass().add("login-link");
        forgot.setOnAction(e -> new Alert(Alert.AlertType.INFORMATION,
                "For password reset, please contact your Library Administrator.", ButtonType.OK).showAndWait());
        HBox options = new HBox(10, remember, new Region(), forgot);
        HBox.setHgrow(options.getChildren().get(1), Priority.ALWAYS);
        options.setAlignment(Pos.CENTER_LEFT);

        Label error = new Label(" ");
        error.getStyleClass().add("login-error");
        Button signIn = new Button("SIGN IN   →");
        signIn.getStyleClass().add("login-sign-in");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setDefaultButton(true);
        signIn.setOnAction(e -> {
            if (username.getText().isBlank() || password.getText().isBlank()) {
                error.setText("Please enter both username and password.");
                return;
            }
            signIn.setDisable(true);
            error.setText("Signing in...");
            try {
                apiClient.login(username.getText().trim(), password.getText());
                String actual = apiClient.getCurrentRole() == null ? "" : apiClient.getCurrentRole().toUpperCase();
                String selected = role.getValue();
                boolean matches = selected.equals("Admin / Librarian")
                        ? actual.equals("ADMIN") || actual.equals("LIBRARIAN")
                        : selected.equalsIgnoreCase(actual);
                if (!matches) {
                    apiClient.logout();
                    error.setText("This account does not match the selected role.");
                    signIn.setDisable(false);
                    return;
                }
                if (remember.isSelected()) preferences.put("lastUsername", username.getText().trim());
                else preferences.remove("lastUsername");
                loginStage.close();
            } catch (Exception ex) {
                error.setText(ex.getMessage() == null ? "Unable to sign in. Check your details." : ex.getMessage());
                signIn.setDisable(false);
                password.clear();
            }
        });

        Label accountHelp = new Label("Need an account?  Contact your Library Administrator");
        accountHelp.getStyleClass().add("login-account-help");
        Button contact = new Button("CONTACT ADMINISTRATOR");
        contact.getStyleClass().add("login-contact");
        contact.setMaxWidth(Double.MAX_VALUE);
        contact.setOnAction(e -> new Alert(Alert.AlertType.INFORMATION,
                "Student, Teacher and Librarian accounts are created by the Library Administrator.", ButtonType.OK).showAndWait());
        Label footer = new Label("COLLEGE LIBRARY  •  SECURE ACCESS");
        footer.getStyleClass().add("login-footer");

        formPanel.getChildren().addAll(heading, new Separator(), roleLabel, role,
                usernameLabel, username, passwordLabel, passwordBox, showPassword,
                options, error, signIn, accountHelp, contact, footer);
        page.setCenter(formPanel);

        Scene loginScene = new Scene(page, 1180, 760);
        loginScene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        loginStage.setScene(loginScene);
        loginStage.setOnCloseRequest(e -> { if (apiClient.getCurrentRole() == null) { /* Login cancelled. */ } });
        loginStage.showAndWait();
        return apiClient.getCurrentRole() != null;
    }

    private void createSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(245);
        sidebar.setPadding(new Insets(26, 16, 20, 16));

        HBox brand = new HBox(11);
        brand.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("▤");
        logo.getStyleClass().add("brand-logo");

        VBox brandText = new VBox(2);
        Label brandName = new Label("library");
        brandName.getStyleClass().add("brand-name");
        Label brandSub = new Label("SMART LIBRARY");
        brandSub.getStyleClass().add("brand-subtitle");
        brandText.getChildren().addAll(brandName, brandSub);
        brand.getChildren().addAll(logo, brandText);

        Label mainMenu = sectionLabel("MAIN MENU");
        Button dashboard = navButton("▦", "Dashboard", this::showDashboard);
        Button bookCollection = navButton("▤", "Book Collection", this::showBooks);
        Button students = navButton("♙", "Students", () ->
                showStudents());
        Button teachers = navButton("♧", "Teachers", () ->
                showTeachers());

        Label services = sectionLabel("LIBRARY SERVICES");
        Button issueReturn = navButton("⇄", "Issue & Return", this::showIssueReturn);
        Button reports = navButton("▥", "Reports & Analytics", () ->
                showPlaceholder("Reports & Analytics", "Reports will be added after the library transactions are implemented."));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox helpCard = new VBox(7);
        helpCard.getStyleClass().add("help-card");
        Label helpIcon = new Label("✦");
        helpIcon.getStyleClass().add("help-icon");
        Label helpTitle = new Label("Need help?");
        helpTitle.getStyleClass().add("help-title");
        Label helpText = new Label("Manage your library with ease.");
        helpText.getStyleClass().add("help-text");
        helpCard.getChildren().addAll(helpIcon, helpTitle, helpText);

        boolean staff = "ADMIN".equals(apiClient.getCurrentRole()) || "LIBRARIAN".equals(apiClient.getCurrentRole());
        students.setVisible(staff); students.setManaged(staff);
        teachers.setVisible(staff); teachers.setManaged(staff);
        issueReturn.setVisible(staff); issueReturn.setManaged(staff);
        reports.setVisible(staff); reports.setManaged(staff);
        sidebar.getChildren().addAll(
                brand, new Region(), mainMenu, dashboard, bookCollection,
                students, teachers, new Region(), services, issueReturn,
                reports, spacer, helpCard
        );

        root.setLeft(sidebar);
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private Button navButton(String icon, String text, Runnable action) {
        Button button = new Button(icon + "    " + text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void showDashboard() {
        content.getChildren().clear();

        HBox topbar = createTopbar("Workspace", "Your library, all in one place");
        Label greeting = new Label("Welcome, " + apiClient.getCurrentDisplayName() + "! 👋");
        greeting.getStyleClass().add("page-heading");
        Label intro = new Label("Here's what's happening in your library today.");
        intro.getStyleClass().add("muted-text");

        VBox banner = new VBox(9);
        banner.getStyleClass().add("welcome-banner");
        Label bannerTitle = new Label("Welcome to your library");
        bannerTitle.getStyleClass().add("banner-title");
        Label bannerText = new Label(
                "A smarter way to organize, manage and explore knowledge."
        );
        bannerText.getStyleClass().add("banner-text");
        banner.getChildren().addAll(bannerTitle, bannerText);

        int total = books.stream().mapToInt(BookDto::getTotalCopies).sum();
        int available = books.stream().mapToInt(BookDto::getAvailableCopies).sum();
        int issued = total - available;

        HBox stats = new HBox(14,
                statCard("BOOK TITLES", String.valueOf(books.size()), "▤", "stat-blue"),
                statCard("TOTAL COPIES", String.valueOf(total), "▣", "stat-purple"),
                statCard("AVAILABLE", String.valueOf(available), "✓", "stat-green"),
                statCard("ISSUED", String.valueOf(issued), "⇧", "stat-orange")
        );
        stats.getStyleClass().add("stats-row");

        HBox section = new HBox();
        section.setAlignment(Pos.CENTER_LEFT);
        Label sectionTitle = new Label("▤   Your Book Collection");
        sectionTitle.getStyleClass().add("section-title");
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        Label count = new Label(books.size() + " book titles");
        count.getStyleClass().add("count-pill");
        section.getChildren().addAll(sectionTitle, push, count);

        TableView<BookDto> table = createBookTable();
        table.setItems(FXCollections.observableArrayList(
                books.stream().limit(5).toList()
        ));
        table.setPrefHeight(250);

        HBox lower = new HBox(14,
                infoCard("▥", "Inventory Overview",
                        "Your library currently has " + total
                                + " total copies across " + books.size() + " titles.",
                        "info-blue"),
                infoCard("✦", "Library Status",
                        available + " copies are currently available for readers.",
                        "info-green")
        );
        HBox.setHgrow(lower.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(lower.getChildren().get(1), Priority.ALWAYS);

        content.getChildren().addAll(
                topbar, greeting, intro, banner, stats, section, table, lower
        );
    }

    private HBox createTopbar(String title, String subtitle) {
        HBox topbar = new HBox(12);
        topbar.setAlignment(Pos.CENTER_LEFT);

        VBox headings = new VBox(3);
        Label heading = new Label(title);
        heading.getStyleClass().add("topbar-title");
        Label sub = new Label(subtitle);
        sub.getStyleClass().add("muted-text");
        headings.getChildren().addAll(heading, sub);

        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);

        connectionLabel.getStyleClass().add("connection-label");
        Label avatar = new Label("A");
        avatar.getStyleClass().add("avatar");
        VBox profile = new VBox(2,
                new Label(apiClient.getCurrentDisplayName() == null ? "Library User" : apiClient.getCurrentDisplayName()),
                new Label(apiClient.getCurrentRole() == null ? "" : apiClient.getCurrentRole())
        );
        profile.getStyleClass().add("profile-text");

        Button logout = new Button("Log out");
        logout.getStyleClass().add("secondary-button");
        logout.setOnAction(event -> {
            apiClient.logout();
            if (showLogin()) { refreshBooks(); showDashboard(); }
            else javafx.application.Platform.exit();
        });
        topbar.getChildren().addAll(headings, push, connectionLabel, avatar, profile, logout);
        return topbar;
    }

    private VBox statCard(String title, String value, String icon, String style) {
        VBox card = new VBox(12);
        card.getStyleClass().add("stat-card");

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().addAll("stat-icon", style);

        Label name = new Label(title);
        name.getStyleClass().add("stat-name");

        Label number = new Label(value);
        number.getStyleClass().add("stat-number");

        card.getChildren().addAll(iconLabel, name, number);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private VBox infoCard(String icon, String title, String description, String style) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("info-card", style);
        Label heading = new Label(icon + "   " + title);
        heading.getStyleClass().add("info-title");
        Label body = new Label(description);
        body.getStyleClass().add("info-body");
        body.setWrapText(true);
        card.getChildren().addAll(heading, body);
        return card;
    }

    private void showBooks() {
        content.getChildren().clear();

        HBox topbar = createTopbar("Workspace", "Your library, all in one place");
        Label heading = new Label("▤  Book Collection");
        heading.getStyleClass().add("page-heading");
        Label intro = new Label("Explore and search through your library inventory.");
        intro.getStyleClass().add("muted-text");

        TextField search = new TextField();
        search.setPromptText("Search books by title...");
        search.getStyleClass().add("search-field");
        search.setPrefWidth(360);
        search.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                books.setAll(apiClient.getBooks(newValue));
            } catch (Exception exception) {
                showError("Search failed", exception.getMessage());
            }
        });

        Button refresh = new Button("↻  Refresh");
        refresh.getStyleClass().add("secondary-button");
        refresh.setOnAction(event -> refreshBooks());

        Button add = new Button("+  Add Book");
        add.getStyleClass().add("primary-button");
        add.setOnAction(event -> openBookDialog(null));

        HBox toolbar = new HBox(10, search, refresh, add);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableView<BookDto> table = createBookTable();
        table.setItems(books);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button edit = new Button("Edit Selected");
        edit.getStyleClass().add("secondary-button");
        edit.setOnAction(event -> {
            BookDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("Select a book", "Choose a book from the table first.");
            } else {
                openBookDialog(selected);
            }
        });

        Button delete = new Button("Delete Selected");
        delete.getStyleClass().add("danger-button");
        delete.setOnAction(event -> deleteSelected(table));

        Button issue = new Button("Issue Selected");
        issue.getStyleClass().add("secondary-button");
        issue.setOnAction(event -> performBookAction(table, true));

        Button returnBook = new Button("Return Selected");
        returnBook.getStyleClass().add("secondary-button");
        returnBook.setOnAction(event -> performBookAction(table, false));

        HBox actions = new HBox(9, edit, delete, issue, returnBook);
        actions.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(topbar, heading, intro, toolbar, table, actions);
    }

    private TableView<BookDto> createBookTable() {
        TableView<BookDto> table = new TableView<>();
        table.getStyleClass().add("book-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<BookDto, String> id = new TableColumn<>("BOOK ID");
        id.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getBookId()));

        TableColumn<BookDto, String> title = new TableColumn<>("BOOK TITLE");
        title.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getTitle()));

        TableColumn<BookDto, String> author = new TableColumn<>("AUTHOR");
        author.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getAuthor()));

        TableColumn<BookDto, String> category = new TableColumn<>("CATEGORY");
        category.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));

        TableColumn<BookDto, Number> total = new TableColumn<>("TOTAL COPIES");
        total.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getTotalCopies()));

        TableColumn<BookDto, Number> available = new TableColumn<>("AVAILABLE");
        available.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getAvailableCopies()));

        table.getColumns().addAll(id, title, author, category, total, available);
        table.setPlaceholder(new Label("No books found. Add your first book."));
        return table;
    }

    private void openBookDialog(BookDto existing) {
        Dialog<BookForm> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add New Book" : "Update Book Details");
        dialog.setHeaderText(existing == null
                ? "Enter the book information below."
                : "Edit the selected book information.");

        ButtonType saveType = new ButtonType(
                existing == null ? "Add Book" : "Save Changes",
                ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField id = new TextField(existing == null ? "" : existing.getBookId());
        TextField title = new TextField(existing == null ? "" : existing.getTitle());
        TextField author = new TextField(existing == null ? "" : existing.getAuthor());
        TextField category = new TextField(existing == null ? "" : existing.getCategory());
        TextField copies = new TextField(existing == null ? "1" :
                String.valueOf(existing.getTotalCopies()));

        id.setPromptText("e.g. BK101");
        title.setPromptText("Book title");
        author.setPromptText("Author name");
        category.setPromptText("Category");
        copies.setPromptText("Number of copies");
        if (existing != null) {
            id.setDisable(true);
        }

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));
        form.addRow(0, new Label("Book ID"), id);
        form.addRow(1, new Label("Title"), title);
        form.addRow(2, new Label("Author"), author);
        form.addRow(3, new Label("Category"), category);
        form.addRow(4, new Label("Total copies"), copies);
        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button == saveType) {
                try {
                    int count = Integer.parseInt(copies.getText().trim());
                    if (id.getText().isBlank() || title.getText().isBlank()
                            || author.getText().isBlank() || category.getText().isBlank()
                            || count < 1) {
                        showInfo("Missing information",
                                "Complete every field and enter at least one copy.");
                        return null;
                    }
                    return new BookForm(
                            id.getText().trim(), title.getText().trim(),
                            author.getText().trim(), category.getText().trim(), count
                    );
                } catch (NumberFormatException exception) {
                    showInfo("Invalid copies", "Total copies must be a whole number.");
                    return null;
                }
            }
            return null;
        });

        Optional<BookForm> result = dialog.showAndWait();
        result.ifPresent(formData -> {
            try {
                if (existing == null) {
                    apiClient.addBook(formData.id, formData.title, formData.author,
                            formData.category, formData.totalCopies);
                    showInfo("Book added", "The book was added successfully.");
                } else {
                    apiClient.updateBook(formData.id, formData.title, formData.author,
                            formData.category, formData.totalCopies);
                    showInfo("Book updated", "The book details were updated.");
                }
                refreshBooks();
                showBooks();
            } catch (Exception exception) {
                showError("Unable to save book", exception.getMessage());
            }
        });
    }

    private void deleteSelected(TableView<BookDto> table) {
        BookDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a book", "Choose a book from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Book");
        confirm.setHeaderText("Delete " + selected.getTitle() + "?");
        confirm.setContentText("This action cannot be undone.");
        Optional<ButtonType> choice = confirm.showAndWait();

        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            try {
                apiClient.deleteBook(selected.getBookId());
                refreshBooks();
                showBooks();
            } catch (Exception exception) {
                showError("Unable to delete book", exception.getMessage());
            }
        }
    }

    private void performBookAction(TableView<BookDto> table, boolean issue) {
        BookDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a book", "Choose a book from the table first.");
            return;
        }
        try {
            if (issue) {
                apiClient.issueBook(selected.getBookId());
                showInfo("Book issued", selected.getTitle() + " was issued.");
            } else {
                apiClient.returnBook(selected.getBookId());
                showInfo("Book returned", selected.getTitle() + " was returned.");
            }
            refreshBooks();
            showBooks();
        } catch (Exception exception) {
            showError(issue ? "Unable to issue book" : "Unable to return book",
                    exception.getMessage());
        }
    }

    private void showIssueReturn() {
        content.getChildren().clear();
        HBox topbar = createTopbar("Workspace", "Your library, all in one place");
        Label heading = new Label("⇄  Issue & Return");
        heading.getStyleClass().add("page-heading");
        Label intro = new Label("Select a book from the collection to issue or return it.");
        intro.getStyleClass().add("muted-text");
        Button openBooks = new Button("Open Book Collection");
        openBooks.getStyleClass().add("primary-button");
        openBooks.setOnAction(event -> showBooks());
        content.getChildren().addAll(topbar, heading, intro, openBooks);
    }


    // ---------------- PHASE 5: STUDENT WORKSPACE ----------------

    private void showStudents() {
        content.getChildren().clear();
        content.getChildren().add(createTopbar("Students", "Register and manage library students"));

        Label heading = new Label("♙  Student Management");
        heading.getStyleClass().add("page-heading");
        Label intro = new Label("Add students, update their details, search records and manage registrations.");
        intro.getStyleClass().add("muted-text");

        TextField search = new TextField();
        search.setPromptText("Search by ID, name, email or registration number...");
        search.setPrefWidth(430);

        Button add = new Button("+ Add Student");
        add.getStyleClass().add("primary-button");
        Button edit = new Button("Edit Selected");
        edit.getStyleClass().add("secondary-button");
        Button delete = new Button("Delete Selected");
        delete.getStyleClass().add("danger-button");
        Button refresh = new Button("Refresh");
        refresh.getStyleClass().add("secondary-button");

        TableView<StudentDto> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
                studentColumn("STUDENT ID", StudentDto::getStudentId),
                studentColumn("NAME", StudentDto::getName),
                studentColumn("EMAIL", StudentDto::getEmail),
                studentColumn("REGISTRATION NO.", StudentDto::getRegistrationNumber),
                studentNumberColumn("SEMESTER")
        );
        table.setPlaceholder(new Label("No students registered yet."));
        Runnable load = () -> {
            try {
                List<StudentDto> data = apiClient.getStudents();
                String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
                table.setItems(FXCollections.observableArrayList(data.stream().filter(s ->
                        (safe(s.studentId) + safe(s.name) + safe(s.email)
                                + safe(s.registrationNumber)).toLowerCase().contains(q)
                ).toList()));
                connectionOnline();
            } catch (Exception ex) {
                showError("Unable to load students", ex.getMessage());
            }
        };
        search.textProperty().addListener((obs, oldValue, newValue) -> load.run());
        add.setOnAction(e -> openStudentDialog(null, load));
        edit.setOnAction(e -> {
            StudentDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) showInfo("Select a student", "Choose a student record first.");
            else openStudentDialog(selected, load);
        });
        delete.setOnAction(e -> {
            StudentDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showInfo("Select a student", "Choose a student record first."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Student");
            confirm.setHeaderText("Delete " + selected.name + "?");
            confirm.setContentText("Students with active borrowing records cannot be deleted.");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try { apiClient.deleteStudent(selected.studentId); load.run(); }
                catch (Exception ex) { showError("Unable to delete student", ex.getMessage()); }
            }
        });
        refresh.setOnAction(e -> load.run());
        HBox actions = new HBox(10, search, new Region(), add, edit, delete, refresh);
        actions.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(actions.getChildren().get(1), Priority.ALWAYS);
        VBox card = new VBox(12, actions, table);
        card.getStyleClass().add("placeholder-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        content.getChildren().addAll(heading, intro, card);
        VBox.setVgrow(card, Priority.ALWAYS);
        load.run();
    }

    private TableColumn<StudentDto, String> studentColumn(
            String title, java.util.function.Function<StudentDto, String> getter) {
        TableColumn<StudentDto, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(getter.apply(data.getValue())));
        return col;
    }

    private TableColumn<StudentDto, Number> studentNumberColumn(String title) {
        TableColumn<StudentDto, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().semester));
        return col;
    }

    private void openStudentDialog(StudentDto existing, Runnable reload) {
        Dialog<StudentDto> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Register Student" : "Update Student");
        dialog.setHeaderText("Enter student information");
        ButtonType save = new ButtonType(existing == null ? "Register" : "Save Changes", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        TextField id = new TextField(existing == null ? "" : existing.studentId);
        TextField name = new TextField(existing == null ? "" : existing.name);
        TextField email = new TextField(existing == null ? "" : existing.email);
        TextField reg = new TextField(existing == null ? "" : existing.registrationNumber);
        TextField semester = new TextField(existing == null ? "1" : String.valueOf(existing.semester));
        id.setPromptText("e.g. STU001"); name.setPromptText("Full name");
        email.setPromptText("Email address"); reg.setPromptText("Registration number");
        semester.setPromptText("1 to 12");
        if (existing != null) id.setDisable(true);
        GridPane form = dialogForm();
        form.addRow(0, new Label("Student ID"), id);
        form.addRow(1, new Label("Name"), name);
        form.addRow(2, new Label("Email"), email);
        form.addRow(3, new Label("Registration No."), reg);
        form.addRow(4, new Label("Semester"), semester);
        dialog.getDialogPane().setContent(form);
        dialog.setResultConverter(button -> {
            if (button != save) return null;
            try {
                int sem = Integer.parseInt(semester.getText().trim());
                if (id.getText().isBlank() || name.getText().isBlank() || email.getText().isBlank()
                        || reg.getText().isBlank() || sem < 1 || sem > 12)
                    throw new IllegalArgumentException("Complete all fields. Semester must be from 1 to 12.");
                StudentDto dto = new StudentDto();
                dto.studentId=id.getText().trim(); dto.name=name.getText().trim();
                dto.email=email.getText().trim(); dto.registrationNumber=reg.getText().trim(); dto.semester=sem;
                return dto;
            } catch (NumberFormatException ex) {
                showInfo("Invalid semester", "Semester must be a whole number from 1 to 12.");
                return null;
            } catch (IllegalArgumentException ex) { showInfo("Invalid details", ex.getMessage()); return null; }
        });
        dialog.showAndWait().ifPresent(dto -> {
            try { apiClient.saveStudent(dto, existing != null); reload.run();
                showInfo(existing == null ? "Student registered" : "Student updated",
                        "Student details saved successfully.");
            } catch (Exception ex) { showError("Unable to save student", ex.getMessage()); }
        });
    }

    // ---------------- PHASE 5: TEACHER WORKSPACE ----------------

    private void showTeachers() {
        content.getChildren().clear();
        content.getChildren().add(createTopbar("Teachers", "Register and manage teaching staff"));
        Label heading = new Label("♧  Teacher Management");
        heading.getStyleClass().add("page-heading");
        Label intro = new Label("Add teachers, update their details, search records and manage registrations.");
        intro.getStyleClass().add("muted-text");

        TextField search = new TextField();
        search.setPromptText("Search by ID, name, email, department or subject...");
        search.setPrefWidth(430);
        Button add = new Button("+ Add Teacher"); add.getStyleClass().add("primary-button");
        Button edit = new Button("Edit Selected"); edit.getStyleClass().add("secondary-button");
        Button delete = new Button("Delete Selected"); delete.getStyleClass().add("danger-button");
        Button refresh = new Button("Refresh"); refresh.getStyleClass().add("secondary-button");

        TableView<TeacherDto> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
                teacherColumn("TEACHER ID", TeacherDto::getTeacherId),
                teacherColumn("NAME", TeacherDto::getName),
                teacherColumn("EMAIL", TeacherDto::getEmail),
                teacherColumn("DEPARTMENT", TeacherDto::getDepartment),
                teacherColumn("SUBJECT", TeacherDto::getSubject)
        );
        table.setPlaceholder(new Label("No teachers registered yet."));
        Runnable load = () -> {
            try {
                List<TeacherDto> data = apiClient.getTeachers();
                String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
                table.setItems(FXCollections.observableArrayList(data.stream().filter(t ->
                        (safe(t.teacherId) + safe(t.name) + safe(t.email)
                                + safe(t.department) + safe(t.subject)).toLowerCase().contains(q)
                ).toList()));
                connectionOnline();
            } catch (Exception ex) { showError("Unable to load teachers", ex.getMessage()); }
        };
        search.textProperty().addListener((obs, oldValue, newValue) -> load.run());
        add.setOnAction(e -> openTeacherDialog(null, load));
        edit.setOnAction(e -> {
            TeacherDto selected=table.getSelectionModel().getSelectedItem();
            if(selected==null) showInfo("Select a teacher","Choose a teacher record first.");
            else openTeacherDialog(selected,load);
        });
        delete.setOnAction(e -> {
            TeacherDto selected=table.getSelectionModel().getSelectedItem();
            if(selected==null){showInfo("Select a teacher","Choose a teacher record first.");return;}
            Alert confirm=new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Teacher"); confirm.setHeaderText("Delete "+selected.name+"?");
            confirm.setContentText("Teachers with active borrowing records cannot be deleted.");
            if(confirm.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK){
                try{apiClient.deleteTeacher(selected.teacherId);load.run();}
                catch(Exception ex){showError("Unable to delete teacher",ex.getMessage());}
            }
        });
        refresh.setOnAction(e -> load.run());
        HBox actions=new HBox(10,search,new Region(),add,edit,delete,refresh);
        actions.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(actions.getChildren().get(1),Priority.ALWAYS);
        VBox card=new VBox(12,actions,table); card.getStyleClass().add("placeholder-card");
        VBox.setVgrow(table,Priority.ALWAYS);
        content.getChildren().addAll(heading,intro,card); VBox.setVgrow(card,Priority.ALWAYS);
        load.run();
    }

    private TableColumn<TeacherDto,String> teacherColumn(
            String title, java.util.function.Function<TeacherDto,String> getter){
        TableColumn<TeacherDto,String> col=new TableColumn<>(title);
        col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(getter.apply(data.getValue())));
        return col;
    }

    private void openTeacherDialog(TeacherDto existing, Runnable reload){
        Dialog<TeacherDto> dialog=new Dialog<>();
        dialog.setTitle(existing==null?"Register Teacher":"Update Teacher");
        dialog.setHeaderText("Enter teacher information");
        ButtonType save=new ButtonType(existing==null?"Register":"Save Changes",ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
        TextField id=new TextField(existing==null?"":existing.teacherId);
        TextField name=new TextField(existing==null?"":existing.name);
        TextField email=new TextField(existing==null?"":existing.email);
        TextField department=new TextField(existing==null?"":existing.department);
        TextField subject=new TextField(existing==null?"":existing.subject);
        id.setPromptText("e.g. TCH001"); name.setPromptText("Full name");
        email.setPromptText("Email address"); department.setPromptText("Department");
        subject.setPromptText("Subject");
        if(existing!=null)id.setDisable(true);
        GridPane form=dialogForm();
        form.addRow(0,new Label("Teacher ID"),id); form.addRow(1,new Label("Name"),name);
        form.addRow(2,new Label("Email"),email); form.addRow(3,new Label("Department"),department);
        form.addRow(4,new Label("Subject"),subject);
        dialog.getDialogPane().setContent(form);
        dialog.setResultConverter(button->{
            if(button!=save)return null;
            if(id.getText().isBlank()||name.getText().isBlank()||email.getText().isBlank()
                    ||department.getText().isBlank()||subject.getText().isBlank()){
                showInfo("Missing information","Complete every field before saving.");return null;
            }
            TeacherDto dto=new TeacherDto(); dto.teacherId=id.getText().trim();
            dto.name=name.getText().trim();dto.email=email.getText().trim();
            dto.department=department.getText().trim();dto.subject=subject.getText().trim();return dto;
        });
        dialog.showAndWait().ifPresent(dto->{
            try{apiClient.saveTeacher(dto,existing!=null);reload.run();
                showInfo(existing==null?"Teacher registered":"Teacher updated","Teacher details saved successfully.");
            }catch(Exception ex){showError("Unable to save teacher",ex.getMessage());}
        });
    }

    private GridPane dialogForm(){
        GridPane form=new GridPane();form.setHgap(12);form.setVgap(12);form.setPadding(new Insets(15));
        return form;
    }

    private String safe(String value){return value==null?"":value;}

    private void connectionOnline(){
        connectionLabel.setText("● Backend connected");
        connectionLabel.getStyleClass().remove("connection-offline");
        if(!connectionLabel.getStyleClass().contains("connection-online"))
            connectionLabel.getStyleClass().add("connection-online");
    }

    private void showPlaceholder(String title, String message) {
        content.getChildren().clear();
        HBox topbar = createTopbar("Workspace", "Your library, all in one place");
        Label heading = new Label(title);
        heading.getStyleClass().add("page-heading");
        Label description = new Label(message);
        description.getStyleClass().add("muted-text");
        VBox panel = new VBox(12, description);
        panel.getStyleClass().add("placeholder-card");
        content.getChildren().addAll(topbar, heading, panel);
    }

    private void refreshBooks() {
        try {
            books.setAll(apiClient.getBooks());
            connectionLabel.setText("● Backend connected");
            connectionLabel.getStyleClass().remove("connection-offline");
            connectionLabel.getStyleClass().add("connection-online");
        } catch (Exception exception) {
            connectionLabel.setText("● Backend not connected");
            connectionLabel.getStyleClass().remove("connection-online");
            connectionLabel.getStyleClass().add("connection-offline");
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        // JavaFX application shutdown hook.
    }

    private record BookForm(
            String id, String title, String author, String category, int totalCopies) {
    }

    public static void main(String[] args) {
        launch(args);
    }
}
