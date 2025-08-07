package com.ele.job;

import com.ele.faq.entity.CollectedPage;
import com.ele.faq.usecase.collect.CollectUrlUseCase;
import com.ele.faq.usecase.markdown.ConvertToMarkdownUseCase;
import com.ele.faq.usecase.parse.ParsePageUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class HktvMercFaqJob {

    private final CollectUrlUseCase collectUrlUseCase;
    private final ParsePageUseCase parsePageUseCase;
    private final ConvertToMarkdownUseCase convertToMarkdownUseCase;

    public void run() {
        List<CollectedPage> collectedPageList = collectUrlUseCase.collectUrls();
        parsePageUseCase.parse(collectedPageList);
        convertToMarkdownUseCase.convert();
    }
}

