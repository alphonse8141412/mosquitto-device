package com.faal.scheduler;

import com.faal.services.SchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
@PersistJobDataAfterExecution
public class Job implements org.quartz.Job {

    @Autowired
    SchedulerService schedulerService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        log.info("[Scheduler][Job] fired job id {}", jobExecutionContext.getJobDetail());

        schedulerService.updateSavingStatus(Constants.DEVICE_VALUE_SAVING.getValue(), jobExecutionContext.getJobDetail().getKey().getName(), true);
    }
}
