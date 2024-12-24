package com.faal.configurations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import javax.annotation.PostConstruct;

@RequiredArgsConstructor
@Configuration
@Slf4j
public class QuartzConfiguration {

    private final SchedulerFactoryBean schedulerFactoryBean;

    @PostConstruct
    private void initialize() throws Exception {
        schedulerFactoryBean.getScheduler().start();

        log.info("scheduler init {}", schedulerFactoryBean.getScheduler().isStarted());
    }
}
