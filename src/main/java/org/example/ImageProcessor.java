package org.example;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public interface ImageProcessor {
    /**
     * 加载图片文件
     * @param file 图片文件
     * @return 加载后的BufferedImage对象
     * @throws IOException 当读取文件失败时抛出
     */
    BufferedImage loadImage(File file) throws IOException;
    
    /**
     * 保存图片到指定文件
     * @param image 要保存的BufferedImage对象
     * @param file 目标文件
     * @param format 图片格式（如"jpg", "png"）
     * @param quality 质量参数（0.0-1.0）
     * @throws IOException 当保存文件失败时抛出
     */
    void saveImage(BufferedImage image, File file, String format, float quality) throws IOException;
    
    /**
     * 生成图片缩略图
     * @param image 原始图片
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     * @return 生成的缩略图
     */
    BufferedImage createThumbnail(BufferedImage image, int maxWidth, int maxHeight);
    
    /**
     * 缩放图片到指定尺寸
     * @param image 原始图片
     * @param width 目标宽度
     * @param height 目标高度
     * @param preserveRatio 是否保持宽高比
     * @return 缩放后的图片
     */
    BufferedImage resizeImage(BufferedImage image, int width, int height, boolean preserveRatio);
    
    /**
     * 检查文件是否为支持的图片格式
     * @param file 要检查的文件
     * @return 如果是支持的图片格式则返回true
     */
    boolean isSupportedImage(File file);
}