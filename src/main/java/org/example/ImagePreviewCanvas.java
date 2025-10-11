package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImagePreviewCanvas extends JPanel {
    private BufferedImage currentImage; // 显示的图片（可能被缩放）
    private BufferedImage originalImage; // 原始图片（保持不变）
    private BufferedImage watermarkedImage;
    private File currentFile;
    private String statusMessage = "就绪";
    private boolean fitToScreen = true;
    private double zoomFactor = 1.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private boolean isDragging = false;
    private boolean isWatermarkDragging = false;
    private int lastMouseX = 0;
    private int lastMouseY = 0;
    private TextWatermark previewWatermark; // 预览水印
    private boolean isWatermarkApplied = false; // 水印是否已应用
    private Point coordinateDisplayPoint; // 坐标显示位置
    private JLabel coordinateLabel; // 坐标显示标签
    private WatermarkConfigPanel watermarkConfigPanel;
    
    public ImagePreviewCanvas() {
        initComponents();
        setupMouseListeners();
        
        // 初始化坐标显示标签
        coordinateLabel = new JLabel();
        coordinateLabel.setForeground(Color.BLUE);
        coordinateLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        coordinateLabel.setBorder(BorderFactory.createEtchedBorder());
        coordinateLabel.setVisible(false);
        setLayout(null);
        add(coordinateLabel);
    }
    
    // 设置水印配置面板，用于图片加载后通知更新水印位置
    public void setWatermarkConfigPanel(WatermarkConfigPanel panel) {
        this.watermarkConfigPanel = panel;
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
                if (previewWatermark != null && !isWatermarkApplied && isPointInWatermark(evt.getPoint())) {
                    // 开始拖拽水印
                    isWatermarkDragging = true;
                    lastMouseX = evt.getX();
                    lastMouseY = evt.getY();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    
                    // 显示坐标标签
                    if (coordinateDisplayPoint == null) {
                        coordinateDisplayPoint = new Point();
                    }
                    updateCoordinateLabel(evt.getPoint());
                    coordinateLabel.setVisible(true);
                } else if (!fitToScreen && currentImage != null) {
                    // 开始拖拽图片
                    isDragging = true;
                    lastMouseX = evt.getX();
                    lastMouseY = evt.getY();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (isWatermarkDragging) {
                    isWatermarkDragging = false;
                    setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    coordinateLabel.setVisible(false);
                } else if (isDragging) {
                    isDragging = false;
                    setCursor(Cursor.getDefaultCursor());
                }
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
                if (isWatermarkDragging && previewWatermark != null && !isWatermarkApplied) {
                    // 拖拽水印
                    dragWatermark(evt);
                    updateCoordinateLabel(evt.getPoint());
                    repaint();
                } else if (isDragging && currentImage != null && !fitToScreen) {
                    // 拖拽图片
                    int deltaX = evt.getX() - lastMouseX;
                    int deltaY = evt.getY() - lastMouseY;
                    
                    offsetX += deltaX;
                    offsetY += deltaY;
                    
                    lastMouseX = evt.getX();
                    lastMouseY = evt.getY();
                    
                    repaint();
                }
            }
            
            @Override
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                // 当鼠标悬停在水印上时，显示移动光标
                if (previewWatermark != null && !isWatermarkApplied && isPointInWatermark(evt.getPoint())) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                } else {
                    setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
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
    
    // 检查点是否在水印区域内
     private boolean isPointInWatermark(Point point) {
         if (previewWatermark == null || currentImage == null) {
             return false;
         }
         
         // 计算水印在画布上的实际位置
         int imageX = 0, imageY = 0;
         double ratio = 1.0;
         
         if (fitToScreen) {
             // 自适应模式下的坐标转换
             int panelWidth = getWidth();
             int panelHeight = getHeight();
             
             int imageWidth = currentImage.getWidth();
             int imageHeight = currentImage.getHeight();
             
             // 计算缩放比例
             double widthRatio = (double) (panelWidth - 40) / imageWidth;
             double heightRatio = (double) (panelHeight - 40) / imageHeight;
             ratio = Math.min(widthRatio, heightRatio);
             
             // 计算图片位置
             imageX = (panelWidth - (int) (imageWidth * ratio)) / 2;
             imageY = (panelHeight - (int) (imageHeight * ratio)) / 2;
         } else {
             // 非自适应模式下的坐标转换
             imageX = offsetX;
             imageY = offsetY;
             ratio = zoomFactor;
         }
         
         // 获取水印文本边界
         Rectangle textBounds = WatermarkRenderer.getTextBounds(previewWatermark.getText(), previewWatermark.getFont());
         
         // 计算水印在画布上的边界
         int watermarkX = (int) (imageX + previewWatermark.getX() * ratio);
         int watermarkY = (int) (imageY + previewWatermark.getY() * ratio);
         int watermarkWidth = (int) (textBounds.width * ratio);
         int watermarkHeight = (int) (textBounds.height * ratio);
         
         // 创建水印边界矩形（考虑额外点击区域）
         Rectangle watermarkRect = new Rectangle(
             watermarkX - 10, // 额外留出10px的点击区域
             watermarkY - watermarkHeight - 10,
             watermarkWidth + 20,
             watermarkHeight + 20
         );
         
         // 检查点击点是否在水印区域内
         return watermarkRect.contains(point);
     }
    
    // 拖拽水印
     private void dragWatermark(java.awt.event.MouseEvent evt) {
         if (previewWatermark == null || currentImage == null) {
             return;
         }
         
         int deltaX = evt.getX() - lastMouseX;
         int deltaY = evt.getY() - lastMouseY;
         
         // 计算实际的水印坐标增量（考虑缩放）
         double ratio = 1.0;
         
         if (fitToScreen) {
             // 自适应模式下的缩放比例
             int panelWidth = getWidth();
             int panelHeight = getHeight();
             
             int imageWidth = currentImage.getWidth();
             int imageHeight = currentImage.getHeight();
             
             double widthRatio = (double) (panelWidth - 40) / imageWidth;
             double heightRatio = (double) (panelHeight - 40) / imageHeight;
             ratio = Math.min(widthRatio, heightRatio);
         } else {
             // 非自适应模式下的缩放比例
             ratio = zoomFactor;
         }
         
         // 计算水印坐标增量（像素坐标转换为图片坐标）
         int watermarkDeltaX = (int) (deltaX / ratio);
         int watermarkDeltaY = (int) (deltaY / ratio);
         
         // 更新水印位置
         int newX = previewWatermark.getX() + watermarkDeltaX;
         int newY = previewWatermark.getY() + watermarkDeltaY;
         
         // 限制水印在图片范围内
         if (currentImage != null) {
             int imageWidth = currentImage.getWidth();
             int imageHeight = currentImage.getHeight();
             
             // 防止水印超出图片边界
             newX = Math.max(0, Math.min(imageWidth - 10, newX));
             newY = Math.max(20, Math.min(imageHeight - 10, newY));
         }
         
         // 设置水印新位置
         previewWatermark.setX(newX);
         previewWatermark.setY(newY);
         
         // 更新鼠标位置
         lastMouseX = evt.getX();
         lastMouseY = evt.getY();
     }
    
    // 更新坐标标签
    private void updateCoordinateLabel(Point point) {
        if (coordinateDisplayPoint != null) {
            coordinateDisplayPoint.setLocation(point);
            coordinateLabel.setText(String.format("X: %d, Y: %d", point.x, point.y));
            coordinateLabel.setBounds(point.x + 10, point.y - 30, 100, 20);
        }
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
                // 绘制水印拖拽区域和轮廓（如果正在拖拽）
                if (isWatermarkDragging) {
                    drawWatermarkDraggingVisuals(g2d);
                }
                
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
            
            // 保存原始图片
            this.originalImage = image;
            
            // 获取原始尺寸
            int width = image.getWidth();
            int height = image.getHeight();
            
            // 无论原始尺寸大小，都等比缩放到最大边1000像素
            double scale = 1000.0 / Math.max(width, height);
            int newWidth = (int) (width * scale);
            int newHeight = (int) (height * scale);
            
            // 创建缩放后的图片
            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = resizedImage.createGraphics();
            
            // 设置高质量缩放
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 绘制缩放后的图片
            g2d.drawImage(image, 0, 0, newWidth, newHeight, null);
            g2d.dispose();
            
            // 显示缩放后的图片
            this.currentImage = resizedImage;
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
            
            // 通知水印配置面板更新水印位置
            if (watermarkConfigPanel != null) {
                watermarkConfigPanel.updateWatermarkPosition();
            }
            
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
        originalImage = null; // 清除原始图片引用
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
        
        // 显示原始图片尺寸，而不是缩放后的尺寸
        if (originalImage != null) {
            sb.append(" (").append(originalImage.getWidth()).append("×").append(originalImage.getHeight()).append(")");
        } else {
            sb.append(" (").append(currentImage.getWidth()).append("×").append(currentImage.getHeight()).append(")");
        }
        
        if (isWatermarkApplied) {
            sb.append(" - 已应用水印");
        }
        
        if (!fitToScreen) {
            sb.append(" - 缩放: " ).append(String.format("%.1f%%", zoomFactor * 100));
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
        
        // 如果已经有预览水印，则保留其位置信息
        if (this.previewWatermark != null) {
            // 保存当前位置
            int currentX = this.previewWatermark.getX();
            int currentY = this.previewWatermark.getY();
            
            // 设置新水印并恢复位置
            this.previewWatermark = watermark;
            this.previewWatermark.setX(currentX);
            this.previewWatermark.setY(currentY);
        } else {
            // 如果是新水印，则直接设置
            this.previewWatermark = watermark;
        }
        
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
    
    // 应用水印并保存
    public void applyWatermarkAndSave(TextWatermark watermark) {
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
            
            // 显示保存对话框
            showSaveImageDialog();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "应用水印失败: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 显示保存图片对话框
    private void showSaveImageDialog() {
        if (watermarkedImage == null || currentFile == null) {
            return;
        }
        
        // 创建保存对话框面板
        JPanel savePanel = new JPanel(new BorderLayout(5, 2));
        savePanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // 输出文件夹选择
        JPanel folderPanel = new JPanel(new BorderLayout(5, 2));
        folderPanel.setBorder(BorderFactory.createTitledBorder("输出文件夹"));
        
        JTextField folderPathField = new JTextField(30);
        JButton browseFolderButton = new JButton("浏览...");
        
        // 默认输出文件夹设置为当前文件所在目录的父目录，以避免覆盖原图
        File parentDir = currentFile.getParentFile();
        if (parentDir != null && parentDir.getParentFile() != null) {
            folderPathField.setText(parentDir.getParentFile().getAbsolutePath());
        } else if (parentDir != null) {
            folderPathField.setText(parentDir.getAbsolutePath());
        }
        
        browseFolderButton.addActionListener(e -> {
            JFileChooser folderChooser = new JFileChooser();
            folderChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (!folderPathField.getText().isEmpty()) {
                folderChooser.setCurrentDirectory(new File(folderPathField.getText()));
            }
            
            int returnVal = folderChooser.showOpenDialog(this);
            if (returnVal == JFileChooser.APPROVE_OPTION) {
                File selectedFolder = folderChooser.getSelectedFile();
                // 检查是否是原文件夹
                if (parentDir != null && selectedFolder.equals(parentDir)) {
                    JOptionPane.showMessageDialog(this, 
                            "为防止覆盖原图，禁止导出到原文件夹！", 
                            "提示", JOptionPane.WARNING_MESSAGE);
                } else {
                    folderPathField.setText(selectedFolder.getAbsolutePath());
                }
            }
        });
        
        folderPanel.add(folderPathField, BorderLayout.CENTER);
        folderPanel.add(browseFolderButton, BorderLayout.EAST);
        
        // 文件命名规则
        JPanel namingPanel = new JPanel(new GridLayout(0, 1, 1, 1));
        namingPanel.setBorder(BorderFactory.createTitledBorder("文件命名规则"));
        
        ButtonGroup namingGroup = new ButtonGroup();
        JRadioButton keepOriginalName = new JRadioButton("保留原文件名");
        keepOriginalName.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        JRadioButton addPrefix = new JRadioButton("添加自定义前缀");
        addPrefix.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        JRadioButton addSuffix = new JRadioButton("添加自定义后缀");
        addSuffix.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        keepOriginalName.setSelected(true);
        
        JTextField prefixField = new JTextField("wm_");
        prefixField.setPreferredSize(new Dimension(100, 16)); // 进一步减小高度
        prefixField.setEnabled(false);
        JTextField suffixField = new JTextField("_watermarked");
        suffixField.setPreferredSize(new Dimension(150, 16)); // 进一步减小高度
        suffixField.setEnabled(false);
        
        addPrefix.addActionListener(e -> {
            prefixField.setEnabled(true);
            suffixField.setEnabled(false);
        });
        
        addSuffix.addActionListener(e -> {
            prefixField.setEnabled(false);
            suffixField.setEnabled(true);
        });
        
        keepOriginalName.addActionListener(e -> {
            prefixField.setEnabled(false);
            suffixField.setEnabled(false);
        });
        
        namingGroup.add(keepOriginalName);
        namingGroup.add(addPrefix);
        namingGroup.add(addSuffix);
        
        JPanel prefixPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        JLabel prefixLabel = new JLabel("前缀: ");
        prefixLabel.setPreferredSize(new Dimension(50, 16)); // 进一步减小高度
        prefixPanel.add(prefixLabel);
        prefixPanel.add(prefixField);
        
        JPanel suffixPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        JLabel suffixLabel = new JLabel("后缀: ");
        suffixLabel.setPreferredSize(new Dimension(50, 16)); // 进一步减小高度
        suffixPanel.add(suffixLabel);
        suffixPanel.add(suffixField);
        
        namingPanel.add(keepOriginalName);
        namingPanel.add(addPrefix);
        namingPanel.add(prefixPanel);
        namingPanel.add(addSuffix);
        namingPanel.add(suffixPanel);
        
        // 图片尺寸调整
        JPanel resizePanel = new JPanel(new GridLayout(0, 1, 1, 1));
        resizePanel.setBorder(BorderFactory.createTitledBorder("图片尺寸调整"));
        
        JPanel resizeOptionsPanel = new JPanel(new GridLayout(0, 1, 1, 1));
        resizeOptionsPanel.setEnabled(false);
        
        ButtonGroup resizeGroup = new ButtonGroup();
        JRadioButton resizeByWidth = new JRadioButton("按宽度调整");
        resizeByWidth.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        JRadioButton resizeByHeight = new JRadioButton("按高度调整");
        resizeByHeight.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        JRadioButton resizeByPercent = new JRadioButton("按百分比调整");
        resizeByPercent.setPreferredSize(new Dimension(200, 16)); // 进一步减小高度
        resizeByPercent.setSelected(true);
        
        JTextField widthField = new JTextField(5);
        widthField.setPreferredSize(new Dimension(80, 16)); // 进一步减小高度
        widthField.setText(String.valueOf(currentImage.getWidth()));
        widthField.setEnabled(false);
        
        JTextField heightField = new JTextField(5);
        heightField.setPreferredSize(new Dimension(80, 16)); // 进一步减小高度
        heightField.setText(String.valueOf(currentImage.getHeight()));
        heightField.setEnabled(false);
        
        JTextField percentField = new JTextField(5);
        percentField.setPreferredSize(new Dimension(60, 16)); // 进一步减小高度
        percentField.setText("100");
        
        resizeByWidth.addActionListener(e -> {
            widthField.setEnabled(true);
            heightField.setEnabled(false);
            percentField.setEnabled(false);
        });
        
        resizeByHeight.addActionListener(e -> {
            widthField.setEnabled(false);
            heightField.setEnabled(true);
            percentField.setEnabled(false);
        });
        
        resizeByPercent.addActionListener(e -> {
            widthField.setEnabled(false);
            heightField.setEnabled(false);
            percentField.setEnabled(true);
        });
        
        resizeGroup.add(resizeByWidth);
        resizeGroup.add(resizeByHeight);
        resizeGroup.add(resizeByPercent);
        
        JPanel widthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        widthPanel.add(new JLabel("宽度: "));
        widthPanel.add(widthField);
        widthPanel.add(new JLabel("像素"));
        
        JPanel heightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        heightPanel.add(new JLabel("高度: "));
        heightPanel.add(heightField);
        heightPanel.add(new JLabel("像素"));
        
        JPanel percentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        percentPanel.add(new JLabel("百分比: "));
        percentPanel.add(percentField);
        percentPanel.add(new JLabel("%"));
        
        resizeOptionsPanel.add(resizeByWidth);
        resizeOptionsPanel.add(widthPanel);
        resizeOptionsPanel.add(resizeByHeight);
        resizeOptionsPanel.add(heightPanel);
        resizeOptionsPanel.add(resizeByPercent);
        resizeOptionsPanel.add(percentPanel);
        resizeOptionsPanel.setEnabled(true); // 默认启用尺寸调整
        
        resizePanel.add(resizeOptionsPanel);
        
        // 添加所有面板到主面板
        JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 1, 1)); // 进一步减小垂直间距
        optionsPanel.add(namingPanel);
        optionsPanel.add(resizePanel);
        
        savePanel.add(folderPanel, BorderLayout.NORTH);
        savePanel.add(optionsPanel, BorderLayout.CENTER);
        
        // 创建自定义对话框，设置为3:2比例
        JDialog saveDialog = new JDialog((Window) SwingUtilities.getWindowAncestor(this), "保存图片", Dialog.ModalityType.APPLICATION_MODAL);
        saveDialog.setSize(900, 600); // 设置为3:2比例（900x600）
        saveDialog.setLocationRelativeTo(this); // 居中显示
        
        // 添加滚动面板以确保内容可滚动
        JScrollPane scrollPane = new JScrollPane(savePanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 3)); // 进一步减小垂直间距
        JButton okButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        
        // 设置按钮大小
        okButton.setPreferredSize(new Dimension(100, 30));
        cancelButton.setPreferredSize(new Dimension(100, 30));
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        // 设置对话框内容
        JPanel dialogContent = new JPanel(new BorderLayout(0, 3)); // 进一步减小垂直间距
        dialogContent.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // 减小边距
        dialogContent.add(scrollPane, BorderLayout.CENTER);
        dialogContent.add(buttonPanel, BorderLayout.SOUTH);
        
        saveDialog.setContentPane(dialogContent);
        
        // 初始化结果变量
        final int[] result = {JOptionPane.CANCEL_OPTION};
        
        // 设置按钮事件
        okButton.addActionListener(e -> {
            result[0] = JOptionPane.OK_OPTION;
            saveDialog.dispose();
        });
        
        cancelButton.addActionListener(e -> {
            result[0] = JOptionPane.CANCEL_OPTION;
            saveDialog.dispose();
        });
        
        // 显示对话框并等待用户操作
        saveDialog.setVisible(true);
        
        if (result[0] == JOptionPane.OK_OPTION) {
            // 获取选中的选项
            String folderPath = folderPathField.getText();
            if (folderPath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择输出文件夹", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            File outputFolder = new File(folderPath);
            if (!outputFolder.exists()) {
                if (!outputFolder.mkdirs()) {
                    JOptionPane.showMessageDialog(this, "无法创建输出文件夹", 
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            // 处理文件名
            String originalName = currentFile.getName();
            String baseName;
            String extension;
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex > 0) {
                baseName = originalName.substring(0, dotIndex);
                extension = originalName.substring(dotIndex + 1).toLowerCase();
            } else {
                baseName = originalName;
                extension = "png";
            }
            
            String newFileName;
            if (keepOriginalName.isSelected()) {
                newFileName = originalName;
            } else if (addPrefix.isSelected()) {
                newFileName = prefixField.getText() + baseName + "." + extension;
            } else {
                newFileName = baseName + suffixField.getText() + "." + extension;
            }
            
            File outputFile = new File(outputFolder, newFileName);
            
            // 检查文件是否存在
            int counter = 1;
            while (outputFile.exists()) {
                String newName;
                if (keepOriginalName.isSelected()) {
                    newName = baseName + "(" + counter + ")." + extension;
                } else if (addPrefix.isSelected()) {
                    newName = prefixField.getText() + baseName + "(" + counter + ")." + extension;
                } else {
                    newName = baseName + suffixField.getText() + "(" + counter + ")." + extension;
                }
                outputFile = new File(outputFolder, newName);
                counter++;
            }
            
            // 处理图片尺寸调整
            BufferedImage finalImage = watermarkedImage;
            int newWidth = finalImage.getWidth();
            int newHeight = finalImage.getHeight();
            
            try {
                if (resizeByWidth.isSelected()) {
                    newWidth = Integer.parseInt(widthField.getText());
                    double ratio = (double) newWidth / finalImage.getWidth();
                    newHeight = (int) (finalImage.getHeight() * ratio);
                } else if (resizeByHeight.isSelected()) {
                    newHeight = Integer.parseInt(heightField.getText());
                    double ratio = (double) newHeight / finalImage.getHeight();
                    newWidth = (int) (finalImage.getWidth() * ratio);
                } else {
                    int percent = Integer.parseInt(percentField.getText());
                        newWidth = (int) (finalImage.getWidth() * percent / 100.0);
                        newHeight = (int) (finalImage.getHeight() * percent / 100.0);
                    }
                    
                    // 创建调整尺寸后的图片
                    BufferedImage resizedImage = new BufferedImage(
                            newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = resizedImage.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.drawImage(finalImage, 0, 0, newWidth, newHeight, null);
                    g.dispose();
                    
                    finalImage = resizedImage;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "无效的尺寸值", 
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            
            // 保存图片
            try {
                ImageIO.write(finalImage, extension, outputFile);
                JOptionPane.showMessageDialog(this, 
                        "图片已成功保存到:\n" + outputFile.getAbsolutePath(), 
                        "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, 
                        "保存图片失败: " + ex.getMessage(), 
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 设置水印到指定的九宫格位置
     * @param position 九宫格位置常量
     */
    public void setWatermarkToPosition(int position) {
        if (previewWatermark == null || currentImage == null) {
            return;
        }
        
        WatermarkPositionManager.setWatermarkToPosition(
            previewWatermark, 
            currentImage.getWidth(), 
            currentImage.getHeight(), 
            position
        );
        
        repaint();
    }
    
    /**
     * 设置水印旋转角度
     * @param angle 旋转角度（0-360度）
     */
    public void setWatermarkRotation(double angle) {
        if (previewWatermark == null) {
            return;
        }
        
        previewWatermark.setRotationAngle(angle);
        repaint();
    }
    
    /**
     * 获取当前水印的旋转角度
     * @return 当前旋转角度
     */
    public double getWatermarkRotation() {
        return previewWatermark != null ? previewWatermark.getRotationAngle() : 0.0;
    }
    
    /**
     * 从另一个预览画布同步水印设置，用于多图片同步预览
     * @param sourceCanvas 源预览画布
     */
    public void syncWatermarkSettings(ImagePreviewCanvas sourceCanvas) {
        if (sourceCanvas == null || sourceCanvas.previewWatermark == null || currentImage == null) {
            return;
        }
        
        // 创建新的水印对象，复制源水印的所有属性
        TextWatermark sourceWatermark = sourceCanvas.previewWatermark;
        TextWatermark newWatermark = new TextWatermark();
        newWatermark.setText(sourceWatermark.getText());
        newWatermark.setColor(sourceWatermark.getColor());
        newWatermark.setOpacity(sourceWatermark.getOpacity());
        newWatermark.setBold(sourceWatermark.isBold());
        newWatermark.setItalic(sourceWatermark.isItalic());
        newWatermark.setFontSize(sourceWatermark.getFontSize());
        newWatermark.setRotationAngle(sourceWatermark.getRotationAngle());
        
        // 保持相同的相对位置
        if (sourceCanvas.currentImage != null) {
            double xRatio = (double) sourceWatermark.getX() / sourceCanvas.currentImage.getWidth();
            double yRatio = (double) sourceWatermark.getY() / sourceCanvas.currentImage.getHeight();
            
            int newX = (int) (xRatio * currentImage.getWidth());
            int newY = (int) (yRatio * currentImage.getHeight());
            
            newWatermark.setX(newX);
            newWatermark.setY(newY);
            
            // 确保水印在新图片范围内
            WatermarkPositionManager.ensureWatermarkInBounds(
                newWatermark, 
                currentImage.getWidth(), 
                currentImage.getHeight()
            );
        }
        
        // 设置新的水印预览
        this.previewWatermark = newWatermark;
        this.isWatermarkApplied = false;
        
        repaint();
    }
    
    // 获取应用水印后的图片
    public BufferedImage getWatermarkedImage() {
        return isWatermarkApplied && watermarkedImage != null ? watermarkedImage : currentImage;
    }
    
    // 检查水印是否已应用
    public boolean isWatermarkApplied() {
        return isWatermarkApplied;
    }
    
    // 绘制水印拖拽视觉效果
    private void drawWatermarkDraggingVisuals(Graphics2D g2d) {
        if (previewWatermark == null || currentImage == null) {
            return;
        }
        
        // 计算水印在画布上的实际位置
        int imageX = 0, imageY = 0;
        double ratio = 1.0;
        
        if (fitToScreen) {
            // 自适应模式下的坐标转换
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            
            int imageWidth = currentImage.getWidth();
            int imageHeight = currentImage.getHeight();
            
            // 计算缩放比例
            double widthRatio = (double) (panelWidth - 40) / imageWidth;
            double heightRatio = (double) (panelHeight - 40) / imageHeight;
            ratio = Math.min(widthRatio, heightRatio);
            
            // 计算图片位置
            imageX = (panelWidth - (int) (imageWidth * ratio)) / 2;
            imageY = (panelHeight - (int) (imageHeight * ratio)) / 2;
        } else {
            // 非自适应模式下的坐标转换
            imageX = offsetX;
            imageY = offsetY;
            ratio = zoomFactor;
        }
        
        // 获取水印文本边界
        Rectangle textBounds = WatermarkRenderer.getTextBounds(previewWatermark.getText(), previewWatermark.getFont());
        
        // 计算水印在画布上的边界
        int watermarkX = (int) (imageX + previewWatermark.getX() * ratio);
        int watermarkY = (int) (imageY + previewWatermark.getY() * ratio);
        int watermarkWidth = (int) (textBounds.width * ratio);
        int watermarkHeight = (int) (textBounds.height * ratio);
        
        // 保存当前图形状态
        Color originalColor = g2d.getColor();
        Stroke originalStroke = g2d.getStroke();
        Composite originalComposite = g2d.getComposite();
        
        try {
            // 绘制水印拖拽区域（半透明绿色填充）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
            g2d.setColor(Color.GREEN);
            g2d.fillRect(
                watermarkX - 10, // 额外留出10px的点击区域
                watermarkY - watermarkHeight - 10,
                watermarkWidth + 20,
                watermarkHeight + 20
            );
            
            // 绘制水印轮廓（蓝色虚线边框）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            g2d.drawRect(
                watermarkX - 10,
                watermarkY - watermarkHeight - 10,
                watermarkWidth + 20,
                watermarkHeight + 20
            );
            
        } finally {
            // 恢复图形状态
            g2d.setColor(originalColor);
            g2d.setStroke(originalStroke);
            g2d.setComposite(originalComposite);
        }
    }
}