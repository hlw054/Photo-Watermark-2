package org.example;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public interface WatermarkService {
    /**
     * 添加文本水印到图片
     * @param image 原始图片
     * @param text 水印文本
     * @param font 字体
     * @param color 颜色
     * @param opacity 透明度（0.0-1.0）
     * @param position 水印位置
     * @param rotation 旋转角度（度）
     * @param tile 是否平铺水印
     * @return 添加水印后的图片
     */
    BufferedImage addTextWatermark(BufferedImage image, String text, Font font, Color color, float opacity, Point position, double rotation, boolean tile);
    
    /**
     * 添加图片水印到图片
     * @param targetImage 目标图片
     * @param watermarkImage 水印图片
     * @param opacity 透明度（0.0-1.0）
     * @param position 水印位置
     * @param rotation 旋转角度（度）
     * @param tile 是否平铺水印
     * @return 添加水印后的图片
     */
    BufferedImage addImageWatermark(BufferedImage targetImage, BufferedImage watermarkImage, float opacity, Point position, double rotation, boolean tile);
    
    /**
     * 批量处理图片添加水印
     * @param inputFiles 输入文件列表
     * @param outputDir 输出目录
     * @param watermarkConfig 水印配置
     * @throws IOException 当处理或保存文件失败时抛出
     */
    void batchProcessImages(File[] inputFiles, File outputDir, WatermarkConfig watermarkConfig) throws IOException;
    
    /**
     * 保存水印配置到文件
     * @param config 水印配置
     * @param file 目标文件
     * @throws IOException 当保存失败时抛出
     */
    void saveWatermarkConfig(WatermarkConfig config, File file) throws IOException;
    
    /**
     * 从文件加载水印配置
     * @param file 配置文件
     * @return 加载的水印配置
     * @throws IOException 当加载失败时抛出
     */
    WatermarkConfig loadWatermarkConfig(File file) throws IOException;
    
    /**
     * 水印配置类，用于存储水印的各种参数
     */
    class WatermarkConfig {
        private String type; // "text" 或 "image"
        private String text; // 文本内容
        private Font font; // 字体
        private Color color; // 颜色
        private float opacity; // 透明度
        private Point position; // 位置
        private double rotation; // 旋转角度
        private boolean tile; // 是否平铺
        private String imagePath; // 水印图片路径
        private float quality; // 输出质量
        private String format; // 输出格式
        
        // 构造器、getter和setter方法
        public WatermarkConfig() {
            // 默认配置
            this.opacity = 0.5f;
            this.rotation = 0;
            this.tile = false;
            this.quality = 0.9f;
            this.format = "jpg";
            this.position = new Point(0, 0);
        }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        
        public Font getFont() { return font; }
        public void setFont(Font font) { this.font = font; }
        
        public Color getColor() { return color; }
        public void setColor(Color color) { this.color = color; }
        
        public float getOpacity() { return opacity; }
        public void setOpacity(float opacity) { this.opacity = opacity; }
        
        public Point getPosition() { return position; }
        public void setPosition(Point position) { this.position = position; }
        
        public double getRotation() { return rotation; }
        public void setRotation(double rotation) { this.rotation = rotation; }
        
        public boolean isTile() { return tile; }
        public void setTile(boolean tile) { this.tile = tile; }
        
        public String getImagePath() { return imagePath; }
        public void setImagePath(String imagePath) { this.imagePath = imagePath; }
        
        public float getQuality() { return quality; }
        public void setQuality(float quality) { this.quality = quality; }
        
        public String getFormat() { return format; }
        public void setFormat(String format) { this.format = format; }
    }
}