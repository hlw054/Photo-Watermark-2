package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        // 使用SwingUtilities在事件调度线程中启动应用程序
        SwingUtilities.invokeLater(() -> {
            try {
                // 设置Windows原生外观
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
                e.printStackTrace();
            }
            
            // 创建并显示主窗口
            WatermarkApp app = new WatermarkApp();
            app.setVisible(true);
        });
    }
}