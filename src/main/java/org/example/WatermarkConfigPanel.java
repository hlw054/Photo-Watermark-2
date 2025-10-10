package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.List;

public class WatermarkConfigPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private JPanel textWatermarkPanel;
    private JPanel imageWatermarkPanel;
    
    // 文本水印相关组件
    private JTextField textField;
    private JComboBox<String> fontComboBox;
    private JSpinner fontSizeSpinner;
    private JCheckBox boldCheckBox;
    private JCheckBox italicCheckBox;
    private JSlider opacitySlider;
    private JButton colorButton;
    private JButton applyButton;
    
    // 当前选中的颜色
    private Color selectedColor;
    
    // 水印数据模型
    private TextWatermark textWatermark;
    
    // 预览画布引用
    private ImagePreviewCanvas previewCanvas;

    public WatermarkConfigPanel(ImagePreviewCanvas previewCanvas) {
        this.previewCanvas = previewCanvas;
        this.textWatermark = new TextWatermark();
        this.selectedColor = Color.BLACK;
        
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "水印设置"));
        setPreferredSize(new Dimension(250, 0));
        
        // 初始化组件
        initComponents();
        
        // 添加事件监听器
        addEventListeners();
    }

    private void initComponents() {
        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 创建文本水印面板
        textWatermarkPanel = createTextWatermarkPanel();
        
        // 创建图片水印面板（占位符）
        imageWatermarkPanel = createImageWatermarkPanel();
        
        // 添加选项卡
        tabbedPane.addTab("文本水印", textWatermarkPanel);
        tabbedPane.addTab("图片水印", imageWatermarkPanel);
        
        // 添加到主面板
        add(tabbedPane, BorderLayout.CENTER);
        
        // 添加应用按钮
        JPanel buttonPanel = new JPanel();
        applyButton = new JButton("应用水印");
        applyButton.setPreferredSize(new Dimension(120, 30));
        buttonPanel.add(applyButton);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createTextWatermarkPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // 文本输入
        panel.add(createLabeledComponent("文本内容:", createTextField()));
        panel.add(Box.createVerticalStrut(10));
        
        // 字体选择
        panel.add(createLabeledComponent("字体:", createFontComboBox()));
        panel.add(Box.createVerticalStrut(10));
        
        // 字体大小
        panel.add(createLabeledComponent("字号:", createFontSizeSpinner()));
        panel.add(Box.createVerticalStrut(10));
        
        // 粗体和斜体
        panel.add(createStylePanel());
        panel.add(Box.createVerticalStrut(10));
        
        // 颜色选择
        panel.add(createLabeledComponent("颜色:", createColorButton()));
        panel.add(Box.createVerticalStrut(10));
        
        // 透明度
        panel.add(createOpacityPanel());
        
        // 添加垂直胶水以填充剩余空间
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }

    private JPanel createImageWatermarkPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel placeholderLabel = new JLabel("图片水印功能将在后续实现");
        placeholderLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeholderLabel.setForeground(Color.GRAY);
        
        panel.add(Box.createVerticalGlue());
        panel.add(placeholderLabel);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }

    private JTextField createTextField() {
        textField = new JTextField(15);
        textField.setText("Watermark");
        return textField;
    }

    private JComboBox<String> createFontComboBox() {
        // 获取系统可用字体
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] fontNames = ge.getAvailableFontFamilyNames();
        List<String> sortedFonts = Arrays.asList(fontNames);
        // 过滤掉中文字体，只保留常用英文字体
        List<String> commonFonts = Arrays.asList(
                "Arial", "Arial Black", "Calibri", "Cambria", "Comic Sans MS",
                "Courier New", "Georgia", "Impact", "Lucida Console",
                "Microsoft YaHei", "SimHei", "SimSun", "Times New Roman", "Verdana"
        );
        
        // 创建组合框，使用常用字体
        fontComboBox = new JComboBox<>(commonFonts.toArray(new String[0]));
        fontComboBox.setSelectedItem("Arial");
        return fontComboBox;
    }

    private JSpinner createFontSizeSpinner() {
        SpinnerNumberModel model = new SpinnerNumberModel(24, 8, 120, 1);
        fontSizeSpinner = new JSpinner(model);
        JComponent editor = fontSizeSpinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JSpinner.DefaultEditor spinnerEditor = (JSpinner.DefaultEditor) editor;
            spinnerEditor.getTextField().setColumns(3);
        }
        return fontSizeSpinner;
    }

    private JPanel createStylePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        boldCheckBox = new JCheckBox("粗体");
        italicCheckBox = new JCheckBox("斜体");
        panel.add(boldCheckBox);
        panel.add(italicCheckBox);
        return panel;
    }

    private JButton createColorButton() {
        colorButton = new JButton("选择颜色");
        colorButton.setBackground(selectedColor);
        colorButton.setOpaque(true);
        colorButton.setBorderPainted(false);
        colorButton.setPreferredSize(new Dimension(120, 25));
        return colorButton;
    }

    private JPanel createOpacityPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel("透明度:");
        opacitySlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
        opacitySlider.setMajorTickSpacing(20);
        opacitySlider.setMinorTickSpacing(10);
        opacitySlider.setPaintTicks(true);
        opacitySlider.setPaintLabels(true);
        
        panel.add(label, BorderLayout.WEST);
        panel.add(opacitySlider, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createLabeledComponent(String labelText, JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel label = new JLabel(labelText);
        panel.add(label);
        panel.add(component);
        return panel;
    }

    private void addEventListeners() {
        // 文本内容变化监听器
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateWatermark();
                previewWatermark();
            }
        });
        
        // 字体变化监听器
        fontComboBox.addActionListener(e -> {
            updateWatermark();
            previewWatermark();
        });
        
        // 字号变化监听器
        fontSizeSpinner.addChangeListener(e -> {
            updateWatermark();
            previewWatermark();
        });
        
        // 粗体变化监听器
        boldCheckBox.addActionListener(e -> {
            updateWatermark();
            previewWatermark();
        });
        
        // 斜体变化监听器
        italicCheckBox.addActionListener(e -> {
            updateWatermark();
            previewWatermark();
        });
        
        // 颜色选择监听器
        colorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(
                    this, "选择颜色", selectedColor);
            if (newColor != null) {
                selectedColor = newColor;
                colorButton.setBackground(selectedColor);
                updateWatermark();
                previewWatermark();
            }
        });
        
        // 透明度变化监听器
        opacitySlider.addChangeListener(e -> {
            updateWatermark();
            previewWatermark();
        });
        
        // 应用按钮监听器
        applyButton.addActionListener(e -> {
            updateWatermark();
            previewCanvas.applyWatermark(textWatermark);
        });
        
        // 选项卡变化监听器
        tabbedPane.addChangeListener(e -> {
            // 当前只处理文本水印
            if (tabbedPane.getSelectedIndex() == 0) {
                previewWatermark();
            } else {
                // 图片水印暂不处理
                previewCanvas.clearWatermarkPreview();
            }
        });
    }

    private void updateWatermark() {
        // 更新文本水印属性
        textWatermark.setText(textField.getText());
        textWatermark.setBold(boldCheckBox.isSelected());
        textWatermark.setItalic(italicCheckBox.isSelected());
        textWatermark.setFontSize((Integer) fontSizeSpinner.getValue());
        textWatermark.setColor(selectedColor);
        textWatermark.setOpacity(opacitySlider.getValue() / 100.0f);
        
        // 设置字体名称
        String fontName = (String) fontComboBox.getSelectedItem();
        Font oldFont = textWatermark.getFont();
        int style = Font.PLAIN;
        if (textWatermark.isBold()) style |= Font.BOLD;
        if (textWatermark.isItalic()) style |= Font.ITALIC;
        textWatermark.setFont(new Font(fontName, style, textWatermark.getFontSize()));
        
        // 如果有预览图片，设置水印居中
        if (previewCanvas.getCurrentImage() != null) {
            textWatermark.setCenterPosition(
                    previewCanvas.getCurrentImage().getWidth(),
                    previewCanvas.getCurrentImage().getHeight());
        }
    }

    private void previewWatermark() {
        // 预览水印效果
        if (previewCanvas.getCurrentImage() != null) {
            previewCanvas.previewWatermark(textWatermark);
        }
    }

    public TextWatermark getTextWatermark() {
        return textWatermark;
    }
}