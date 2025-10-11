package org.example;

import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;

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
        this.fontSize = 18; // 减小默认字体大小，使竖长变短
        this.bold = false;
        this.italic = false;
        this.font = createFont();
        this.color = Color.BLACK;
        this.opacity = 1.0f; // 透明度100%
        this.x = 0;
        this.y = 0;
        this.rotationAngle = 0.0;
    }

    // 创建字体对象 - 私有方法，使用当前类属性
    private Font createFont() {
        return createFont("Arial", fontSize, bold, italic);
    }
    
    // 创建字体对象 - 公共方法，带参数
    public Font createFont(String fontName, int fontSize, boolean bold, boolean italic) {
        int style = Font.PLAIN;
        if (bold) style |= Font.BOLD;
        if (italic) style |= Font.ITALIC;
        
        // 创建基础字体
        Font baseFont;
        
        // 优先尝试使用指定的字体
        baseFont = new Font(fontName, style, fontSize);
        if (baseFont.getFamily().equals(Font.DIALOG)) {
            // 如果指定的字体不可用，尝试其他中文字体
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
            for (String availableFontName : chineseFontNames) {
                baseFont = new Font(availableFontName, style, fontSize);
                if (!baseFont.getFamily().equals(Font.DIALOG) || availableFontName.equals(Font.SANS_SERIF)) {
                    break;
                }
            }
        }
        
        // 创建FontMetrics来获取字体的实际尺寸
        FontMetrics metrics = new Canvas().getFontMetrics(baseFont);
        int fontHeight = metrics.getHeight();
        
        // 计算缩放因子，使水印呈现横长竖短的效果
        // 水平方向稍微拉伸，垂直方向稍微压缩
        double horizontalScale = 1.1; // 水平方向增加10%
        double verticalScale = 0.9;   // 垂直方向减少10%
        
        // 创建字体变换
        AffineTransform transform = new AffineTransform();
        transform.scale(horizontalScale, verticalScale);
        
        // 创建变换后的字体
        Font transformedFont = baseFont.deriveFont(transform);
        
        return transformedFont;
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