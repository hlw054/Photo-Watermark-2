package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class WatermarkApp extends JFrame {
    private JPanel mainPanel;
    private JScrollPane imagePreviewScrollPane;
    private WatermarkConfigPanel watermarkConfigPanel;
    
    // 组件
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
            // 在显示新图片前，先保存当前的水印预览设置（如果有）
            TextWatermark currentWatermark = watermarkConfigPanel.getTextWatermark();
            
            // 显示选中的图片
            imagePreviewCanvas.displayImage(file, fileManager);
            
            // 如果有保存的水印设置，根据右侧水印位置选择的预设来设置水印位置
            if (currentWatermark != null && !currentWatermark.getText().isEmpty()) {
                // 首先清除预览水印，确保位置会重新计算
                imagePreviewCanvas.clearWatermarkPreview();
                // 然后调用previewWatermark方法显示水印
                watermarkConfigPanel.previewWatermark();
                
                // 获取当前选中的位置
                int selectedPosition = watermarkConfigPanel.getSelectedPosition();
                // 直接设置水印到选中的位置
                imagePreviewCanvas.setWatermarkToPosition(selectedPosition);
            }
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
        // 创建水印配置面板
        watermarkConfigPanel = new WatermarkConfigPanel(imagePreviewCanvas);
        
        // 建立双向引用，使ImagePreviewCanvas能够通知WatermarkConfigPanel更新水印位置
        imagePreviewCanvas.setWatermarkConfigPanel(watermarkConfigPanel);
        
        // 添加到主面板右侧
        mainPanel.add(watermarkConfigPanel, BorderLayout.EAST);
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