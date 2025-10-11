package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ThumbnailPanel extends JPanel {
    private final FileManager fileManager;
    private final List<ThumbnailItem> thumbnailItems = new ArrayList<>();
    private ThumbnailItem selectedItem = null;
    private JProgressBar progressBar;
    private ThumbnailClickListener clickListener;
    
    public ThumbnailPanel(FileManager fileManager) {
        this.fileManager = fileManager;
        initComponents();
        setupDragAndDrop();
        registerFileManagerListener();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 创建滚动面板用于显示缩略图网格
        JPanel thumbnailsGrid = new JPanel();
        thumbnailsGrid.setLayout(new WrapLayout());
        thumbnailsGrid.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(thumbnailsGrid);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        // 创建进度条
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        
        add(scrollPane, BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);
    }
    
    private void setupDragAndDrop() {
        DropTarget dropTarget = new DropTarget(this, new DropTargetListener() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    dtde.acceptDrag(DnDConstants.ACTION_COPY);
                } else {
                    dtde.rejectDrag();
                }
            }
            
            @Override
            public void dragOver(DropTargetDragEvent dtde) {
                // 保持拖动状态
            }
            
            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {
                // 无需处理
            }
            
            @Override
            public void dragExit(DropTargetEvent dte) {
                // 拖动离开
            }
            
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    Transferable transferable = dtde.getTransferable();
                    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        dtde.acceptDrop(DnDConstants.ACTION_COPY);
                        
                        @SuppressWarnings("unchecked")
                        List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                        File[] fileArray = files.toArray(new File[0]);
                        
                        // 显示进度条
                        progressBar.setValue(0);
                        progressBar.setVisible(true);
                        
                        // 使用SwingWorker处理文件加载
                        new FileLoadWorker(fileArray).execute();
                        
                        dtde.dropComplete(true);
                    } else {
                        dtde.rejectDrop();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    dtde.rejectDrop();
                }
            }
        });
        
        setDropTarget(dropTarget);
    }
    
    private void registerFileManagerListener() {
        fileManager.addFileLoadListener(new FileManager.FileLoadListener() {
            @Override
            public void onFileAdded(File file) {
                SwingUtilities.invokeLater(() -> addThumbnailItem(file));
            }
            
            @Override
            public void onFileRemoved(File file) {
                SwingUtilities.invokeLater(() -> removeThumbnailItem(file));
            }
            
            @Override
            public void onFilesLoaded(File[] files) {
                SwingUtilities.invokeLater(() -> {
                    progressBar.setVisible(false);
                });
            }
            
            @Override
            public void onAllFilesCleared() {
                SwingUtilities.invokeLater(() -> {
                    thumbnailItems.clear();
                    selectedItem = null;
                    updateThumbnailsGrid();
                });
            }
        });
    }
    
    private void addThumbnailItem(File file) {
        // 创建新的缩略图项
        ThumbnailItem item = new ThumbnailItem(file);
        thumbnailItems.add(item);
        
        // 使用SwingWorker异步加载缩略图
        new ThumbnailLoadWorker(item).execute();
        
        updateThumbnailsGrid();
    }
    
    private void removeThumbnailItem(File file) {
        ThumbnailItem toRemove = null;
        for (ThumbnailItem item : thumbnailItems) {
            if (item.getFile().equals(file)) {
                toRemove = item;
                if (item == selectedItem) {
                    selectedItem = null;
                }
                break;
            }
        }
        
        if (toRemove != null) {
            thumbnailItems.remove(toRemove);
            updateThumbnailsGrid();
        }
    }
    
    private void updateThumbnailsGrid() {
        // 获取滚动面板中的缩略图网格
        JScrollPane scrollPane = (JScrollPane) getComponent(0);
        JPanel gridPanel = (JPanel) scrollPane.getViewport().getView();
        
        // 清空网格
        gridPanel.removeAll();
        
        // 添加所有缩略图项
        for (ThumbnailItem item : thumbnailItems) {
            gridPanel.add(item);
        }
        
        // 重新布局
        gridPanel.revalidate();
        gridPanel.repaint();
    }
    
    public void setThumbnailClickListener(ThumbnailClickListener listener) {
        this.clickListener = listener;
    }
    
    public interface ThumbnailClickListener {
        void onThumbnailClick(File file);
    }
    
    // 缩略图项组件
    private class ThumbnailItem extends JPanel {
        private final File file;
        private final JLabel imageLabel;
        private final JLabel nameLabel;
        
        public ThumbnailItem(File file) {
            this.file = file;
            
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            setPreferredSize(new Dimension(120, 140));
            
            // 创建图片标签
            imageLabel = new JLabel();
            imageLabel.setPreferredSize(new Dimension(100, 100));
            imageLabel.setHorizontalAlignment(JLabel.CENTER);
            imageLabel.setVerticalAlignment(JLabel.CENTER);
            imageLabel.setText("加载中...");
            
            // 创建文件名标签
            String fileName = file.getName();
            if (fileName.length() > 20) {
                fileName = fileName.substring(0, 17) + "...";
            }
            nameLabel = new JLabel(fileName);
            nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
            nameLabel.setVerticalAlignment(SwingConstants.CENTER);
            nameLabel.setPreferredSize(new Dimension(120, 40));
            nameLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
            nameLabel.setToolTipText(file.getAbsolutePath());
            nameLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            nameLabel.setForeground(Color.BLACK);
            nameLabel.setOpaque(false);
            nameLabel.setFocusable(false);
            nameLabel.setDoubleBuffered(true);
            
            // 添加到面板
            add(imageLabel, BorderLayout.CENTER);
            add(nameLabel, BorderLayout.SOUTH);
            
            // 添加点击事件和右键菜单
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    handleClick();
                }
                
                @Override
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    showPopupMenu(evt);
                }
                
                @Override
                public void mouseReleased(java.awt.event.MouseEvent evt) {
                    showPopupMenu(evt);
                }
            });
        }
        
        // 显示右键菜单
        private void showPopupMenu(java.awt.event.MouseEvent evt) {
            if (evt.isPopupTrigger()) {
                JPopupMenu popupMenu = new JPopupMenu();
                
                JMenuItem viewItem = new JMenuItem("查看");
                viewItem.addActionListener(e -> handleClick());
                
                JMenuItem deleteItem = new JMenuItem("删除");
                deleteItem.addActionListener(e -> {
                    // 确认删除
                    int confirm = JOptionPane.showConfirmDialog(
                            ThumbnailPanel.this,
                            "确定要删除这张图片吗？",
                            "确认删除",
                            JOptionPane.YES_NO_OPTION
                    );
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        fileManager.removeFile(file);
                    }
                });
                
                popupMenu.add(viewItem);
                popupMenu.addSeparator();
                popupMenu.add(deleteItem);
                popupMenu.show(evt.getComponent(), evt.getX(), evt.getY());
            }
        }
        
        public File getFile() {
            return file;
        }
        
        public void setThumbnailImage(BufferedImage image) {
            // 调整图片尺寸并保持比例，确保居中显示
            int labelWidth = 100;
            int labelHeight = 100;
            
            // 计算缩放比例
            double widthRatio = (double) labelWidth / image.getWidth();
            double heightRatio = (double) labelHeight / image.getHeight();
            double scale = Math.min(widthRatio, heightRatio);
            
            // 计算缩放后的尺寸
            int scaledWidth = (int) (image.getWidth() * scale);
            int scaledHeight = (int) (image.getHeight() * scale);
            
            // 创建缩放后的图片
            Image scaledImage = image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaledImage);
            
            imageLabel.setIcon(icon);
            imageLabel.setText("");
            // 确保图片居中
            imageLabel.setHorizontalAlignment(JLabel.CENTER);
            imageLabel.setVerticalAlignment(JLabel.CENTER);
        }
        
        public void setSelected(boolean selected) {
            if (selected) {
                setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
                setBackground(Color.LIGHT_GRAY);
            } else {
                setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                setBackground(Color.WHITE);
            }
        }
        
        private void handleClick() {
            // 取消之前的选中状态
            if (selectedItem != null) {
                selectedItem.setSelected(false);
            }
            
            // 设置新的选中状态
            selectedItem = this;
            setSelected(true);
            
            // 通知监听器
            if (clickListener != null) {
                clickListener.onThumbnailClick(file);
            }
        }
    }
    
    // 异步加载缩略图的SwingWorker
    private class ThumbnailLoadWorker extends SwingWorker<BufferedImage, Void> {
        private final ThumbnailItem item;
        
        public ThumbnailLoadWorker(ThumbnailItem item) {
            this.item = item;
        }
        
        @Override
        protected BufferedImage doInBackground() throws Exception {
            return fileManager.getThumbnail(item.getFile());
        }
        
        @Override
        protected void done() {
            try {
                BufferedImage thumbnail = get();
                item.setThumbnailImage(thumbnail);
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
                item.imageLabel.setText("加载失败");
            }
        }
    }
    
    // 异步加载文件的SwingWorker
    private class FileLoadWorker extends SwingWorker<Void, Integer> {
        private final File[] files;
        private int processedCount = 0;
        
        public FileLoadWorker(File[] files) {
            this.files = files;
        }
        
        @Override
        protected Void doInBackground() throws Exception {
            for (File file : files) {
                if (fileManager.isSupportedImage(file)) {
                    fileManager.loadFile(file);
                } else if (file.isDirectory()) {
                    // 处理目录中的文件
                    loadDirectoryFiles(file);
                }
                
                processedCount++;
                int progress = (int) ((processedCount / (double) files.length) * 100);
                publish(progress);
            }
            return null;
        }
        
        @Override
        protected void process(List<Integer> chunks) {
            int lastProgress = chunks.get(chunks.size() - 1);
            progressBar.setValue(lastProgress);
        }
        
        @Override
        protected void done() {
            progressBar.setVisible(false);
        }
        
        private void loadDirectoryFiles(File directory) {
            File[] subFiles = directory.listFiles();
            if (subFiles != null) {
                for (File subFile : subFiles) {
                    if (isCancelled()) {
                        break;
                    }
                    
                    if (fileManager.isSupportedImage(subFile)) {
                        fileManager.loadFile(subFile);
                    } else if (subFile.isDirectory()) {
                        loadDirectoryFiles(subFile); // 递归处理子目录
                    }
                }
            }
        }
    }
    
    // 自定义WrapLayout类，用于自动换行的网格布局
    private class WrapLayout extends FlowLayout {
        public WrapLayout() {
            super(FlowLayout.LEFT, 10, 10);
        }
        
        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }
        
        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }
        
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }
                
                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;
                
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;
                
                int nmembers = target.getComponentCount();
                
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        
                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        
                        if (rowWidth > 0) {
                            rowWidth += hgap;
                        }
                        
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                
                addRow(dim, rowWidth, rowHeight);
                
                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;
                
                return dim;
            }
        }
        
        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }
}