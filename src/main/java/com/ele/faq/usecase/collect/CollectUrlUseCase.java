package com.ele.faq.usecase.collect;

import com.ele.config.CrawlerProperties;
import com.ele.faq.entity.CollectedPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component
public class CollectUrlUseCase {

    private final String collectedUrlsFolder;
    private final String collectedUrlsFilePath;

    private final CrawlerProperties crawlerProperties;
    private final Set<CollectedPage> visited = new LinkedHashSet<>();
    private final CollectUrlCacheUseCase cache;

    public List<CollectedPage> collectUrls() {

        List<CollectedPage> cacheCollectedPages = cache.findCache();
        if (!cacheCollectedPages.isEmpty()) {
            log.info("Loaded {} URLs from local file.", cacheCollectedPages.size());
            return cacheCollectedPages;
        }

        List<CollectedPage> collectedPageList = getCollectPageList();
        log.info("Collected {} URLs.", collectedPageList.size());
        cacheCurrentUrlList(collectedPageList);
        return collectedPageList;
    }

    private ArrayList<CollectedPage> getCollectPageList() {
        Queue<PageToCrawl> queue = new LinkedList<>();
        queue.offer(new PageToCrawl(crawlerProperties.getHomePageUrl(), 1));

        while (!queue.isEmpty()) {
            PageToCrawl current = queue.poll();
            if (shouldSkip(current))
                continue;

            addVisitedUrl(current.url);
            log.info("Depth {}: {}", current.depth, current.url);

            fetchAndQueueLinks(current, queue);
        }

        return new ArrayList<>(visited);
    }

    private boolean shouldSkip(PageToCrawl page) {
        return containsUrl(page.url) || page.depth > crawlerProperties.getMaxCrawlDepth();
    }

    private void fetchAndQueueLinks(PageToCrawl current, Queue<PageToCrawl> queue) {
        try {
            Document doc = Jsoup.connect(current.url).get();
            Elements links = doc.select("a[href]");

            for (Element link : links) {
                String absUrl = link.absUrl("href");
                String cleanedUrl = removeUrlFragment(absUrl);

                if (cleanedUrl.startsWith(crawlerProperties.getRootUrl()) && !containsUrl(cleanedUrl)) {
                    queue.offer(new PageToCrawl(cleanedUrl, current.depth + 1));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to fetch {}: {}", current.url, e.getMessage());
        }
    }

    private boolean containsUrl(String url) {
        return visited.contains(new CollectedPage(url));
    }

    private void addVisitedUrl(String url) {
        visited.add(new CollectedPage(url));
    }

    private String removeUrlFragment(String url) {
        try {
            URI uri = new URI(url);
            return new URI(uri.getScheme(), uri.getAuthority(), uri.getPath(), uri.getQuery(), null).toString();
        } catch (URISyntaxException e) {
            return url;
        }
    }

    private record PageToCrawl(String url, int depth) {
    }

    private void cacheCurrentUrlList(List<CollectedPage> collectedPageList) {
        try {
            List<String> urlList = collectedPageList.stream()
                    .map(CollectedPage::url)
                    .toList();
            writeLinesToFile(urlList);
        } catch (Exception e) {
            log.error("Failed to cache current url list. Message={}", e.getMessage());
        }
    }

    public void writeLinesToFile(List<String> lines) throws IOException {
        Files.createDirectories(new File(collectedUrlsFolder).toPath());

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(collectedUrlsFilePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
        log.info("寫入 CollectedUrlList成功. Path={}", collectedUrlsFilePath);
    }
}
