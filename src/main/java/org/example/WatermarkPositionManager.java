package org.example;

import java.awt.*;

public class WatermarkPositionManager {
    // 九宫格位置常量
    public static final int TOP_LEFT = 1;
    public static final int TOP_CENTER = 2;
    public static final int TOP_RIGHT = 3;
    public static final int MIDDLE_LEFT = 4;
    public static final int MIDDLE_CENTER = 5;
    public static final int MIDDLE_RIGHT = 6;
    public static final int BOTTOM_LEFT = 7;
    public static final int BOTTOM_CENTER = 8;
    public static final int BOTTOM_RIGHT = 9;
    
    // 默认边距
    private static final int DEFAULT_MARGIN = 12;
    
    /**
     * 设置水印到指定的九宫格位置
     * @param watermark 水印对象
     * @param imageWidth 图片宽度
     * @param imageHeight 图片高度
     * @param position 九宫格位置
     */
    public static void setWatermarkToPosition(TextWatermark watermark, int imageWidth, int imageHeight, int position) {
        if (watermark == null) {
            return;
        }
        
        // 获取文本尺寸
        Rectangle textBounds = WatermarkRenderer.getTextBounds(watermark.getText(), watermark.getFont());
        int textWidth = textBounds.width;
        int textHeight = textBounds.height;
        
        int x = 0;
        int y = 0;
        
        // 根据位置设置水印坐标
        switch (position) {
            case TOP_LEFT:
                x = DEFAULT_MARGIN;
                y = DEFAULT_MARGIN + textHeight;
                break;
            case TOP_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = DEFAULT_MARGIN + textHeight;
                break;
            case TOP_RIGHT:
                x = imageWidth - DEFAULT_MARGIN - textWidth;
                y = DEFAULT_MARGIN + textHeight;
                break;
            case MIDDLE_LEFT:
                x = DEFAULT_MARGIN;
                y = (imageHeight + textHeight) / 2;
                break;
            case MIDDLE_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = (imageHeight + textHeight) / 2;
                break;
            case MIDDLE_RIGHT:
                x = imageWidth - DEFAULT_MARGIN - textWidth;
                y = (imageHeight + textHeight) / 2;
                break;
            case BOTTOM_LEFT:
                x = DEFAULT_MARGIN;
                y = imageHeight - DEFAULT_MARGIN;
                break;
            case BOTTOM_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = imageHeight - DEFAULT_MARGIN;
                break;
            case BOTTOM_RIGHT:
                x = imageWidth - DEFAULT_MARGIN - textWidth;
                y = imageHeight - DEFAULT_MARGIN;
                break;
            default:
                // 默认居中
                x = (imageWidth - textWidth) / 2;
                y = (imageHeight + textHeight) / 2;
        }
        
        // 确保水印在图片范围内
        x = Math.max(0, Math.min(imageWidth - textWidth, x));
        y = Math.max(textHeight, Math.min(imageHeight, y));
        
        // 设置水印位置
        watermark.setX(x);
        watermark.setY(y);
    }
    
    /**
     * 检查水印是否在图片范围内，如果不在，则调整到最近的边界
     * @param watermark 水印对象
     * @param imageWidth 图片宽度
     * @param imageHeight 图片高度
     */
    public static void ensureWatermarkInBounds(TextWatermark watermark, int imageWidth, int imageHeight) {
        if (watermark == null) {
            return;
        }
        
        // 获取文本尺寸
        Rectangle textBounds = WatermarkRenderer.getTextBounds(watermark.getText(), watermark.getFont());
        int textWidth = textBounds.width;
        int textHeight = textBounds.height;
        
        // 获取当前水印位置
        int x = watermark.getX();
        int y = watermark.getY();
        
        // 确保水印在图片范围内
        x = Math.max(0, Math.min(imageWidth - textWidth, x));
        y = Math.max(textHeight, Math.min(imageHeight, y));
        
        // 如果位置有变化，则更新水印位置
        if (x != watermark.getX() || y != watermark.getY()) {
            watermark.setX(x);
            watermark.setY(y);
        }
    }
    
    /**
     * 获取水印在图片上的实际显示区域
     * @param watermark 水印对象
     * @param imageWidth 图片宽度
     * @param imageHeight 图片高度
     * @return 水印显示区域的矩形
     */
    public static Rectangle getWatermarkDisplayArea(TextWatermark watermark, int imageWidth, int imageHeight) {
        if (watermark == null) {
            return new Rectangle(0, 0, 0, 0);
        }
        
        // 获取文本尺寸
        Rectangle textBounds = WatermarkRenderer.getTextBounds(watermark.getText(), watermark.getFont());
        int textWidth = textBounds.width;
        int textHeight = textBounds.height;
        
        // 计算水印显示区域
        int x = watermark.getX();
        int y = watermark.getY() - textHeight;
        
        return new Rectangle(x, y, textWidth, textHeight);
    }
    
    /**
     * 计算水印的中心位置
     * @param watermark 水印对象
     * @return 水印中心点坐标
     */
    public static Point getWatermarkCenter(TextWatermark watermark) {
        if (watermark == null) {
            return new Point(0, 0);
        }
        
        // 获取文本尺寸
        Rectangle textBounds = WatermarkRenderer.getTextBounds(watermark.getText(), watermark.getFont());
        
        // 计算中心点
        int centerX = watermark.getX() + textBounds.width / 2;
        int centerY = watermark.getY() - textBounds.height / 2;
        
        return new Point(centerX, centerY);
    }
}