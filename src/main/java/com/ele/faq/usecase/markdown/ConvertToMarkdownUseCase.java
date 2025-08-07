package com.ele.faq.usecase.markdown;

import com.vladsch.flexmark.html2md.converter.FlexmarkHtmlConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@RequiredArgsConstructor
@Component
public class ConvertToMarkdownUseCase {

    private final String htmlFolder;
    private final String markdownFolder;

    public void convert() {
        try {
            createParentFolder();

            File[] htmlFiles = getFiles();

            if (noHtmlFileFound(htmlFiles)) {
                return;
            }

            convertToMarkdown(htmlFiles);
        } catch (Exception e) {
            throw new RuntimeException("Error during HTML to Markdown conversion. Message=" + e.getMessage());
        }
    }

    private boolean noHtmlFileFound(File[] htmlFiles) {
        if (htmlFiles == null || htmlFiles.length == 0) {
            log.warn("No HTML files found in {}", htmlFolder);
            return true;
        }
        return false;
    }

    private File[] getFiles() {
        File htmlDir = new File(htmlFolder);
        return htmlDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".html"));
    }

    private void createParentFolder() throws IOException {
        Files.createDirectories(Paths.get(markdownFolder));
    }

    private void convertToMarkdown(File[] htmlFiles) {
        for (File htmlFile : htmlFiles) {
            try {
                String htmlContent = Files.readString(htmlFile.toPath(), StandardCharsets.UTF_8);

                String markdown = FlexmarkHtmlConverter.builder().build().convert(htmlContent);

                String markdownFileName = generateFileName(htmlFile);
                Path markdownPath = Paths.get(markdownFolder, markdownFileName);

                Files.writeString(markdownPath, markdown, StandardCharsets.UTF_8);
                log.info("Converted {} → {}", htmlFile.getName(), markdownFileName);
            } catch (IOException e) {
                log.error("Failed to convert HTML to Markdown. HtmlFileName={}, message={}", htmlFile.getName(), e.getMessage());
            }
        }
    }

    private String generateFileName(File htmlFile) {
        return htmlFile.getName().replaceAll("\\.html$", ".md");
    }
}

