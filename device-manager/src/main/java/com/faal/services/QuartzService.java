package com.faal.services;


import com.faal.scheduler.Constants;
import org.quartz.JobDetail;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.impl.triggers.CronTriggerImpl;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface QuartzService {

    void scheduleJob(String group, Class jobClass, String jobId, String cron) throws SchedulerException;
    void updateScheduledJob(String group, Class jobClass, String jobId, String cron) throws SchedulerException;
    JobDetail jobDetailScheduler(String group, Class jobClass, String jobId);
    Trigger cronTriggerScheduler(String group, String cron, Class jobClass, String jobId);
    boolean unscheduleJob(String group, String jobId) throws SchedulerException;

    void unscheduleTrigger(String key, String groupName, Date dateTime) throws SchedulerException;

    boolean deleteJob(String group, String jobId) throws SchedulerException;
    List<CronTriggerImpl> getAllTriggers(@NotNull LocalDateTime startDate, @NotNull LocalDateTime endDate, @NotNull String groupName) throws SchedulerException;
    List<CronTriggerImpl> getNextRuntimes(Trigger trigger, @NotNull LocalDateTime startDate, LocalDateTime endDate) throws SchedulerException;
    boolean isJobExists(String group, String jobId) throws SchedulerException;
    Object getJobDataMapValueFromTrigger(String key, Trigger trigger) throws SchedulerException;

    void updateSavingStatus(String group, String jobId, boolean save);

    Object getJobMapValue(Constants group, String jobId, Constants param) throws SchedulerException;
}
