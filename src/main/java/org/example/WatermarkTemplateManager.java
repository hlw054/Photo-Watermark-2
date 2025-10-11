package org.example;

import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;

/**
 * 水印模板管理器，负责模板的保存、加载和删除
 */
public class WatermarkTemplateManager {
    private static final String TEMPLATE_FILE_EXTENSION = ".template";
    private static final String DEFAULT_TEMPLATE_DIR = System.getProperty("user.home") + File.separator + ".watermark_tool" + File.separator + "templates";
    private static final String PREFERENCES_NODE = "org.example.watermark_tool";
    private static final String TEMPLATE_DIR_KEY = "template_directory";
    
    private final List<WatermarkTemplate> templates = new ArrayList<>();
    private String templateDirectory;
    
    public WatermarkTemplateManager() {
        // 初始化模板目录
        initializeTemplateDirectory();
        // 加载已有模板
        loadTemplates();
    }
    
    private void initializeTemplateDirectory() {
        Preferences prefs = Preferences.userRoot().node(PREFERENCES_NODE);
        templateDirectory = prefs.get(TEMPLATE_DIR_KEY, DEFAULT_TEMPLATE_DIR);
        
        // 确保目录存在
        File dir = new File(templateDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * 保存模板到文件
     */
    public boolean saveTemplate(WatermarkTemplate template) {
        if (template == null || template.getName() == null || template.getName().trim().isEmpty()) {
            return false;
        }
        
        try {
            // 检查是否已存在同名模板
            String templateName = template.getName().trim();
            File templateFile = getTemplateFile(templateName);
            
            // 如果存在同名模板，先从列表中移除
            templates.removeIf(t -> t.getName().equals(templateName));
            
            // 序列化模板对象
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(templateFile))) {
                oos.writeObject(template);
            }
            
            // 添加到模板列表
            templates.add(template);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 加载所有模板
     */
    private void loadTemplates() {
        templates.clear();
        
        try {
            File dir = new File(templateDirectory);
            File[] files = dir.listFiles((d, name) -> name.endsWith(TEMPLATE_FILE_EXTENSION));
            
            if (files != null) {
                for (File file : files) {
                    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                        Object obj = ois.readObject();
                        if (obj instanceof WatermarkTemplate) {
                            templates.add((WatermarkTemplate) obj);
                        }
                    } catch (IOException | ClassNotFoundException e) {
                        System.err.println("无法加载模板: " + file.getName());
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 删除模板
     */
    public boolean deleteTemplate(WatermarkTemplate template) {
        if (template == null || template.getName() == null) {
            return false;
        }
        
        String templateName = template.getName();
        File templateFile = getTemplateFile(templateName);
        
        if (templateFile.exists() && templateFile.delete()) {
            templates.remove(template);
            return true;
        }
        return false;
    }
    
    /**
     * 获取模板文件
     */
    private File getTemplateFile(String templateName) {
        String safeFileName = templateName.replaceAll("[<>:'" + '/' + "\\\\|?*]", "_");
        return new File(templateDirectory + File.separator + safeFileName + TEMPLATE_FILE_EXTENSION);
    }
    
    /**
     * 获取所有模板
     */
    public List<WatermarkTemplate> getAllTemplates() {
        return new ArrayList<>(templates);
    }
    
    /**
     * 按名称查找模板
     */
    public WatermarkTemplate findTemplateByName(String name) {
        for (WatermarkTemplate template : templates) {
            if (template.getName().equals(name)) {
                return template;
            }
        }
        return null;
    }
    
    /**
     * 设置模板保存目录
     */
    public void setTemplateDirectory(String directory) {
        if (directory != null && !directory.isEmpty()) {
            File dir = new File(directory);
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    JOptionPane.showMessageDialog(null, "无法创建模板目录: " + directory,
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            this.templateDirectory = directory;
            
            // 保存到首选项
            Preferences prefs = Preferences.userRoot().node(PREFERENCES_NODE);
            prefs.put(TEMPLATE_DIR_KEY, directory);
            
            // 重新加载模板
            loadTemplates();
        }
    }
    
    /**
     * 获取当前模板保存目录
     */
    public String getTemplateDirectory() {
        return templateDirectory;
    }
    
    /**
     * 检查模板名称是否已存在
     */
    public boolean isTemplateNameExists(String name) {
        return findTemplateByName(name) != null;
    }
}