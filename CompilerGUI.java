import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;


public class CompilerGUI {
    private static final Set<String> CPP_KEYWORDS = new HashSet<>(Arrays.asList(
            "alignas", "alignof", "and", "and_eq", "asm", "atomic_cancel", "atomic_commit", "atomic_noexcept", "auto", "bitand", "bitor", "bool", "break", "case", "catch", "char", "char8_t", "char16_t", "char32_t", "class", "compl", "concept", "const", "consteval", "constexpr", "constinit", "const_cast", "continue", "co_await", "co_return", "co_yield", "decltype", "default", "delete", "do", "double", "dynamic_cast", "else", "enum", "explicit", "export", "extern", "false", "float", "for", "friend", "goto", "if", "inline", "int", "long", "mutable", "namespace", "new", "noexcept", "not", "not_eq", "nullptr", "operator", "or", "or_eq", "private", "protected", "public", "reflexpr", "register", "reinterpret_cast", "requires", "return", "short", "signed", "sizeof", "static", "static_assert", "static_cast", "struct", "switch", "synchronized", "template", "this", "thread_local", "throw", "true", "try", "typedef", "typeid", "typename", "union", "unsigned", "using", "virtual", "void", "volatile", "wchar_t", "while", "xor", "xor_eq",

            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
            "class", "const", "continue", "default", "do", "double", "else", "enum",
            "extends", "final", "finally", "float", "for", "goto", "if", "implements",
            "import", "instanceof", "int", "interface", "long", "native", "new", "package",
            "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient",
            "try", "void", "volatile", "while"
    ));

