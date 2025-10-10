package org.example;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Map;

public class WatermarkRenderer {
    
    // 绘制文本水印到图片上
    public static BufferedImage renderTextWatermark(BufferedImage originalImage, TextWatermark watermark) {
        // 创建一个可绘制的副本
        BufferedImage watermarkedImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        // 获取Graphics2D对象进行绘制
        Graphics2D g2d = watermarkedImage.createGraphics();

        try {
            // 绘制原始图片
            g2d.drawImage(originalImage, 0, 0, null);

            // 设置渲染提示，启用抗锯齿
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // 设置透明度
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, watermark.getOpacity()));

            // 设置字体和颜色
            g2d.setFont(watermark.getFont());
            g2d.setColor(watermark.getColor());

            // 绘制文本水印
            g2d.drawString(watermark.getText(), watermark.getX(), watermark.getY());

        } finally {
            // 释放资源
            g2d.dispose();
        }

        return watermarkedImage;
    }

    // 预览模式下绘制水印
    public static void previewTextWatermark(Graphics2D g2d, int imageWidth, int imageHeight, TextWatermark watermark) {
        // 保存当前的图形状态
        Composite originalComposite = g2d.getComposite();
        Font originalFont = g2d.getFont();
        Color originalColor = g2d.getColor();
        // 直接保存和恢复渲染提示，避免类型转换问题
        RenderingHints originalHints = g2d.getRenderingHints();

        try {
            // 设置渲染提示，启用抗锯齿
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // 设置透明度
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, watermark.getOpacity()));

            // 设置字体和颜色
            g2d.setFont(watermark.getFont());
            g2d.setColor(watermark.getColor());

            // 绘制文本水印
            g2d.drawString(watermark.getText(), watermark.getX(), watermark.getY());

        } finally {
            // 恢复原始的图形状态
            g2d.setComposite(originalComposite);
            g2d.setFont(originalFont);
            g2d.setColor(originalColor);
            g2d.setRenderingHints(originalHints);
        }
    }

    // 获取文本在指定字体下的边界矩形
    public static Rectangle getTextBounds(String text, Font font) {
        FontMetrics metrics = new Canvas().getFontMetrics(font);
        int width = metrics.stringWidth(text);
        int height = metrics.getHeight();
        int ascent = metrics.getAscent();
        
        return new Rectangle(0, -ascent, width, height);
    }
}