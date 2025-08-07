package com.ele;

import com.ele.job.HktvMercFaqJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class JobApplicationRunner implements ApplicationRunner {

    private final ConfigurableApplicationContext configurableApplicationContext;

    private final HktvMercFaqJob hktvMercFaqJob;

    @Override
    public void run(ApplicationArguments args) {
        try {
            hktvMercFaqJob.run();
        } catch (Exception e) {
            log.error("Execute job failed", e);
        } finally {
            configurableApplicationContext.close();
        }
    }
}
