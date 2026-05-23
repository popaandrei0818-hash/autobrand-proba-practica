package com.autobrand.scheduler;

import com.autobrand.service.ScrapingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductScheduler {

    private final ScrapingService scrapingService;

    @Scheduled(cron = "0 0 12-18 * * *")
    public void runScraper() {

        scrapingService.scrapeProducts();
    }
}
