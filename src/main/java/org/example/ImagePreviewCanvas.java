package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImagePreviewCanvas extends JPanel {
    private BufferedImage currentImage;
    private BufferedImage watermarkedImage;
    private File currentFile;
    private String statusMessage = "就绪";
    private boolean fitToScreen = true;
    private double zoomFactor = 1.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private boolean isDragging = false;
    private int lastMouseX = 0;
    private int lastMouseY = 0;
    private TextWatermark previewWatermark; // 预览水印
    private boolean isWatermarkApplied = false; // 水印是否已应用
    
    public ImagePreviewCanvas() {
        initComponents();
        setupMouseListeners();
    }
    
    private void initComponents() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEtchedBorder());
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        requestFocusInWindow();
    }
    
    private void setupMouseListeners() {
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (!fitToScreen && currentImage != null) {
                    isDragging = true;
                    lastMouseX = evt.getX();
                    lastMouseY = evt.getY();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                isDragging = false;
                setCursor(Cursor.getDefaultCursor());
            }
            
            @Override
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                if (currentImage != null && !fitToScreen) {
                    int notches = evt.getWheelRotation();
                    double oldZoomFactor = zoomFactor;
                    
                    if (notches < 0) {
                        zoomFactor *= 1.1;
                    } else {
                        zoomFactor /= 1.1;
                        if (zoomFactor < 0.1) {
                            zoomFactor = 0.1;
                        }
                    }
                    
                    // 调整偏移量，使鼠标指向的点保持在同一位置
                    int mouseX = evt.getX();
                    int mouseY = evt.getY();
                    
                    int imageX = (int) ((mouseX - offsetX) / oldZoomFactor);
                    int imageY = (int) ((mouseY - offsetY) / oldZoomFactor);
                    
                    offsetX = (int) (mouseX - imageX * zoomFactor);
                    offsetY = (int) (mouseY - imageY * zoomFactor);
                    
                    updateStatusMessage();
                    repaint();
                }
            }
        });
        
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                if (isDragging && currentImage != null && !fitToScreen) {
                    int deltaX = evt.getX() - lastMouseX;
                    int deltaY = evt.getY() - lastMouseY;
                    
                    offsetX += deltaX;
                    offsetY += deltaY;
                    
                    lastMouseX = evt.getX();
                    lastMouseY = evt.getY();
                    
                    repaint();
                }
            }
        });
        
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                if (fitToScreen && currentImage != null) {
                    repaint();
                }
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        
        // 设置抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (currentImage == null) {
            drawEmptyState(g2d);
        } else {
            drawImage(g2d);
            
            // 绘制水印预览
            if (previewWatermark != null && !isWatermarkApplied) {
                drawWatermarkPreview(g2d);
            }
        }
        
        // 绘制状态信息
        drawStatusMessage(g2d);
    }
    
    private void drawEmptyState(Graphics2D g2d) {
        Font titleFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
        Font descFont = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        g2d.setColor(Color.GRAY);
        
        String title = "等待图片加载";
        String description = "请从左侧面板选择一张图片，或使用菜单栏中的'文件'->'打开'选项";
        
        // 绘制标题
        g2d.setFont(titleFont);
        FontMetrics titleMetrics = g2d.getFontMetrics();
        int titleX = (getWidth() - titleMetrics.stringWidth(title)) / 2;
        int titleY = (getHeight() - titleMetrics.getHeight() - 20) / 2 + titleMetrics.getAscent();
        g2d.drawString(title, titleX, titleY);
        
        // 绘制描述
        g2d.setFont(descFont);
        FontMetrics descMetrics = g2d.getFontMetrics();
        int descX = (getWidth() - descMetrics.stringWidth(description)) / 2;
        int descY = titleY + 25;
        g2d.drawString(description, descX, descY);
    }
    
    private void drawImage(Graphics2D g2d) {
        BufferedImage imageToDraw = isWatermarkApplied && watermarkedImage != null ? watermarkedImage : currentImage;
        
        if (fitToScreen) {
            // 自适应屏幕大小
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            
            int imageWidth = imageToDraw.getWidth();
            int imageHeight = imageToDraw.getHeight();
            
            // 计算缩放比例，保持宽高比
            double widthRatio = (double) (panelWidth - 40) / imageWidth; // 留出边距
            double heightRatio = (double) (panelHeight - 40) / imageHeight; // 留出边距
            double ratio = Math.min(widthRatio, heightRatio);
            
            // 确保图片不会太小或太大
            ratio = Math.min(ratio, 10.0); // 限制最大缩放比例
            ratio = Math.max(ratio, 0.1); // 限制最小缩放比例
            
            int scaledWidth = (int) (imageWidth * ratio);
            int scaledHeight = (int) (imageHeight * ratio);
            
            // 计算居中位置
            int x = (panelWidth - scaledWidth) / 2;
            int y = (panelHeight - scaledHeight) / 2;
            
            // 绘制图片
            g2d.drawImage(imageToDraw, x, y, scaledWidth, scaledHeight, this);
        } else {
            // 按指定缩放比例和偏移量绘制
            int scaledWidth = (int) (imageToDraw.getWidth() * zoomFactor);
            int scaledHeight = (int) (imageToDraw.getHeight() * zoomFactor);
            
            // 确保缩放比例不会过大
            zoomFactor = Math.min(zoomFactor, 10.0); // 限制最大缩放比例
            zoomFactor = Math.max(zoomFactor, 0.1); // 限制最小缩放比例
            
            g2d.drawImage(imageToDraw, offsetX, offsetY, scaledWidth, scaledHeight, this);
        }
    }
    
    // 绘制水印预览
    private void drawWatermarkPreview(Graphics2D g2d) {
        if (previewWatermark == null || currentImage == null) {
            return;
        }
        
        if (fitToScreen) {
            // 自适应模式下绘制水印
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            
            int imageWidth = currentImage.getWidth();
            int imageHeight = currentImage.getHeight();
            
            // 计算缩放比例
            double widthRatio = (double) (panelWidth - 40) / imageWidth;
            double heightRatio = (double) (panelHeight - 40) / imageHeight;
            double ratio = Math.min(widthRatio, heightRatio);
            
            // 计算图片位置
            int x = (panelWidth - (int) (imageWidth * ratio)) / 2;
            int y = (panelHeight - (int) (imageHeight * ratio)) / 2;
            
            // 保存当前图形状态
            AffineTransform originalTransform = g2d.getTransform();
            
            // 应用缩放变换
            g2d.translate(x, y);
            g2d.scale(ratio, ratio);
            
            // 绘制水印
            WatermarkRenderer.previewTextWatermark(g2d, imageWidth, imageHeight, previewWatermark);
            
            // 恢复图形状态
            g2d.setTransform(originalTransform);
        } else {
            // 非自适应模式下绘制水印
            // 保存当前图形状态
            AffineTransform originalTransform = g2d.getTransform();
            
            // 应用缩放变换
            g2d.translate(offsetX, offsetY);
            g2d.scale(zoomFactor, zoomFactor);
            
            // 绘制水印
            WatermarkRenderer.previewTextWatermark(g2d, currentImage.getWidth(), currentImage.getHeight(), previewWatermark);
            
            // 恢复图形状态
            g2d.setTransform(originalTransform);
        }
    }
    
    private void drawStatusMessage(Graphics2D g2d) {
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        g2d.setFont(font);
        g2d.setColor(Color.BLACK);
        
        FontMetrics metrics = g2d.getFontMetrics();
        int x = 10;
        int y = getHeight() - metrics.getDescent() - 5;
        
        g2d.drawString(statusMessage, x, y);
    }
    
    // 显示图片
    public void displayImage(File file, ImageProcessor imageProcessor) {
        if (file == null || !file.exists()) {
            clearImage();
            return;
        }
        
        try {
            // 加载图片
            BufferedImage image = imageProcessor.loadImage(file);
            
            // 显示图片
            this.currentImage = image;
            this.currentFile = file;
            
            // 重置水印相关状态
            this.isWatermarkApplied = false;
            this.watermarkedImage = null;
            this.previewWatermark = null;
            
            // 重置缩放和偏移
            this.fitToScreen = true;
            this.zoomFactor = 1.0;
            this.offsetX = 0;
            this.offsetY = 0;
            
            // 更新状态信息
            updateStatusMessage();
            
            // 重绘
            repaint();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "加载图片失败: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            clearImage();
        }
    }
    
    // 清除图片
    public void clearImage() {
        currentImage = null;
        currentFile = null;
        watermarkedImage = null;
        previewWatermark = null;
        isWatermarkApplied = false;
        statusMessage = "就绪";
        repaint();
    }
    
    // 切换适应屏幕模式
    public void toggleFitToScreen() {
        if (currentImage == null) {
            return;
        }
        
        fitToScreen = !fitToScreen;
        
        if (fitToScreen) {
            // 重置缩放和偏移
            zoomFactor = 1.0;
            offsetX = 0;
            offsetY = 0;
        } else {
            // 计算当前缩放比例
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            
            int imageWidth = currentImage.getWidth();
            int imageHeight = currentImage.getHeight();
            
            double widthRatio = (double) panelWidth / imageWidth;
            double heightRatio = (double) panelHeight / imageHeight;
            zoomFactor = Math.min(widthRatio, heightRatio);
            
            // 居中显示
            offsetX = (panelWidth - (int) (imageWidth * zoomFactor)) / 2;
            offsetY = (panelHeight - (int) (imageHeight * zoomFactor)) / 2;
        }
        
        updateStatusMessage();
        repaint();
    }
    
    // 放大图片
    public void zoomIn() {
        if (currentImage == null) {
            return;
        }
        
        fitToScreen = false;
        zoomFactor *= 1.2;
        
        updateStatusMessage();
        repaint();
    }
    
    // 缩小图片
    public void zoomOut() {
        if (currentImage == null) {
            return;
        }
        
        fitToScreen = false;
        zoomFactor /= 1.2;
        
        // 确保缩放比例不会太小
        if (zoomFactor < 0.1) {
            zoomFactor = 0.1;
        }
        
        updateStatusMessage();
        repaint();
    }
    
    // 重置视图
    public void resetView() {
        if (currentImage == null) {
            return;
        }
        
        fitToScreen = true;
        zoomFactor = 1.0;
        offsetX = 0;
        offsetY = 0;
        
        updateStatusMessage();
        repaint();
    }
    
    // 获取当前显示的图片
    public BufferedImage getCurrentImage() {
        return currentImage;
    }
    
    // 获取当前显示的文件
    public File getCurrentFile() {
        return currentFile;
    }
    
    // 更新状态信息
    private void updateStatusMessage() {
        if (currentFile == null || currentImage == null) {
            statusMessage = "就绪";
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(currentFile.getName());
        sb.append(" (").append(currentImage.getWidth()).append("×").append(currentImage.getHeight()).append(")");
        
        if (isWatermarkApplied) {
            sb.append(" - 已应用水印");
        }
        
        if (!fitToScreen) {
            sb.append(" - 缩放: ").append(String.format("%.1f%%", zoomFactor * 100));
        }
        
        statusMessage = sb.toString();
    }
    
    // 设置状态信息
    public void setStatusMessage(String message) {
        this.statusMessage = message;
        repaint();
    }
    
    // 预览水印
    public void previewWatermark(TextWatermark watermark) {
        if (currentImage == null) {
            return;
        }
        
        this.previewWatermark = watermark;
        this.isWatermarkApplied = false;
        repaint();
    }
    
    // 清除水印预览
    public void clearWatermarkPreview() {
        this.previewWatermark = null;
        repaint();
    }
    
    // 应用水印
    public void applyWatermark(TextWatermark watermark) {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先选择一张图片", 
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try {
            // 渲染水印
            this.watermarkedImage = WatermarkRenderer.renderTextWatermark(currentImage, watermark);
            this.isWatermarkApplied = true;
            this.previewWatermark = null;
            
            // 更新状态信息
            updateStatusMessage();
            
            // 重绘
            repaint();
            
            JOptionPane.showMessageDialog(this, "水印应用成功", 
                    "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "应用水印失败: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 获取应用水印后的图片
    public BufferedImage getWatermarkedImage() {
        return isWatermarkApplied && watermarkedImage != null ? watermarkedImage : currentImage;
    }
    
    // 检查水印是否已应用
    public boolean isWatermarkApplied() {
        return isWatermarkApplied;
    }
}