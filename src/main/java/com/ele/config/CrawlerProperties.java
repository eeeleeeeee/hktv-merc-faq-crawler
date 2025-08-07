package com.ele.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "crawler")
public class CrawlerProperties {
    private String rootUrl;
    private String homePagePath;
    private int maxCrawlDepth;

    public String getHomePageUrl() {
        return rootUrl + homePagePath;
    }
}


