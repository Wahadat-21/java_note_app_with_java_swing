import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class NoteApp extends JFrame {
    private DefaultListModel<Note> noteListModel;
    private JList<Note> noteList;
    private JTextPane noteEditor;
    private JTextArea notePreview;
    private JLabel statusLabel;
    private File notesFolder;
    private SimpleDateFormat dateFormat;
    
    private JButton boldBtn, italicBtn, underlineBtn;
    private JComboBox<String> fontSizeCombo;
    private JComboBox<String> fontFamilyCombo;
    private JButton colorBtn;
    private JButton bulletListBtn, numberedListBtn;
    
    private static final String APP_NAME = "FullNote - Note Taking App";
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(236, 240, 241);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    
    public NoteApp() {
        super(APP_NAME);
        initializeApp();
        setupUI();
        loadNotes();
        setVisible(true);
    }
    
    private void initializeApp() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        // Create notes directory if it doesn't exist
        notesFolder = new File(System.getProperty("user.home"), "FullNotes");
        if (!notesFolder.exists()) {
            notesFolder.mkdir();
        }
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        noteListModel = new DefaultListModel<>();
    }
    
    private void setupUI() {
        // Main layout
        setLayout(new BorderLayout(5, 5));
        
        // Create menu bar
        createMenuBar();
        
        // Create toolbar
        createToolbar();
        
        // Main content panel
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setDividerLocation(300);
        mainSplitPane.setResizeWeight(0.3);
        
        // Left panel - Note list
        JPanel leftPanel = createLeftPanel();
        mainSplitPane.setLeftComponent(leftPanel);
        
        // Right panel - Editor and Preview
        JPanel rightPanel = createRightPanel();
        mainSplitPane.setRightComponent(rightPanel);
        
        add(mainSplitPane, BorderLayout.CENTER);
        
        // Status bar
        statusLabel = new JLabel(" Ready | Notes: 0");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        add(statusLabel, BorderLayout.SOUTH);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        
        JMenuItem newNoteItem = new JMenuItem("New Note", KeyEvent.VK_N);
        newNoteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newNoteItem.addActionListener(e -> createNewNote());
        
        JMenuItem openItem = new JMenuItem("Open", KeyEvent.VK_O);
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        openItem.addActionListener(e -> openNote());
        
        JMenuItem saveItem = new JMenuItem("Save", KeyEvent.VK_S);
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveNote());
        
        JMenuItem deleteItem = new JMenuItem("Delete", KeyEvent.VK_D);
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        deleteItem.addActionListener(e -> deleteNote());
        
        JMenuItem exportItem = new JMenuItem("Export as Text", KeyEvent.VK_E);
        exportItem.addActionListener(e -> exportNote());
        
        JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newNoteItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(deleteItem);
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);
        
        JMenuItem cutItem = new JMenuItem("Cut", KeyEvent.VK_T);
        cutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        cutItem.addActionListener(e -> noteEditor.cut());
        
        JMenuItem copyItem = new JMenuItem("Copy", KeyEvent.VK_C);
        copyItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        copyItem.addActionListener(e -> noteEditor.copy());
        
        JMenuItem pasteItem = new JMenuItem("Paste", KeyEvent.VK_P);
        pasteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        pasteItem.addActionListener(e -> noteEditor.paste());
        
        JMenuItem findItem = new JMenuItem("Find", KeyEvent.VK_F);
        findItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        findItem.addActionListener(e -> showFindDialog());
        
        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(findItem);
        
        // Format menu
        JMenu formatMenu = new JMenu("Format");
        formatMenu.setMnemonic(KeyEvent.VK_O);
        
        JMenuItem fontItem = new JMenuItem("Font", KeyEvent.VK_F);
        fontItem.addActionListener(e -> showFontDialog());
        
        JMenuItem bgColorItem = new JMenuItem("Background Color", KeyEvent.VK_B);
        bgColorItem.addActionListener(e -> changeEditorBackground());
        
        formatMenu.add(fontItem);
        formatMenu.add(bgColorItem);
        
        // View menu
        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);
        
        JCheckBoxMenuItem previewItem = new JCheckBoxMenuItem("Show Preview", true);
        previewItem.addActionListener(e -> notePreview.setVisible(previewItem.isSelected()));
        
        viewMenu.add(previewItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(formatMenu);
        menuBar.add(viewMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createToolbar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(PRIMARY_COLOR);
        
        // New Note button
        JButton newBtn = createToolbarButton("New", "new.png");
        newBtn.addActionListener(e -> createNewNote());
        toolBar.add(newBtn);
        
        // Save button
        JButton saveBtn = createToolbarButton("Save", "save.png");
        saveBtn.addActionListener(e -> saveNote());
        toolBar.add(saveBtn);
        
        toolBar.addSeparator();
        
        // Formatting buttons
        boldBtn = createToolbarButton("B", "bold.png");
        boldBtn.addActionListener(e -> applyStyle(StyleConstants.Bold, !StyleConstants.isBold(getCurrentStyle())));
        
        italicBtn = createToolbarButton("I", "italic.png");
        italicBtn.addActionListener(e -> applyStyle(StyleConstants.Italic, !StyleConstants.isItalic(getCurrentStyle())));
        
        underlineBtn = createToolbarButton("U", "underline.png");
        underlineBtn.addActionListener(e -> applyStyle(StyleConstants.Underline, !StyleConstants.isUnderline(getCurrentStyle())));
        
        toolBar.add(boldBtn);
        toolBar.add(italicBtn);
        toolBar.add(underlineBtn);
        
        toolBar.addSeparator();
        
        // Font family combo
        fontFamilyCombo = new JComboBox<>(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames());
        fontFamilyCombo.setMaximumSize(new Dimension(150, 30));
        fontFamilyCombo.addActionListener(e -> changeFontFamily());
        toolBar.add(new JLabel("Font:"));
        toolBar.add(fontFamilyCombo);
        
        // Font size combo
        fontSizeCombo = new JComboBox<>(new String[]{"8", "9", "10", "11", "12", "14", "16", "18", "20", "24", "28", "36", "48"});
        fontSizeCombo.setSelectedItem("12");
        fontSizeCombo.setMaximumSize(new Dimension(80, 30));
        fontSizeCombo.addActionListener(e -> changeFontSize());
        toolBar.add(new JLabel("Size:"));
        toolBar.add(fontSizeCombo);
        
        // Color button
        colorBtn = createToolbarButton("Color", "color.png");
        colorBtn.addActionListener(e -> changeTextColor());
        toolBar.add(colorBtn);
        
        toolBar.addSeparator();
        
        // List buttons
        bulletListBtn = createToolbarButton("•", "bullet.png");
        bulletListBtn.addActionListener(e -> insertBullet());
        
        numberedListBtn = createToolbarButton("1.", "numbered.png");
        numberedListBtn.addActionListener(e -> insertNumberedList());
        
        toolBar.add(bulletListBtn);
        toolBar.add(numberedListBtn);
        
        toolBar.add(Box.createHorizontalGlue());
        
        // Search field
        JTextField searchField = new JTextField(20);
        searchField.setMaximumSize(new Dimension(200, 30));
        searchField.setToolTipText("Search notes...");
        searchField.addActionListener(e -> searchNotes(searchField.getText()));
        toolBar.add(new JLabel("Search:"));
        toolBar.add(searchField);
        
        add(toolBar, BorderLayout.NORTH);
    }
    
    private JButton createToolbarButton(String text, String iconName) {
        JButton button = new JButton(text);
        button.setToolTipText(text);
        button.setFocusable(false);
        button.setBackground(SECONDARY_COLOR);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.setBackground(SECONDARY_COLOR);
        
        // Title
        JLabel titleLabel = new JLabel("Your Notes");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Note list with custom renderer
        noteList = new JList<>(noteListModel);
        noteList.setCellRenderer(new NoteListRenderer());
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedNote();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(noteList);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        
        JButton newNoteBtn = new JButton("New Note");
        newNoteBtn.setBackground(ACCENT_COLOR);
        newNoteBtn.setForeground(Color.WHITE);
        newNoteBtn.addActionListener(e -> createNewNote());
        
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(Color.RED);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteNote());
        
        buttonPanel.add(newNoteBtn);
        buttonPanel.add(deleteBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Editor panel
        JPanel editorPanel = new JPanel(new BorderLayout());
        editorPanel.setBorder(BorderFactory.createTitledBorder("Editor"));
        
        noteEditor = new JTextPane();
        noteEditor.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane editorScroll = new JScrollPane(noteEditor);
        editorScroll.setPreferredSize(new Dimension(400, 400));
        
        editorPanel.add(editorScroll, BorderLayout.CENTER);
        
        // Preview panel
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder("Preview"));
        
        notePreview = new JTextArea();
        notePreview.setEditable(false);
        notePreview.setFont(new Font("Monospaced", Font.PLAIN, 12));
        notePreview.setLineWrap(true);
        notePreview.setWrapStyleWord(true);
        JScrollPane previewScroll = new JScrollPane(notePreview);
        previewScroll.setPreferredSize(new Dimension(400, 200));
        
        previewPanel.add(previewScroll, BorderLayout.CENTER);
        
        // Create split pane for editor and preview
        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editorPanel, previewPanel);
        verticalSplit.setDividerLocation(500);
        verticalSplit.setResizeWeight(0.7);
        
        panel.add(verticalSplit, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void createNewNote() {
        String title = JOptionPane.showInputDialog(this, "Enter note title:", "New Note", JOptionPane.PLAIN_MESSAGE);
        if (title != null && !title.trim().isEmpty()) {
            Note note = new Note(title.trim(), "", new Date());
            noteListModel.addElement(note);
            noteList.setSelectedIndex(noteListModel.size() - 1);
            noteEditor.setText("");
            notePreview.setText("");
            updateStatus();
        }
    }
    
    private void saveNote() {
        Note selectedNote = noteList.getSelectedValue();
        if (selectedNote != null) {
            selectedNote.setContent(noteEditor.getText());
            selectedNote.setLastModified(new Date());
            
            // Save to file
            try {
                File noteFile = new File(notesFolder, selectedNote.getId() + ".txt");
                try (PrintWriter writer = new PrintWriter(new FileWriter(noteFile))) {
                    writer.println("TITLE:" + selectedNote.getTitle());
                    writer.println("DATE:" + dateFormat.format(selectedNote.getCreatedDate()));
                    writer.println("MODIFIED:" + dateFormat.format(selectedNote.getLastModified()));
                    writer.println("---CONTENT---");
                    writer.println(selectedNote.getContent());
                }
                
                // Update list display
                noteList.repaint();
                updatePreview();
                updateStatus();
                JOptionPane.showMessageDialog(this, "Note saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving note: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No note selected!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void loadNotes() {
        File[] noteFiles = notesFolder.listFiles((dir, name) -> name.endsWith(".txt"));
        
        if (noteFiles != null) {
            for (File file : noteFiles) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String title = "";
                    Date createdDate = new Date();
                    Date modifiedDate = new Date();
                    StringBuilder content = new StringBuilder();
                    String line;
                    boolean inContent = false;
                    
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("TITLE:")) {
                            title = line.substring(6);
                        } else if (line.startsWith("DATE:")) {
                            try {
                                createdDate = dateFormat.parse(line.substring(5));
                            } catch (Exception e) {
                                createdDate = new Date();
                            }
                        } else if (line.startsWith("MODIFIED:")) {
                            try {
                                modifiedDate = dateFormat.parse(line.substring(9));
                            } catch (Exception e) {
                                modifiedDate = new Date();
                            }
                        } else if (line.equals("---CONTENT---")) {
                            inContent = true;
                        } else if (inContent) {
                            content.append(line).append("\n");
                        }
                    }
                    
                    Note note = new Note(title, content.toString(), createdDate);
                    note.setLastModified(modifiedDate);
                    note.setId(file.getName().replace(".txt", ""));
                    noteListModel.addElement(note);
                    
                } catch (IOException ex) {
                    System.err.println("Error loading note: " + ex.getMessage());
                }
            }
        }
        
        updateStatus();
    }
    
    private void loadSelectedNote() {
        Note selectedNote = noteList.getSelectedValue();
        if (selectedNote != null) {
            noteEditor.setText(selectedNote.getContent());
            updatePreview();
            
            // Update formatting toolbar
            updateFormattingButtons();
        }
    }
    
    private void deleteNote() {
        Note selectedNote = noteList.getSelectedValue();
        if (selectedNote != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Delete note: " + selectedNote.getTitle() + "?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Delete file
                File noteFile = new File(notesFolder, selectedNote.getId() + ".txt");
                if (noteFile.exists()) {
                    noteFile.delete();
                }
                
                // Remove from list
                noteListModel.removeElement(selectedNote);
                noteEditor.setText("");
                notePreview.setText("");
                updateStatus();
            }
        }
    }
    
    private void openNote() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }
            
            public String getDescription() {
                return "Text Files (*.txt)";
            }
        });
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
                String title = file.getName().replace(".txt", "");
                
                Note note = new Note(title, content, new Date());
                noteListModel.addElement(note);
                noteList.setSelectedIndex(noteListModel.size() - 1);
                
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportNote() {
        Note selectedNote = noteList.getSelectedValue();
        if (selectedNote != null) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(selectedNote.getTitle() + ".txt"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    writer.println("Note: " + selectedNote.getTitle());
                    writer.println("Created: " + dateFormat.format(selectedNote.getCreatedDate()));
                    writer.println("Modified: " + dateFormat.format(selectedNote.getLastModified()));
                    writer.println("\n" + selectedNote.getContent());
                    
                    JOptionPane.showMessageDialog(this, "Note exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error exporting note: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void searchNotes(String query) {
        if (query == null || query.trim().isEmpty()) {
            noteList.setModel(noteListModel);
            return;
        }
        
        DefaultListModel<Note> filteredModel = new DefaultListModel<>();
        for (int i = 0; i < noteListModel.size(); i++) {
            Note note = noteListModel.get(i);
            if (note.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                note.getContent().toLowerCase().contains(query.toLowerCase())) {
                filteredModel.addElement(note);
            }
        }
        
        noteList.setModel(filteredModel);
    }
    
    private void updatePreview() {
        Note selectedNote = noteList.getSelectedValue();
        if (selectedNote != null) {
            String content = noteEditor.getText();
            // Remove HTML tags for preview
            String plainText = content.replaceAll("<[^>]*>", "");
            notePreview.setText(plainText);
        }
    }
    
    private void updateStatus() {
        int totalNotes = noteListModel.size();
        int selectedIndex = noteList.getSelectedIndex();
        String status = String.format(" Total Notes: %d | Selected: %d", totalNotes, selectedIndex + 1);
        statusLabel.setText(status);
    }
    
    // Formatting methods
    private AttributeSet getCurrentStyle() {
        return noteEditor.getCharacterAttributes();
    }
    
    private void applyStyle(Object style, boolean set) {
        StyledDocument doc = noteEditor.getStyledDocument();
        int start = noteEditor.getSelectionStart();
        int end = noteEditor.getSelectionEnd();
        
        if (start == end) {
            // No selection, apply to current position
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setBold(attrs, set);
            doc.setCharacterAttributes(start, 1, attrs, false);
        } else {
            // Apply to selection
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            if (style == StyleConstants.Bold) {
                StyleConstants.setBold(attrs, set);
            } else if (style == StyleConstants.Italic) {
                StyleConstants.setItalic(attrs, set);
            } else if (style == StyleConstants.Underline) {
                StyleConstants.setUnderline(attrs, set);
            }
            doc.setCharacterAttributes(start, end - start, attrs, false);
        }
        
        noteEditor.requestFocus();
    }
    
    private void updateFormattingButtons() {
        AttributeSet attrs = getCurrentStyle();
        boldBtn.setSelected(StyleConstants.isBold(attrs));
        italicBtn.setSelected(StyleConstants.isItalic(attrs));
        underlineBtn.setSelected(StyleConstants.isUnderline(attrs));
    }
    
    private void changeFontFamily() {
        String fontFamily = (String) fontFamilyCombo.getSelectedItem();
        StyledDocument doc = noteEditor.getStyledDocument();
        int start = noteEditor.getSelectionStart();
        int end = noteEditor.getSelectionEnd();
        
        if (start != end) {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setFontFamily(attrs, fontFamily);
            doc.setCharacterAttributes(start, end - start, attrs, false);
        }
        noteEditor.requestFocus();
    }
    
    private void changeFontSize() {
        String sizeStr = (String) fontSizeCombo.getSelectedItem();
        int fontSize = Integer.parseInt(sizeStr);
        StyledDocument doc = noteEditor.getStyledDocument();
        int start = noteEditor.getSelectionStart();
        int end = noteEditor.getSelectionEnd();
        
        if (start != end) {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setFontSize(attrs, fontSize);
            doc.setCharacterAttributes(start, end - start, attrs, false);
        }
        noteEditor.requestFocus();
    }
    
    private void changeTextColor() {
        Color color = JColorChooser.showDialog(this, "Choose Text Color", Color.BLACK);
        if (color != null) {
            StyledDocument doc = noteEditor.getStyledDocument();
            int start = noteEditor.getSelectionStart();
            int end = noteEditor.getSelectionEnd();
            
            if (start != end) {
                SimpleAttributeSet attrs = new SimpleAttributeSet();
                StyleConstants.setForeground(attrs, color);
                doc.setCharacterAttributes(start, end - start, attrs, false);
            }
        }
        noteEditor.requestFocus();
    }
    
    private void changeEditorBackground() {
        Color color = JColorChooser.showDialog(this, "Choose Background Color", noteEditor.getBackground());
        if (color != null) {
            noteEditor.setBackground(color);
        }
    }
    
    private void insertBullet() {
        insertAtCaret("• ");
    }
    
    private void insertNumberedList() {
        insertAtCaret("1. ");
    }
    
    private void insertAtCaret(String text) {
        try {
            int pos = noteEditor.getCaretPosition();
            noteEditor.getDocument().insertString(pos, text, null);
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }
    
    private void showFindDialog() {
        JDialog findDialog = new JDialog(this, "Find", false);
        findDialog.setLayout(new FlowLayout());
        
        JTextField findField = new JTextField(20);
        JButton findBtn = new JButton("Find");
        
        findBtn.addActionListener(e -> {
            String text = findField.getText();
            if (!text.isEmpty()) {
                findInEditor(text);
            }
        });
        
        findDialog.add(new JLabel("Find:"));
        findDialog.add(findField);
        findDialog.add(findBtn);
        findDialog.pack();
        findDialog.setLocationRelativeTo(this);
        findDialog.setVisible(true);
    }
    
    private void findInEditor(String text) {
        String content = noteEditor.getText();
        int index = content.indexOf(text, noteEditor.getCaretPosition());
        
        if (index != -1) {
            noteEditor.setCaretPosition(index);
            noteEditor.moveCaretPosition(index + text.length());
            noteEditor.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this, "Text not found!", "Find", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showFontDialog() {
        Font currentFont = noteEditor.getFont();
        Font newFont = JFontChooser.showDialog(this, "Choose Font", currentFont);
        if (newFont != null) {
            noteEditor.setFont(newFont);
        }
    }
    
    // Note class
    class Note {
        private String id;
        private String title;
        private String content;
        private Date createdDate;
        private Date lastModified;
        
        public Note(String title, String content, Date createdDate) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.content = content;
            this.createdDate = createdDate;
            this.lastModified = createdDate;
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public Date getCreatedDate() { return createdDate; }
        public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
        
        public Date getLastModified() { return lastModified; }
        public void setLastModified(Date lastModified) { this.lastModified = lastModified; }
        
        @Override
        public String toString() {
            return title;
        }
    }
    
    // Custom list renderer for notes
    class NoteListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                                                     boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Note) {
                Note note = (Note) value;
                setText("<html><b>" + note.getTitle() + "</b><br><font size='2' color='gray'>" + 
                       dateFormat.format(note.getLastModified()) + "</font></html>");
                
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(index % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                    setForeground(Color.BLACK);
                }
                
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            }
            
            return this;
        }
    }
    
    // Simple Font Chooser Dialog
    static class JFontChooser {
        public static Font showDialog(Component parent, String title, Font initialFont) {
            JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(parent), title, true);
            dialog.setLayout(new BorderLayout());
            
            String[] fontFamilies = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            JList<String> fontList = new JList<>(fontFamilies);
            fontList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            
            JPanel fontSizePanel = new JPanel(new FlowLayout());
            JLabel sizeLabel = new JLabel("Size:");
            JTextField sizeField = new JTextField("12", 5);
            fontSizePanel.add(sizeLabel);
            fontSizePanel.add(sizeField);
            
            JPanel previewPanel = new JPanel(new BorderLayout());
            JLabel previewLabel = new JLabel("Preview Text");
            previewLabel.setFont(new Font("Arial", Font.PLAIN, 24));
            previewPanel.add(previewLabel, BorderLayout.CENTER);
            
            JButton okButton = new JButton("OK");
            JButton cancelButton = new JButton("Cancel");
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(okButton);
            buttonPanel.add(cancelButton);
            
            dialog.add(new JScrollPane(fontList), BorderLayout.CENTER);
            dialog.add(fontSizePanel, BorderLayout.NORTH);
            dialog.add(previewPanel, BorderLayout.SOUTH);
            dialog.add(buttonPanel, BorderLayout.EAST);
            
            final Font[] result = {initialFont};
            
            ListSelectionListener fontListener = e -> {
                if (!e.getValueIsAdjusting()) {
                    String fontName = fontList.getSelectedValue();
                    if (fontName != null) {
                        try {
                            int size = Integer.parseInt(sizeField.getText());
                            previewLabel.setFont(new Font(fontName, Font.PLAIN, size));
                        } catch (NumberFormatException ex) {
                            // Keep current size
                        }
                    }
                }
            };
            
            fontList.addListSelectionListener(fontListener);
            sizeField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
                private void update() {
                    fontListener.valueChanged(null);
                }
            });
            
            okButton.addActionListener(e -> {
                String fontName = fontList.getSelectedValue();
                if (fontName != null) {
                    try {
                        int size = Integer.parseInt(sizeField.getText());
                        result[0] = new Font(fontName, Font.PLAIN, size);
                    } catch (NumberFormatException ex) {
                        result[0] = new Font(fontName, Font.PLAIN, 12);
                    }
                }
                dialog.dispose();
            });
            
            cancelButton.addActionListener(e -> {
                result[0] = null;
                dialog.dispose();
            });
            
            dialog.setSize(400, 500);
            dialog.setLocationRelativeTo(parent);
            dialog.setVisible(true);
            
            return result[0];
        }
    }
    
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new NoteApp());
    }
}
