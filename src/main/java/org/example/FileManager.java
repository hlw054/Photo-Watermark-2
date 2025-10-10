package org.example;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class FileManager implements ImageProcessor {
    // 支持的图片格式
    private static final Set<String> SUPPORTED_FORMATS = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "bmp", "tiff", "tif"));
    
    // 图片缓存，用于存储已加载的图片
    private final Map<File, BufferedImage> imageCache = new ConcurrentHashMap<>();
    
    // 缩略图缓存
    private final Map<File, BufferedImage> thumbnailCache = new ConcurrentHashMap<>();
    
    // 当前已加载的文件列表
    private final List<File> loadedFiles = new CopyOnWriteArrayList<>();
    
    // 缩略图默认尺寸
    private static final int THUMBNAIL_WIDTH = 100;
    private static final int THUMBNAIL_HEIGHT = 100;
    
    // 监听器列表，用于通知UI更新
    private final List<FileLoadListener> listeners = new ArrayList<>();
    
    @Override
    public BufferedImage loadImage(File file) throws IOException {
        if (!isSupportedImage(file)) {
            throw new IOException("不支持的图片格式: " + file.getName());
        }
        
        // 检查缓存
        if (imageCache.containsKey(file)) {
            return imageCache.get(file);
        }
        
        // 加载图片
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("无法加载图片: " + file.getName());
        }
        
        // 存入缓存
        imageCache.put(file, image);
        
        // 生成并缓存缩略图
        BufferedImage thumbnail = createThumbnail(image, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        thumbnailCache.put(file, thumbnail);
        
        return image;
    }
    
    @Override
    public void saveImage(BufferedImage image, File file, String format, float quality) throws IOException {
        if (image == null || file == null || format == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        // 确保目录存在
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        
        ImageIO.write(image, format, file);
    }
    
    @Override
    public BufferedImage createThumbnail(BufferedImage image, int maxWidth, int maxHeight) {
        // 计算缩放比例，保持宽高比
        double widthRatio = (double) maxWidth / image.getWidth();
        double heightRatio = (double) maxHeight / image.getHeight();
        double ratio = Math.min(widthRatio, heightRatio);
        
        int newWidth = (int) (image.getWidth() * ratio);
        int newHeight = (int) (image.getHeight() * ratio);
        
        // 创建缩略图
        BufferedImage thumbnail = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = thumbnail.createGraphics();
        
        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, 0, 0, newWidth, newHeight, null);
        g.dispose();
        
        return thumbnail;
    }
    
    @Override
    public BufferedImage resizeImage(BufferedImage image, int width, int height, boolean preserveRatio) {
        if (preserveRatio) {
            return createThumbnail(image, width, height);
        } else {
            BufferedImage resizedImage = new BufferedImage(width, height, image.getType());
            Graphics2D g = resizedImage.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, 0, 0, width, height, null);
            g.dispose();
            return resizedImage;
        }
    }
    
    @Override
    public boolean isSupportedImage(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }
        
        String extension = getFileExtension(file);
        return extension != null && SUPPORTED_FORMATS.contains(extension.toLowerCase());
    }
    
    // 获取文件扩展名
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < name.length() - 1) {
            return name.substring(lastDotIndex + 1);
        }
        return null;
    }
    
    // 加载单个文件
    public void loadFile(File file) {
        if (isSupportedImage(file) && !loadedFiles.contains(file)) {
            loadedFiles.add(file);
            notifyFileAdded(file);
        }
    }
    
    // 加载多个文件
    public void loadFiles(File[] files) {
        if (files == null || files.length == 0) {
            return;
        }
        
        int count = 0;
        for (File file : files) {
            if (isSupportedImage(file) && !loadedFiles.contains(file)) {
                loadedFiles.add(file);
                notifyFileAdded(file);
                count++;
            }
        }
        
        if (count > 0) {
            notifyFilesLoaded(files);
        }
    }
    
    // 加载目录中的文件
    public void loadDirectory(File directory) {
        if (directory == null || !directory.isDirectory()) {
            return;
        }
        
        File[] files = directory.listFiles();
        if (files != null) {
            loadFiles(files);
        }
    }
    
    // 获取缩略图
    public BufferedImage getThumbnail(File file) throws IOException {
        if (thumbnailCache.containsKey(file)) {
            return thumbnailCache.get(file);
        }
        
        // 如果原图已加载，则生成缩略图
        if (imageCache.containsKey(file)) {
            BufferedImage thumbnail = createThumbnail(imageCache.get(file), THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
            thumbnailCache.put(file, thumbnail);
            return thumbnail;
        }
        
        // 否则先加载原图
        return createThumbnail(loadImage(file), THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
    }
    
    // 移除文件
    public void removeFile(File file) {
        if (loadedFiles.contains(file)) {
            loadedFiles.remove(file);
            imageCache.remove(file);
            thumbnailCache.remove(file);
            notifyFileRemoved(file);
        }
    }
    
    // 清空所有文件
    public void clearAllFiles() {
        loadedFiles.clear();
        imageCache.clear();
        thumbnailCache.clear();
        notifyAllFilesCleared();
    }
    
    // 获取已加载的文件列表
    public List<File> getLoadedFiles() {
        return new ArrayList<>(loadedFiles);
    }
    
    // 图片加载监听器接口
    public interface FileLoadListener {
        void onFileAdded(File file);
        void onFileRemoved(File file);
        void onFilesLoaded(File[] files);
        void onAllFilesCleared();
    }
    
    // 添加监听器
    public void addFileLoadListener(FileLoadListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    // 移除监听器
    public void removeFileLoadListener(FileLoadListener listener) {
        listeners.remove(listener);
    }
    
    // 通知文件添加
    private void notifyFileAdded(File file) {
        for (FileLoadListener listener : listeners) {
            listener.onFileAdded(file);
        }
    }
    
    // 通知文件移除
    private void notifyFileRemoved(File file) {
        for (FileLoadListener listener : listeners) {
            listener.onFileRemoved(file);
        }
    }
    
    // 通知文件加载完成
    private void notifyFilesLoaded(File[] files) {
        for (FileLoadListener listener : listeners) {
            listener.onFilesLoaded(files);
        }
    }
    
    // 通知所有文件已清空
    private void notifyAllFilesCleared() {
        for (FileLoadListener listener : listeners) {
            listener.onAllFilesCleared();
        }
    }
}