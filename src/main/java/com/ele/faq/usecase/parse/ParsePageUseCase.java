package com.ele.faq.usecase.parse;

import com.ele.config.CrawlerProperties;
import com.ele.faq.entity.CollectedPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class ParsePageUseCase {

    private final String htmlFolder;
    private final CrawlerProperties crawlerProperties;

    public void parse(List<CollectedPage> collectedPageList) {
        for (CollectedPage collectedPage : collectedPageList) {
            parse(collectedPage);
        }
    }

    private void parse(CollectedPage collectedPage) {
        try {
            Document doc = getDocument(collectedPage);
            Element targetDiv = findContentHtml(doc);

            if (targetDiv != null) {
                String filename = generateFileNameFromUrl(collectedPage);
                createParentFolder();
                saveFile(filename, targetDiv);
            }
        } catch (Exception e) {
            log.error("Failed to parse page. Url={} ,message={}", collectedPage.url(), e.getMessage());
        }
    }

    private Document getDocument(CollectedPage collectedPage) throws IOException {
        return Jsoup.connect(collectedPage.url())
                .get();
    }

    private Element findContentHtml(Document doc) {
        return doc.selectFirst("div.UtePc.RCETm");
    }

    private String generateFileNameFromUrl(CollectedPage collectedPage) {
        return collectedPage.url().replace(crawlerProperties.getRootUrl(), "")          // 移除 prefix
                .replaceAll("\\?.*$", "")         // 移除 query string
                .replaceAll("/+", "-")            // slash 換成 dash
                + ".html";
    }

    private void saveFile(String filename, Element targetDiv) throws IOException {
        File file = new File(htmlFolder, filename);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(targetDiv.outerHtml());
            log.info("Save parsed html to:{}", file.getAbsolutePath());
        }
    }

    private void createParentFolder() throws IOException {
        Files.createDirectories(Paths.get(htmlFolder));
    }
}