    private static Timer highlightTimer;
    private static Timer lineTimer;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CompilerGUI::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("SyCompiler Pro");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JTextPane inputArea = new JTextPane();
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 18));
        JScrollPane inputScroll = new JScrollPane(addLineNumbers(inputArea));

        inputArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounceHighlight(inputArea); }
            public void removeUpdate(DocumentEvent e) { debounceHighlight(inputArea); }
            public void changedUpdate(DocumentEvent e) { debounceHighlight(inputArea); }
        });

        JLabel inputLabel = new JLabel("📝 Code Editor");
        inputLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputPanel.add(inputScroll, BorderLayout.CENTER);

        JTextArea outputArea = new JTextArea();
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 18));
        outputArea.setEditable(false);
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(Color.GREEN);
        outputArea.setLineWrap(true);
        JScrollPane outputScroll = new JScrollPane(outputArea);

        JLabel outputLabel = new JLabel("📤 Output Box");
        outputLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel outputPanel = new JPanel(new BorderLayout(10, 10));
        outputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        outputPanel.add(outputLabel, BorderLayout.NORTH);
        outputPanel.add(outputScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputPanel, outputPanel);
        splitPane.setDividerLocation(0.5);
        splitPane.setResizeWeight(0.5);

        JButton runButton = new JButton("▶ Run");
        JButton themeButton = new JButton("🌙 Toggle Theme");
        JButton manualButton = new JButton("📘 User Manual");
        JButton clearButton = new JButton("🧹 Clear");
        JButton analyzerButton = new JButton("📊 Analyze");
        JCheckBox wrapCheck = new JCheckBox("Wrap Output");
        wrapCheck.setSelected(true);

        JLabel statusBar = new JLabel(" Ready");
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.add(clearButton);
        buttonPanel.add(wrapCheck);
        buttonPanel.add(manualButton);
        buttonPanel.add(themeButton);
        buttonPanel.add(runButton);
        buttonPanel.add(analyzerButton); 


        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.add(statusBar, BorderLayout.NORTH);

        Color lightBg = Color.WHITE;
        Color lightFg = Color.BLACK;
        Color darkBg = new Color(30, 30, 30);
        Color darkFg = Color.GREEN;
        boolean[] isDark = {true};

        themeButton.addActionListener(e -> {
            isDark[0] = !isDark[0];
            Color bg = isDark[0] ? darkBg : lightBg;
            Color fg = isDark[0] ? darkFg : lightFg;
            inputArea.setBackground(bg);
            inputArea.setForeground(fg);
            outputArea.setBackground(isDark[0] ? Color.BLACK : Color.WHITE);
            outputArea.setForeground(fg);
            debounceHighlight(inputArea);
            statusBar.setText(" Theme: " + (isDark[0] ? "Dark" : "Light"));
        });

        runButton.addActionListener(e -> {
            String code = inputArea.getText().trim();
            outputArea.setText("⏳ Running...");
            statusBar.setText(" Running code...");
            SwingWorker<Object, Void> worker = new SwingWorker<>() {
                protected Object doInBackground() throws Exception {
                    return FunctionInterpreter.execute(code);
                }

                protected void done() {
                    try {
                        Object result = get();
                        outputArea.setText("✅ Output: " + result);
                        statusBar.setText(" Executed successfully.");
                    } catch (Exception ex) {
                        outputArea.setText("❌ Error: " + ex.getMessage());
                        statusBar.setText(" Execution failed.");
                    }
                }
            };
            worker.execute();
        });
        analyzerButton.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        String funcName = inputArea.getText().trim();
        
        // Initialize data structures
        String[] tac = {};
        String[] ast = {};
        ArrayList<SymbolTableEntry> functionSymbols = new ArrayList<>(); // Only for this function
        
        // Choose the TAC, AST and symbol entries based on function name
        switch (funcName) {
            case "sy_add":
                tac = new String[] {"t1 = a", "t2 = b", "t3 = t1 + t2"};
                ast = new String[] {"   +", "  / \\", " a   b"};
                functionSymbols.add(new SymbolTableEntry(1, "sy_add", "a", "int", "local", "0x100"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_add", "b", "int", "local", "0x104"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_add", "t1", "int", "local", "0x108"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_add", "t2", "int", "local", "0x10C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_add", "t3", "int", "local", "0x110"));
                break;
                
            case "sy_subtract":
                tac = new String[] {"t1 = a", "t2 = b", "t3 = t1 - t2"};
                ast = new String[] {"   -", "  / \\", " a   b"};
                functionSymbols.add(new SymbolTableEntry(1, "sy_subtract", "a", "int", "local", "0x200"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_subtract", "b", "int", "local", "0x204"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_subtract", "t1", "int", "local", "0x208"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_subtract", "t2", "int", "local", "0x20C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_subtract", "t3", "int", "local", "0x210"));
                break;
                
            case "sy_mean":
                tac = new String[] {
                    "t1 = 0", 
                    "t1 = t1 + arr[i] (loop)", 
                    "t2 = arr.length", 
                    "t3 = t1 / t2"
                };
                ast = new String[] {
                    "     /", 
                    "    +", 
                    "   / \\", 
                    " Σ    n"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_mean", "arr", "int[]", "local", "0x300"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_mean", "i", "int", "local", "0x304"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_mean", "t1", "int", "local", "0x308"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_mean", "t2", "int", "local", "0x30C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_mean", "t3", "double", "local", "0x310"));
                break;
                
                case "sy_multiply":
                tac = new String[] {
                    "t1 = a",
                    "t2 = b",
                    "t3 = t1 * t2"
                };
                ast = new String[] {
                    "   *",
                    "  / \\",
                    " a   b"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_multiply", "a", "int", "local", "0x400"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_multiply", "b", "int", "local", "0x404"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_multiply", "t1", "int", "local", "0x408"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_multiply", "t2", "int", "local", "0x40C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_multiply", "t3", "int", "local", "0x410"));
                break;
            
            case "sy_divide":
                tac = new String[] {
                    "t1 = a",
                    "t2 = b",
                    "t3 = t1 / t2"
                };
                ast = new String[] {
                    "   /",
                    "  / \\",
                    " a   b"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_divide", "a", "double", "local", "0x500"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_divide", "b", "double", "local", "0x504"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_divide", "t1", "double", "local", "0x508"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_divide", "t2", "double", "local", "0x50C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_divide", "t3", "double", "local", "0x510"));
                break;
            
            case "sy_modulus":
                tac = new String[] {
                    "t1 = a",
                    "t2 = b",
                    "t3 = t1 % t2"
                };
                ast = new String[] {
                    "   %",
                    "  / \\",
                    " a   b"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_modulus", "a", "int", "local", "0x600"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_modulus", "b", "int", "local", "0x604"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_modulus", "t1", "int", "local", "0x608"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_modulus", "t2", "int", "local", "0x60C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_modulus", "t3", "int", "local", "0x610"));
                break;
            
            case "sy_median":
                tac = new String[] {
                    "t1 = values.length",
                    "t2 = t1 / 2",
                    "if (t1 % 2 == 1) then",
                    "   t3 = values[t2]",
                    "else",
                    "   t4 = values[t2]",
                    "   t5 = values[t2-1]",
                    "   t3 = (t4 + t5) / 2.0",
                    "endif"
                };
                ast = new String[] {
                    "       if",
                    "      /   \\",
                    "    odd?   median",
                    "    |      /   \\",
                    " [n/2]  avg   [n/2-1]"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_median", "values", "double[]", "local", "0x700"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_median", "t1", "int", "local", "0x704"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_median", "t2", "int", "local", "0x708"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_median", "t3", "double", "local", "0x70C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_median", "t4", "double", "local", "0x710"));
                functionSymbols.add(new SymbolTableEntry(6, "sy_median", "t5", "double", "local", "0x714"));
                break;
            
            case "sy_mode":
                tac = new String[] {
                    "t1 = new HashMap()",  // frequency map
                    "maxCount = 0",
                    "mode = 0.0",
                    "for each val in values:",
                    "   if (!t1.containsKey(val)) then",
                    "       t1.put(val, 1)",
                    "   else",
                    "       count = t1.get(val) + 1",
                    "       t1.put(val, count)",
                    "   endif",
                    "   if (count > maxCount) then",
                    "       maxCount = count",
                    "       mode = val",
                    "   endif",
                    "endfor"
                };
                ast = new String[] {
                    "     mode",
                    "       |",
                    "  argmax(frequency)",
                    "       |",
                    "    values"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_mode", "values", "double[]", "local", "0x800"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_mode", "t1", "HashMap", "local", "0x804"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_mode", "maxCount", "int", "local", "0x808"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_mode", "mode", "double", "local", "0x80C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_mode", "val", "double", "local", "0x810"));
                functionSymbols.add(new SymbolTableEntry(6, "sy_mode", "count", "int", "local", "0x814"));
                break;
            
            case "sy_standardDeviation":
                tac = new String[] {
                    "sum = 0.0",
                    "for each val in values:",
                    "   sum = sum + val",
                    "endfor",
                    "mean = sum / values.length",
                    "sumSq = 0.0",
                    "for each val in values:",
                    "   diff = val - mean",
                    "   sumSq = sumSq + (diff * diff)",
                    "endfor",
                    "variance = sumSq / values.length",
                    "stdDev = sqrt(variance)"
                };
                ast = new String[] {
                    "       sqrt",
                    "         |",
                    "       /",
                    "    Σ(xi - μ)² / n"
                };
                functionSymbols.add(new SymbolTableEntry(1, "sy_standardDeviation", "values", "double[]", "local", "0x900"));
                functionSymbols.add(new SymbolTableEntry(2, "sy_standardDeviation", "sum", "double", "local", "0x904"));
                functionSymbols.add(new SymbolTableEntry(3, "sy_standardDeviation", "mean", "double", "local", "0x908"));
                functionSymbols.add(new SymbolTableEntry(4, "sy_standardDeviation", "sumSq", "double", "local", "0x90C"));
                functionSymbols.add(new SymbolTableEntry(5, "sy_standardDeviation", "diff", "double", "local", "0x910"));
                functionSymbols.add(new SymbolTableEntry(6, "sy_standardDeviation", "variance", "double", "local", "0x914"));
                functionSymbols.add(new SymbolTableEntry(7, "sy_standardDeviation", "stdDev", "double", "local", "0x918"));
                functionSymbols.add(new SymbolTableEntry(8, "sy_standardDeviation", "val", "double", "local", "0x91C"));
                break;
                
            default:
                outputArea.setText("Function not found. Please enter a valid function name.");
                statusBar.setText(" Invalid function name.");
                return;
        }

        // Display TAC and AST
        StringBuilder output = new StringBuilder();
        output.append("===== Three Address Code =====\n");
        for (String line : tac) {
            output.append(line).append("\n");
        }
        
        output.append("\n===== Abstract Syntax Tree =====\n");
        for (String line : ast) {
            output.append(line).append("\n");
        }
        
        // Display only the relevant Symbol Table entries
        output.append("\n===== Function Symbol Table =====\n");
        output.append(String.format("%-5s | %-20s | %-15s | %-10s | %-10s | %-10s\n", 
            "Index", "Name (Function)", "Identifier", "Type", "Scope", "Address"));
        output.append("----------------------------------------------------------------------------\n");
        
        for (SymbolTableEntry entry : functionSymbols) {
            output.append(String.format("%-5d | %-20s | %-15s | %-10s | %-10s | %-10s\n",
                entry.index,
                entry.name,
                entry.identifier,
                entry.type,
                entry.scope,
                entry.address));
        }
        
        outputArea.setText(output.toString());
        statusBar.setText(" Function analyzed and displayed.");
    }
});

        manualButton.addActionListener(e -> {
            try {
                File pdfFile = new File("manual.pdf");
                if (pdfFile.exists()) {
                    Desktop.getDesktop().open(pdfFile);
                    statusBar.setText(" Opening manual...");
                } else {
                    JOptionPane.showMessageDialog(frame, "PDF file not found at: " + pdfFile.getAbsolutePath());
                    statusBar.setText(" Manual not found.");
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Failed to open PDF: " + ex.getMessage());
                statusBar.setText(" Manual opening error.");
            }
        });

        clearButton.addActionListener(e -> {
            inputArea.setText("");
            outputArea.setText("");
            statusBar.setText(" Cleared input and output.");
        });

        wrapCheck.addActionListener(e -> outputArea.setLineWrap(wrapCheck.isSelected()));

        frame.setVisible(true);
    }

    private static JComponent addLineNumbers(JTextPane textPane) {
        JTextArea lines = new JTextArea("1");
        lines.setBackground(new Color(230, 230, 230));
        lines.setFont(new Font("Consolas", Font.PLAIN, 18));
        lines.setEditable(false);

        textPane.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounceLineUpdate(); }
            public void removeUpdate(DocumentEvent e) { debounceLineUpdate(); }
            public void changedUpdate(DocumentEvent e) { debounceLineUpdate(); }

            private void debounceLineUpdate() {
                if (lineTimer != null && lineTimer.isRunning()) lineTimer.stop();
                lineTimer = new Timer(100, evt -> {
                    int totalLines = textPane.getDocument().getDefaultRootElement().getElementCount();
                    StringBuilder builder = new StringBuilder();
                    for (int i = 1; i <= totalLines; i++) builder.append(i).append("\n");
                    lines.setText(builder.toString());
                });
                lineTimer.setRepeats(false);
                lineTimer.start();
            }
        });

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setRowHeaderView(lines);
        return scrollPane;
    }

    private static void debounceHighlight(JTextPane textPane) {
        if (highlightTimer != null && highlightTimer.isRunning()) highlightTimer.stop();
        highlightTimer = new Timer(150, e -> highlightSyntax(textPane));
        highlightTimer.setRepeats(false);
        highlightTimer.start();
    }

    private static void highlightSyntax(JTextPane textPane) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();
                Style defaultStyle = StyleContext.getDefaultStyleContext().getStyle(StyleContext.DEFAULT_STYLE);
                Style keywordStyle = doc.addStyle("Keyword", null);
                StyleConstants.setForeground(keywordStyle, Color.BLUE);

                doc.setCharacterAttributes(0, doc.getLength(), defaultStyle, true);
                String text = textPane.getText();

                Pattern pattern = Pattern.compile("\\b(" + String.join("|", CPP_KEYWORDS) + ")\\b");
                Matcher matcher = pattern.matcher(text);
                while (matcher.find()) {
                    doc.setCharacterAttributes(matcher.start(), matcher.end() - matcher.start(), keywordStyle, false);
                }
            } catch (Exception ignored) {
            }
        });
    }
}