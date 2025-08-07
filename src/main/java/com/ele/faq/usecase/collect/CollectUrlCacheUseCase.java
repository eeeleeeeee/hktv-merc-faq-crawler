package com.ele.faq.usecase.collect;


import com.ele.faq.entity.CollectedPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


@Slf4j
@RequiredArgsConstructor
@Component
public class CollectUrlCacheUseCase {

    private final String collectedUrlsFilePath;

    public List<CollectedPage> findCache() {

        if (fileHasContent(collectedUrlsFilePath)) {
            List<String> lines = readLinesFromFile(collectedUrlsFilePath);
            return lines.stream()
                    .map(CollectedPage::new)
                    .toList();
        }

        return List.of();
    }

    private boolean fileHasContent(String path) {
        File file = new File(path);
        return file.exists() && file.length() > 0;
    }

    private List<String> readLinesFromFile(String path) {
        try {
            return Files.readAllLines(Path.of(path));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + path, e);
        }
    }
}
