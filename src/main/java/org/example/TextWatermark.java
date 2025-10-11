package org.example;

import java.awt.*;
import java.awt.Color;
import java.awt.Font;

public class TextWatermark {
    private String text;          // 水印文本内容
    private Font font;            // 字体
    private Color color;          // 颜色
    private float opacity;        // 透明度 (0.0-1.0)
    private int x, y;             // 位置坐标
    private boolean bold;         // 是否粗体
    private boolean italic;       // 是否斜体
    private int fontSize;         // 字体大小（基于1000像素基准）
    private double rotationAngle; // 旋转角度 (0-360度)

    // 构造函数，设置默认值
    public TextWatermark() {
        this.text = "Watermark";
        this.fontSize = 24;
        this.bold = false;
        this.italic = false;
        this.font = createFont();
        this.color = Color.BLACK;
        this.opacity = 1.0f; // 透明度100%
        this.x = 0;
        this.y = 0;
        this.rotationAngle = 0.0;
    }

    // 创建字体对象
    private Font createFont() {
        int style = Font.PLAIN;
        if (bold) style |= Font.BOLD;
        if (italic) style |= Font.ITALIC;
        
        // 优先使用Arial字体
        Font arialFont = new Font("Arial", style, fontSize);
        if (!arialFont.getFamily().equals(Font.DIALOG)) {
            return arialFont;
        }
        
        // 如果Arial不可用，再尝试其他字体
        // 列出所有可能的中文字体选项
        String[] chineseFontNames = {
            "SimHei",            // 黑体
            "Microsoft YaHei",   // 微软雅黑
            "Microsoft YaHei UI",// 微软雅黑UI
            "WenQuanYi Micro Hei", // 文泉驿微米黑
            "Heiti TC",          // 黑体-简
            "SimSun",            // 宋体
            "FangSong",          // 仿宋
            "KaiTi",             // 楷体
            Font.SANS_SERIF       // 系统默认无衬线字体
        };
        
        // 尝试找到系统上可用的中文字体
        for (String fontName : chineseFontNames) {
            // 尝试创建字体，Java在字体不存在时不会抛出异常，而是会使用默认字体
            // 因此我们可以直接尝试创建并检查字体名称是否与请求的相同
            Font font = new Font(fontName, style, fontSize);
            if (!font.getFamily().equals(Font.DIALOG) || fontName.equals(Font.SANS_SERIF)) {
                // 如果字体不是默认的DIALOG字体，或者是用户明确指定的默认字体，则使用它
                return font;
            }
        }
        
        // 如果所有尝试都失败，回退到系统默认字体
        return new Font(Font.SANS_SERIF, style, fontSize);
    }

    // Getter和Setter方法
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Font getFont() {
        return font;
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
        // 确保透明度在有效范围内
        this.opacity = Math.max(0.0f, Math.min(1.0f, opacity));
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public double getRotationAngle() {
        return rotationAngle;
    }

    public void setRotationAngle(double angle) {
        // 确保角度在0-360度范围内
        this.rotationAngle = ((angle % 360) + 360) % 360;
    }

    public boolean isBold() {
        return bold;
    }

    public void setBold(boolean bold) {
        this.bold = bold;
        this.font = createFont(); // 重新创建字体
    }

    public boolean isItalic() {
        return italic;
    }

    public void setItalic(boolean italic) {
        this.italic = italic;
        this.font = createFont(); // 重新创建字体
    }

    public int getFontSize() {
        return fontSize;
    }
    
    public void setFont(Font font) {
        this.font = font;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        this.font = createFont(); // 重新创建字体
    }

    // 设置水印在图片上的居中位置
    public void setCenterPosition(int imageWidth, int imageHeight) {
        FontMetrics metrics = new Canvas().getFontMetrics(font);
        int textWidth = metrics.stringWidth(text);
        int textHeight = metrics.getHeight();
        
        this.x = (imageWidth - textWidth) / 2;
        this.y = (imageHeight + textHeight / 2) / 2;
    }
}