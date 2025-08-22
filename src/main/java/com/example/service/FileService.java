package com.example.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.apache.poi.xwpf.converter.xhtml.XHTMLConverter;
import org.apache.poi.xwpf.converter.xhtml.XHTMLOptions;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;

@Service
public class FileService {

    private final String outputDir = "./converted/";

    public FileService() {
        new File(outputDir).mkdirs();
    }

    /**
     * 下载文件
     */
    public File downloadFile(String fileUrl, String fileName) throws IOException {
        File file = new File(outputDir + fileName);
        try (InputStream in = new URL(fileUrl).openStream()) {
            Files.copy(in, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        return file;
    }

    /**
     * DOCX 转 HTML
     */
    public File convertDocxToHtml(File docxFile, String htmlName) throws Exception {
        File htmlFile = new File(outputDir + htmlName);

        try (InputStream in = new FileInputStream(docxFile);
             OutputStream out = new FileOutputStream(htmlFile)) {
            XWPFDocument document = new XWPFDocument(in);
            XHTMLOptions options = XHTMLOptions.create();
            XHTMLConverter.getInstance().convert(document, out, options);
        }

        return htmlFile;
    }
}