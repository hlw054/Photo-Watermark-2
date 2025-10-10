package org.example;

import javax.swing.*;
import java.awt.*;

public class WatermarkApp extends JFrame {
    private JPanel mainPanel;
    private JList<String> fileList;
    private JScrollPane imagePreviewScrollPane;
    private JPanel watermarkSettingsPanel;
    private DefaultListModel<String> fileListModel;
    
    public WatermarkApp() {
        // 设置窗口标题和大小
        super("Java水印工具");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 创建主面板，使用BorderLayout布局
        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);
        
        // 创建菜单栏
        createMenuBar();
        
        // 创建左侧文件列表区域
        createFileListPanel();
        
        // 创建中部图片预览画布
        createImagePreviewPanel();
        
        // 创建右侧水印设置面板
        createWatermarkSettingsPanel();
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
    
    private void createFileListPanel() {
        // 创建文件列表模型
        fileListModel = new DefaultListModel<>();
        fileList = new JList<>(fileListModel);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 添加示例数据
        fileListModel.addElement("示例图片1.jpg");
        fileListModel.addElement("示例图片2.png");
        
        // 创建文件列表面板
        JScrollPane fileListScrollPane = new JScrollPane(fileList);
        fileListScrollPane.setPreferredSize(new Dimension(250, 0));
        
        // 添加到主面板左侧
        mainPanel.add(fileListScrollPane, BorderLayout.WEST);
    }
    
    private void createImagePreviewPanel() {
        // 创建图片预览面板
        JPanel imagePreviewPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 绘制默认预览信息
                g.setColor(Color.LIGHT_GRAY);
                g.drawString("图片预览区域", getWidth()/2 - 50, getHeight()/2);
            }
        };
        
        // 创建滚动面板
        imagePreviewScrollPane = new JScrollPane(imagePreviewPanel);
        
        // 添加到主面板中心
        mainPanel.add(imagePreviewScrollPane, BorderLayout.CENTER);
    }
    
    private void createWatermarkSettingsPanel() {
        // 创建水印设置面板，使用垂直BoxLayout
        watermarkSettingsPanel = new JPanel();
        watermarkSettingsPanel.setLayout(new BoxLayout(watermarkSettingsPanel, BoxLayout.Y_AXIS));
        watermarkSettingsPanel.setBorder(BorderFactory.createTitledBorder("水印设置"));
        watermarkSettingsPanel.setPreferredSize(new Dimension(250, 0));
        
        // 添加水印类型选择
        JLabel typeLabel = new JLabel("水印类型:");
        JComboBox<String> typeComboBox = new JComboBox<>(new String[]{"文本水印", "图片水印"});
        
        // 添加文本水印设置（示例）
        JLabel textLabel = new JLabel("文本内容:");
        JTextField textField = new JTextField(15);
        
        // 添加到面板
        watermarkSettingsPanel.add(typeLabel);
        watermarkSettingsPanel.add(typeComboBox);
        watermarkSettingsPanel.add(Box.createVerticalStrut(10));
        watermarkSettingsPanel.add(textLabel);
        watermarkSettingsPanel.add(textField);
        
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
                String extension = getExtension(f);
                return extension != null && (extension.equals("jpg") || extension.equals("jpeg") || extension.equals("png"));
            }
            
            @Override
            public String getDescription() {
                return "图片文件 (*.jpg, *.jpeg, *.png)";
            }
            
            private String getExtension(java.io.File f) {
                String ext = null;
                String s = f.getName();
                int i = s.lastIndexOf('.');
                
                if (i > 0 && i < s.length() - 1) {
                    ext = s.substring(i + 1).toLowerCase();
                }
                return ext;
            }
        };
        
        fileChooser.setFileFilter(imageFilter);
        
        int returnVal = fileChooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            java.io.File[] files = fileChooser.getSelectedFiles();
            fileListModel.clear();
            for (java.io.File file : files) {
                fileListModel.addElement(file.getName());
            }
        }
    }
    
    // 保存文件方法
    private void saveFile() {
        JFileChooser fileChooser = new JFileChooser();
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