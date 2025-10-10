package org.example;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class WatermarkApp extends JFrame {
    private JPanel mainPanel;
    private JScrollPane imagePreviewScrollPane;
    private JPanel watermarkSettingsPanel;
    
    // 新增组件
    private FileManager fileManager;
    private ThumbnailPanel thumbnailPanel;
    private ImagePreviewCanvas imagePreviewCanvas;
    
    public WatermarkApp() {
        // 设置窗口标题和大小
        super("Java水印工具");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 初始化文件管理器
        fileManager = new FileManager();
        
        // 创建主面板，使用BorderLayout布局
        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);
        
        // 创建菜单栏
        createMenuBar();
        
        // 创建左侧缩略图面板
        createThumbnailPanel();
        
        // 创建中部图片预览画布
        createImagePreviewPanel();
        
        // 创建右侧水印设置面板
        createWatermarkSettingsPanel();
        
        // 添加初始提示信息
        imagePreviewCanvas.setStatusMessage("欢迎使用Java水印工具！请从左侧面板打开或拖入图片文件。");
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // 文件菜单
        JMenu fileMenu = new JMenu("文件");
        JMenuItem openItem = new JMenuItem("打开");
        JMenuItem saveItem = new JMenuItem("保存");
        JMenuItem exitItem = new JMenuItem("退出");
        
        openItem.addActionListener(e -> openFiles());
        saveItem.addActionListener(e -> saveFile());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // 编辑菜单
        JMenu editMenu = new JMenu("编辑");
        JMenuItem copyItem = new JMenuItem("复制");
        JMenuItem pasteItem = new JMenuItem("粘贴");
        
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        
        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(aboutItem);
        
        // 添加菜单到菜单栏
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        
        // 设置菜单栏
        setJMenuBar(menuBar);
    }
    
    private void createThumbnailPanel() {
        // 创建缩略图面板
        thumbnailPanel = new ThumbnailPanel(fileManager);
        
        // 添加缩略图点击监听器
        thumbnailPanel.setThumbnailClickListener(file -> {
            // 在预览画布中显示选中的图片
            imagePreviewCanvas.displayImage(file, fileManager);
        });
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(thumbnailPanel);
        scrollPane.setPreferredSize(new Dimension(250, 0));
        scrollPane.setBorder(BorderFactory.createTitledBorder("图片列表 (双击或拖拽图片到此处)"));
        
        // 添加到主面板左侧
        mainPanel.add(scrollPane, BorderLayout.WEST);
    }
    
    private void createImagePreviewPanel() {
        // 创建图片预览画布
        imagePreviewCanvas = new ImagePreviewCanvas();
        
        // 创建滚动面板
        imagePreviewScrollPane = new JScrollPane(imagePreviewCanvas);
        imagePreviewScrollPane.setBorder(BorderFactory.createTitledBorder("图片预览 (滚轮缩放，拖动平移)"));
        
        // 添加到主面板中心
        mainPanel.add(imagePreviewScrollPane, BorderLayout.CENTER);
    }
    
    private void createWatermarkSettingsPanel() {
        // 创建水印设置面板，使用垂直BoxLayout
        watermarkSettingsPanel = new JPanel();
        watermarkSettingsPanel.setLayout(new BoxLayout(watermarkSettingsPanel, BoxLayout.Y_AXIS));
        watermarkSettingsPanel.setBorder(BorderFactory.createTitledBorder("水印设置"));
        watermarkSettingsPanel.setPreferredSize(new Dimension(250, 0));
        watermarkSettingsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "水印设置"));
        
        // 添加提示信息
        JLabel hintLabel = new JLabel("设置完成后点击应用按钮");
        hintLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 15, 5));
        watermarkSettingsPanel.add(hintLabel);
        
        // 添加水印类型选择
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel typeLabel = new JLabel("水印类型:");
        JComboBox<String> typeComboBox = new JComboBox<>(new String[]{"文本水印", "图片水印"});
        typeComboBox.setPreferredSize(new Dimension(150, 25));
        typePanel.add(typeLabel);
        typePanel.add(typeComboBox);
        watermarkSettingsPanel.add(typePanel);
        
        // 添加文本水印设置（示例）
        JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel textLabel = new JLabel("文本内容:");
        JTextField textField = new JTextField(12);
        textPanel.add(textLabel);
        textPanel.add(textField);
        watermarkSettingsPanel.add(textPanel);
        
        // 添加应用按钮
        JButton applyButton = new JButton("应用水印");
        applyButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        applyButton.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        watermarkSettingsPanel.add(applyButton);
        
        // 添加到主面板右侧
        mainPanel.add(watermarkSettingsPanel, BorderLayout.EAST);
    }
    
    // 打开文件方法
    private void openFiles() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        
        // 设置文件过滤器
        javax.swing.filechooser.FileFilter imageFilter = new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                if (f.isDirectory()) {
                    return true;
                }
                return fileManager.isSupportedImage(f);
            }
            
            @Override
            public String getDescription() {
                return "图片文件 (*.jpg, *.jpeg, *.png, *.bmp, *.tiff)";
            }
        };
        
        fileChooser.setFileFilter(imageFilter);
        
        // 添加文件夹选择选项
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        
        int returnVal = fileChooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            java.io.File[] selectedFiles = fileChooser.getSelectedFiles();
            
            // 处理选择的文件
            for (java.io.File file : selectedFiles) {
                if (file.isDirectory()) {
                    fileManager.loadDirectory(file);
                } else {
                    fileManager.loadFile(file);
                }
            }
        }
    }
    
    // 保存文件方法
    private void saveFile() {
        if (imagePreviewCanvas.getCurrentImage() == null || imagePreviewCanvas.getCurrentFile() == null) {
            JOptionPane.showMessageDialog(this, "没有可保存的图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        
        // 设置默认文件名和格式
        File currentFile = imagePreviewCanvas.getCurrentFile();
        String defaultName = currentFile.getName();
        int dotIndex = defaultName.lastIndexOf('.');
        String baseName = (dotIndex > 0) ? defaultName.substring(0, dotIndex) : defaultName;
        String extension = (dotIndex > 0) ? defaultName.substring(dotIndex + 1) : "png";
        
        fileChooser.setSelectedFile(new File(baseName + "_watermarked." + extension));
        
        int returnVal = fileChooser.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            // 保存逻辑将在后续实现
            JOptionPane.showMessageDialog(this, "保存功能将在后续实现");
        }
    }
    
    // 显示关于对话框
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this, "Java水印工具 v1.0\n\n一个基于Java Swing的图片水印工具，支持文本和图片水印的添加。", "关于", JOptionPane.INFORMATION_MESSAGE);
    }
}