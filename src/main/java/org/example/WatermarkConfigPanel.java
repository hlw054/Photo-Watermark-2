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
    private JPanel templatePanel;
    
    // 模板管理相关组件
    private JList<WatermarkTemplate> templateList;
    private DefaultListModel<WatermarkTemplate> templateListModel;
    private JButton saveTemplateButton;
    private JButton loadTemplateButton;
    private JButton deleteTemplateButton;
    private JTextField templateNameField;
    
    // 模板管理器
    private WatermarkTemplateManager templateManager;
    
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
        
        // 初始化模板管理器
        this.templateManager = new WatermarkTemplateManager();
        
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
        
        // 初始化模板列表
        updateTemplateList();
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
        
        // 创建模板管理面板
        templatePanel = createTemplatePanel();
        
        // 添加选项卡
        tabbedPane.addTab("文本水印", textWatermarkPanel);
        tabbedPane.addTab("图片水印", imageWatermarkPanel);
        tabbedPane.addTab("模板管理", templatePanel);
        
        // 添加到主面板
        add(tabbedPane, BorderLayout.CENTER);
        
        // 添加应用按钮
        JPanel buttonPanel = new JPanel();
        applyButton = new JButton("应用水印并保存");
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
        resetPositionButton = new JButton("重置全部");
        resetPositionButton.setPreferredSize(new Dimension(150, 30));
        resetPositionButton.addActionListener(e -> {
            // 重置所有水印设置为默认值
            textField.setText("Watermark");
            fontComboBox.setSelectedItem("Arial");
            fontSizeSpinner.setValue(24);
            boldCheckBox.setSelected(false);
            italicCheckBox.setSelected(false);
            selectedColor = Color.BLACK;
            colorButton.setBackground(selectedColor);
            opacitySlider.setValue(100);
            rotationSlider.setValue(0);
            
            // 重置位置按钮选中状态为中心
            Enumeration<AbstractButton> buttons = positionButtonGroup.getElements();
            while (buttons.hasMoreElements()) {
                AbstractButton button = buttons.nextElement();
                if (button.getText().equals("中心")) {
                    button.setSelected(true);
                    break;
                }
            }
            
            // 更新水印并预览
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
        
        // 应用水印并保存按钮监听器
        applyButton.addActionListener(e -> {
            updateWatermark();
            previewCanvas.applyWatermarkAndSave(textWatermark);
        });
        
        // 选项卡变化监听器
        tabbedPane.addChangeListener(e -> {
            // 当前只处理文本水印
            if (tabbedPane.getSelectedIndex() == 0) {
                previewWatermark();
            } 
            // 移除模板管理选项卡时清除水印的逻辑
            // 图片水印暂不处理
        });
        
        // 模板管理相关监听器
        saveTemplateButton.addActionListener(e -> saveCurrentSettingsAsTemplate());
        loadTemplateButton.addActionListener(e -> loadSelectedTemplate());
        deleteTemplateButton.addActionListener(e -> deleteSelectedTemplate());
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
    
    // 获取当前选中的位置
    public int getSelectedPosition() {
        Enumeration<AbstractButton> buttons = positionButtonGroup.getElements();
        while (buttons.hasMoreElements()) {
            AbstractButton button = buttons.nextElement();
            if (button.isSelected()) {
                String buttonText = button.getText();
                // 根据按钮文本映射到位置常量
                switch (buttonText) {
                    case "左上": return WatermarkPositionManager.TOP_LEFT;
                    case "中上": return WatermarkPositionManager.TOP_CENTER;
                    case "右上": return WatermarkPositionManager.TOP_RIGHT;
                    case "左中": return WatermarkPositionManager.MIDDLE_LEFT;
                    case "中心": return WatermarkPositionManager.MIDDLE_CENTER;
                    case "右中": return WatermarkPositionManager.MIDDLE_RIGHT;
                    case "左下": return WatermarkPositionManager.BOTTOM_LEFT;
                    case "中下": return WatermarkPositionManager.BOTTOM_CENTER;
                    case "右下": return WatermarkPositionManager.BOTTOM_RIGHT;
                    default: return WatermarkPositionManager.MIDDLE_CENTER; // 默认居中
                }
            }
        }
        return WatermarkPositionManager.MIDDLE_CENTER; // 默认居中
    }
    
    /**
     * 创建模板管理面板
     */
    private JPanel createTemplatePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // 模板名称输入
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(new JLabel("模板名称:"));
        templateNameField = new JTextField(12);
        namePanel.add(templateNameField);
        panel.add(namePanel);
        panel.add(Box.createVerticalStrut(8));
        
        // 保存模板按钮
        saveTemplateButton = new JButton("保存模板");
        saveTemplateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(saveTemplateButton);
        panel.add(Box.createVerticalStrut(15));
        
        // 模板列表
        panel.add(new JLabel("已保存模板:"));
        templateListModel = new DefaultListModel<>();
        templateList = new JList<>(templateListModel);
        templateList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(templateList);
        listScrollPane.setPreferredSize(new Dimension(200, 150));
        panel.add(listScrollPane);
        panel.add(Box.createVerticalStrut(10));
        
        // 操作按钮
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        loadTemplateButton = new JButton("加载模板");
        deleteTemplateButton = new JButton("删除模板");
        actionButtonsPanel.add(loadTemplateButton);
        actionButtonsPanel.add(deleteTemplateButton);
        panel.add(actionButtonsPanel);
        
        // 添加垂直胶水以填充剩余空间
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    /**
     * 更新模板列表
     */
    private void updateTemplateList() {
        templateListModel.clear();
        for (WatermarkTemplate template : templateManager.getAllTemplates()) {
            templateListModel.addElement(template);
        }
    }
    
    /**
     * 保存当前水印设置为模板
     */
    private void saveCurrentSettingsAsTemplate() {
        String templateName = templateNameField.getText().trim();
        if (templateName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入模板名称", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (templateManager.isTemplateNameExists(templateName)) {
            int option = JOptionPane.showConfirmDialog(this,
                    "模板名称已存在，是否覆盖？", "确认", JOptionPane.YES_NO_OPTION);
            if (option != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        // 获取当前水印设置和选中的位置
        TextWatermark currentWatermark = getTextWatermark();
        int selectedPosition = getSelectedPosition();
        
        // 创建新模板
        WatermarkTemplate template = new WatermarkTemplate(templateName, currentWatermark, selectedPosition);
        
        // 输出模板的所有值到终端
        System.out.println("===== 保存模板: " + templateName + " =====");
        System.out.println("文本内容: " + template.getText());
        System.out.println("字体: " + template.getFontName());
        System.out.println("字号: " + template.getFontSize());
        System.out.println("粗体: " + template.isBold());
        System.out.println("斜体: " + template.isItalic());
        System.out.println("颜色: " + template.getColor());
        System.out.println("透明度: " + template.getOpacity());
        System.out.println("位置: " + getPositionName(template.getPosition()));
        System.out.println("旋转角度: " + template.getRotationAngle());
        System.out.println("==================================");
        
        // 保存模板
        if (templateManager.saveTemplate(template)) {
            JOptionPane.showMessageDialog(this, "模板保存成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            updateTemplateList();
            templateNameField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "模板保存失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * 将位置常量转换为可读的位置名称
     */
    private String getPositionName(int position) {
        switch (position) {
            case WatermarkPositionManager.TOP_LEFT: return "左上";
            case WatermarkPositionManager.TOP_CENTER: return "中上";
            case WatermarkPositionManager.TOP_RIGHT: return "右上";
            case WatermarkPositionManager.MIDDLE_LEFT: return "左中";
            case WatermarkPositionManager.MIDDLE_CENTER: return "中心";
            case WatermarkPositionManager.MIDDLE_RIGHT: return "右中";
            case WatermarkPositionManager.BOTTOM_LEFT: return "左下";
            case WatermarkPositionManager.BOTTOM_CENTER: return "中下";
            case WatermarkPositionManager.BOTTOM_RIGHT: return "右下";
            default: return "未知位置";
        }
    }
    
    /**
     * 加载选中的模板
     */
    private void loadSelectedTemplate() {
        WatermarkTemplate selectedTemplate = templateList.getSelectedValue();
        if (selectedTemplate == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个模板", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 输出模板的所有值到终端
        System.out.println("===== 加载模板: " + selectedTemplate.getName() + " =====");
        System.out.println("文本内容: " + selectedTemplate.getText());
        System.out.println("字体: " + selectedTemplate.getFontName());
        System.out.println("字号: " + selectedTemplate.getFontSize());
        System.out.println("粗体: " + selectedTemplate.isBold());
        System.out.println("斜体: " + selectedTemplate.isItalic());
        System.out.println("颜色: " + selectedTemplate.getColor());
        System.out.println("透明度: " + selectedTemplate.getOpacity());
        System.out.println("位置: " + getPositionName(selectedTemplate.getPosition()));
        System.out.println("旋转角度: " + selectedTemplate.getRotationAngle());
        System.out.println("==================================");
        
        // 先保存当前位置信息
        int currentX = textWatermark.getX();
        int currentY = textWatermark.getY();
        
        // 应用模板设置到水印
        selectedTemplate.applyTo(textWatermark);
        
        // 恢复保存的位置信息，避免位置被重置
        textWatermark.setX(currentX);
        textWatermark.setY(currentY);
        
        // 更新UI组件
        textField.setText(selectedTemplate.getText());
        fontComboBox.setSelectedItem(selectedTemplate.getFontName());
        fontSizeSpinner.setValue(selectedTemplate.getFontSize());
        boldCheckBox.setSelected(selectedTemplate.isBold());
        italicCheckBox.setSelected(selectedTemplate.isItalic());
        
        // 确保颜色正确加载和应用
        selectedColor = selectedTemplate.getColor();
        colorButton.setBackground(selectedColor);
        colorButton.repaint(); // 强制重绘颜色按钮
        
        opacitySlider.setValue((int) (selectedTemplate.getOpacity() * 100));
        rotationSlider.setValue((int) selectedTemplate.getRotationAngle());
        
        // 设置水印位置
        previewCanvas.setWatermarkToPosition(selectedTemplate.getPosition());
        
        // 更新位置按钮的选中状态
        Enumeration<AbstractButton> buttons = positionButtonGroup.getElements();
        while (buttons.hasMoreElements()) {
            AbstractButton button = buttons.nextElement();
            String buttonText = button.getText();
            String positionName = getPositionName(selectedTemplate.getPosition());
            if (buttonText.equals(positionName)) {
                button.setSelected(true);
                break;
            }
        }
        
        // 强制更新水印的所有属性，确保UI和数据模型完全同步
        updateWatermark();
        
        // 预览水印
        previewWatermark();
        
        // 输出应用后的值到终端
        System.out.println("===== 应用模板后的值 =====");
        System.out.println("文本内容: " + textWatermark.getText());
        System.out.println("字体: " + textWatermark.getFont().getFamily());
        System.out.println("字号: " + textWatermark.getFontSize());
        System.out.println("粗体: " + textWatermark.isBold());
        System.out.println("斜体: " + textWatermark.isItalic());
        System.out.println("颜色: " + textWatermark.getColor());
        System.out.println("透明度: " + textWatermark.getOpacity());
        System.out.println("旋转角度: " + textWatermark.getRotationAngle());
        System.out.println("位置: " + getPositionName(selectedTemplate.getPosition()));
        System.out.println("==================================");
        
        JOptionPane.showMessageDialog(this, "模板加载成功", "成功", JOptionPane.INFORMATION_MESSAGE);
        
        // 切换到文本水印选项卡
        tabbedPane.setSelectedComponent(textWatermarkPanel);
    }
    
    /**
     * 删除选中的模板
     */
    private void deleteSelectedTemplate() {
        WatermarkTemplate selectedTemplate = templateList.getSelectedValue();
        if (selectedTemplate == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个模板", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(this,
                "确定要删除模板\"" + selectedTemplate.getName() + "\"吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            if (templateManager.deleteTemplate(selectedTemplate)) {
                updateTemplateList();
                JOptionPane.showMessageDialog(this, "模板删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "模板删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}