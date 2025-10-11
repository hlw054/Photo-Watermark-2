package org.example;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.Objects;

/**
 * 水印模板类，用于保存和加载完整的水印设置
 */
public class WatermarkTemplate implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;          // 模板名称
    private String text;          // 水印文本
    private String fontName;      // 字体名称
    private int fontSize;         // 字体大小
    private boolean bold;         // 是否粗体
    private boolean italic;       // 是否斜体
    private Color color;          // 颜色
    private float opacity;        // 透明度
    private int position;         // 位置
    private double rotationAngle; // 旋转角度
    
    public WatermarkTemplate() {
        // 默认构造函数
    }
    
    /**
     * 从TextWatermark对象创建模板
     */
    public WatermarkTemplate(String name, TextWatermark watermark, int position) {
        this.name = name;
        this.text = watermark.getText();
        this.fontName = watermark.getFont().getFamily();
        this.fontSize = watermark.getFontSize();
        this.bold = watermark.isBold();
        this.italic = watermark.isItalic();
        this.color = watermark.getColor();
        this.opacity = watermark.getOpacity();
        this.position = position;
        this.rotationAngle = watermark.getRotationAngle();
    }
    
    /**
     * 应用模板到TextWatermark对象
     */
    public void applyTo(TextWatermark watermark) {
        watermark.setText(text);
        // 先设置字体大小、粗体和斜体，然后创建新字体
        watermark.setFontSize(fontSize);
        watermark.setBold(bold);
        watermark.setItalic(italic);
        // 创建并设置新字体
        Font font = watermark.createFont(fontName, fontSize, bold, italic);
        watermark.setFont(font);
        // 应用其他属性
        watermark.setColor(color);
        watermark.setOpacity(opacity);
        watermark.setRotationAngle(rotationAngle);
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getFontName() {
        return fontName;
    }
    
    public void setFontName(String fontName) {
        this.fontName = fontName;
    }
    
    public int getFontSize() {
        return fontSize;
    }
    
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }
    
    public boolean isBold() {
        return bold;
    }
    
    public void setBold(boolean bold) {
        this.bold = bold;
    }
    
    public boolean isItalic() {
        return italic;
    }
    
    public void setItalic(boolean italic) {
        this.italic = italic;
    }
    
    public Color getColor() {
        return color;
    }
    
    public void setColor(Color color) {
        this.color = color;
    }
    
    public float getOpacity() {
        return opacity;
    }
    
    public void setOpacity(float opacity) {
        this.opacity = opacity;
    }
    
    public int getPosition() {
        return position;
    }
    
    public void setPosition(int position) {
        this.position = position;
    }
    
    public double getRotationAngle() {
        return rotationAngle;
    }
    
    public void setRotationAngle(double rotationAngle) {
        this.rotationAngle = rotationAngle;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WatermarkTemplate that = (WatermarkTemplate) o;
        return Objects.equals(name, that.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
    
    @Override
    public String toString() {
        return name;
    }
}