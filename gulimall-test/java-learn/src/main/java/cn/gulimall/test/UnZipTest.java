package cn.gulimall.test;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author zhanghaofei
 * Create at 2026/1/16
 */
public class UnZipTest {

    public static void main(String[] args) {
        List<File> fileList = unzip("/Users/zhanghaofei/Desktop/test/33-33-3.zip", "/Users/zhanghaofei/Desktop/test");
        System.out.println(fileList);
        File file = new File("/Users/zhanghaofei/Desktop/test/33-33-3");
        File[] files = file.listFiles();
        System.out.println(Arrays.toString(files));
    }

    /**
     * 解压ZIP文件到指定目录
     * @param zipFilePath ZIP文件路径
     * @param destDirectory 目标解压目录
     */
    public static List<File> unzip(String zipFilePath, String destDirectory) {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) {
            destDir.mkdir();
        }

        List< File> files = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(zipFilePath);
             ZipInputStream zipIn = new ZipInputStream(fis)) {
            ZipEntry entry = zipIn.getNextEntry();
            // 遍历ZIP中的所有条目
            while (entry != null) {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    // 如果是文件，则创建文件并写入内容
                    extractFile(zipIn, filePath);
                    files.add(new File(filePath));
                } else {
                    // 如果是目录，则创建目录
                    File dir = new File(filePath);
                    dir.mkdirs();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return files;
    }

    /**
     * 从ZIP输入流中提取单个文件
     * @param zipIn ZIP输入流
     * @param filePath 文件输出路径
     * @throws IOException IO异常
     */
    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
            byte[] bytesIn = new byte[4096];
            int read;
            while ((read = zipIn.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        }
    }

}
