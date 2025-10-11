package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.Enumeration;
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
    private JSlider rotationSlider;
    private JButton colorButton;
    private JButton applyButton;
    private JButton resetPositionButton;
    private JPanel positionGridPanel;
    
    // 位置按钮组，用于跟踪和高亮当前选中的位置
    private ButtonGroup positionButtonGroup;
    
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
        
        // 确保初始时水印居中显示
        if (previewCanvas.getCurrentImage() != null) {
            textWatermark.setCenterPosition(previewCanvas.getCurrentImage().getWidth(), previewCanvas.getCurrentImage().getHeight());
        }
        previewWatermark();
    }
    
    // 更新水印位置，在图片加载后调用
    public void updateWatermarkPosition() {
        if (previewCanvas.getCurrentImage() != null) {
            // 只有当水印尚未设置位置时才设置居中
            if (textWatermark.getX() == 0 && textWatermark.getY() == 0) {
                textWatermark.setCenterPosition(previewCanvas.getCurrentImage().getWidth(), previewCanvas.getCurrentImage().getHeight());
            }
            previewWatermark();
        }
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
        panel.add(Box.createVerticalStrut(10));
        
        // 旋转角度
        panel.add(createRotationPanel());
        panel.add(Box.createVerticalStrut(10));
        
        // 九宫格位置
        panel.add(createPositionGridPanel());
        panel.add(Box.createVerticalStrut(10));
        
        // 重置位置按钮
        panel.add(createResetPositionPanel());
        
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
        opacitySlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 100);
        opacitySlider.setMajorTickSpacing(20);
        opacitySlider.setMinorTickSpacing(10);
        opacitySlider.setPaintTicks(true);
        opacitySlider.setPaintLabels(true);
        
        panel.add(label, BorderLayout.WEST);
        panel.add(opacitySlider, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRotationPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel("旋转角度:");
        rotationSlider = new JSlider(JSlider.HORIZONTAL, 0, 360, 0);
        rotationSlider.setMajorTickSpacing(90);
        rotationSlider.setMinorTickSpacing(45);
        rotationSlider.setPaintTicks(true);
        rotationSlider.setPaintLabels(true);
        
        panel.add(label, BorderLayout.WEST);
        panel.add(rotationSlider, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createPositionGridPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel("水印位置:");
        
        // 创建按钮组，用于管理按钮状态
        positionButtonGroup = new ButtonGroup();
        
        // 创建3x3的网格布局面板
        positionGridPanel = new JPanel(new GridLayout(3, 3, 5, 5));
        
        // 添加九宫格位置按钮
        addPositionButton("左上", WatermarkPositionManager.TOP_LEFT);
        addPositionButton("中上", WatermarkPositionManager.TOP_CENTER);
        addPositionButton("右上", WatermarkPositionManager.TOP_RIGHT);
        addPositionButton("左中", WatermarkPositionManager.MIDDLE_LEFT);
        addPositionButton("中心", WatermarkPositionManager.MIDDLE_CENTER);
        addPositionButton("右中", WatermarkPositionManager.MIDDLE_RIGHT);
        addPositionButton("左下", WatermarkPositionManager.BOTTOM_LEFT);
        addPositionButton("中下", WatermarkPositionManager.BOTTOM_CENTER);
        addPositionButton("右下", WatermarkPositionManager.BOTTOM_RIGHT);
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(positionGridPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addPositionButton(String text, final int position) {
        // 使用JRadioButton代替普通JButton，以支持按钮组
        JRadioButton button = new JRadioButton(text);
        button.setPreferredSize(new Dimension(60, 30));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        
        // 添加到按钮组
        positionButtonGroup.add(button);
        
        // 默认选中中心位置
        if (position == WatermarkPositionManager.MIDDLE_CENTER) {
            button.setSelected(true);
        }
        
        button.addActionListener(e -> {
            updateWatermark();
            previewCanvas.setWatermarkToPosition(position);
            previewWatermark();
        });
        positionGridPanel.add(button);
    }
    
    private JPanel createResetPositionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resetPositionButton = new JButton("重置位置");
        resetPositionButton.setPreferredSize(new Dimension(150, 30));
        resetPositionButton.addActionListener(e -> {
            updateWatermark();
            if (previewCanvas.getCurrentImage() != null) {
                textWatermark.setCenterPosition(
                        previewCanvas.getCurrentImage().getWidth(),
                        previewCanvas.getCurrentImage().getHeight());
                previewWatermark();
            }
        });
        panel.add(resetPositionButton);
        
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
        
        // 旋转角度变化监听器
        rotationSlider.addChangeListener(e -> {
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
        textWatermark.setRotationAngle(rotationSlider.getValue());
        
        // 设置字体名称
        String fontName = (String) fontComboBox.getSelectedItem();
        Font oldFont = textWatermark.getFont();
        int style = Font.PLAIN;
        if (textWatermark.isBold()) style |= Font.BOLD;
        if (textWatermark.isItalic()) style |= Font.ITALIC;
        textWatermark.setFont(new Font(fontName, style, textWatermark.getFontSize()));
        
        // 保留原有位置，不再强制居中
        // 只有当水印尚未设置位置时才设置居中
        if (previewCanvas.getCurrentImage() != null && 
            (textWatermark.getX() == 0 && textWatermark.getY() == 0)) {
            textWatermark.setCenterPosition(
                    previewCanvas.getCurrentImage().getWidth(),
                    previewCanvas.getCurrentImage().getHeight());
        }
    }

    public void previewWatermark() {
        // 预览水印效果
        if (previewCanvas.getCurrentImage() != null) {
            previewCanvas.previewWatermark(textWatermark);
        }
    }

    public TextWatermark getTextWatermark() {
        return textWatermark;
    }
    
    /**
     * 获取当前选中的水印位置
     * @return 当前选中的位置常量
     */
    public int getSelectedPosition() {
        // 遍历所有按钮，查找当前选中的按钮
        Enumeration<AbstractButton> buttons = positionButtonGroup.getElements();
        while (buttons.hasMoreElements()) {
            AbstractButton button = buttons.nextElement();
            if (button.isSelected()) {
                // 返回与按钮关联的位置常量
                for (Component comp : positionGridPanel.getComponents()) {
                    if (comp == button) {
                        // 查找按钮对应的位置常量
                        // 这里我们通过按钮文本映射到位置常量
                        String text = button.getText();
                        if (text.equals("左上")) return WatermarkPositionManager.TOP_LEFT;
                        if (text.equals("中上")) return WatermarkPositionManager.TOP_CENTER;
                        if (text.equals("右上")) return WatermarkPositionManager.TOP_RIGHT;
                        if (text.equals("左中")) return WatermarkPositionManager.MIDDLE_LEFT;
                        if (text.equals("中心")) return WatermarkPositionManager.MIDDLE_CENTER;
                        if (text.equals("右中")) return WatermarkPositionManager.MIDDLE_RIGHT;
                        if (text.equals("左下")) return WatermarkPositionManager.BOTTOM_LEFT;
                        if (text.equals("中下")) return WatermarkPositionManager.BOTTOM_CENTER;
                        if (text.equals("右下")) return WatermarkPositionManager.BOTTOM_RIGHT;
                    }
                }
            }
        }
        // 默认返回中心位置
        return WatermarkPositionManager.MIDDLE_CENTER;
    }
}