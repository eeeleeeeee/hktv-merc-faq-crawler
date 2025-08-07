package com.ele.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
class SaveCrawledResultConfig {

    @Bean
    String collectedUrlsFileName(@Value("${file.url.name}") String urlListFileName) {
        return urlListFileName;
    }

    @Bean
    String collectedUrlsFolder(@Value("${file.url.folder}") String collectedUrlsFolder) {
        return collectedUrlsFolder;
    }

    @Bean
    String collectedUrlsFilePath(
            @Value("${file.url.folder}") String folder,
            @Value("${file.url.name}") String fileName) {
        return folder + File.separator + fileName + ".txt";
    }

    @Bean
    String htmlFolder(@Value("${file.html.folder}") String htmlFolder) {
        return htmlFolder;
    }

    @Bean
    String markdownFolder(@Value("${file.markdown.folder}") String markdownFolder) {
        return markdownFolder;
    }
}
