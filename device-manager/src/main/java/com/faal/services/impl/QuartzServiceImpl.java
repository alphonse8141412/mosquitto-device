package com.faal.services.impl;

import com.faal.scheduler.Constants;
import com.faal.services.SchedulerService;
import com.faal.services.UtilsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.quartz.*;
import org.quartz.impl.JobDetailImpl;
import org.quartz.impl.matchers.GroupMatcher;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.TriggerBuilder.newTrigger;
import static org.quartz.TriggerKey.triggerKey;

@RequiredArgsConstructor
@Service
@Slf4j
public class QuartzServiceImpl implements SchedulerService {

    private final Scheduler scheduler;

    /**
     * Schedule a job
     * @param group String
     * @param jobClass Class
     * @param jobId String
     * @param cron String
     */
    @Override
    public void scheduleJob(String group, Class jobClass, String jobId, String cron) throws SchedulerException {
        log.info("[QuartzService] create scheduled device memory address saving with jobId {}", jobId);

        if (Objects.isNull(cron)){
            log.error("cron is null for group {} and jobId {}", group, jobId);
            return;
        }

        if (!scheduler.checkExists(new TriggerKey(jobId, group))) {
            scheduler.addJob(jobDetailScheduler(group, jobClass, jobId), true, false);
            scheduler.scheduleJob(cronTriggerScheduler(group, cron, jobClass, jobId));
        }
    }

    @Override
    public void updateScheduledJob(String group, Class jobClass, String jobId, String cron) throws SchedulerException {
        log.info("[QuartzService] updating scheduled device memory address saving with jobId {}", jobId);

        if (Objects.isNull(cron)){
            log.error("cron is null for group {} and jobId {}", group, jobId);
            return;
        }

        scheduler.addJob(jobDetailScheduler(group, jobClass, jobId), true, true);
        if(scheduler.getTrigger(triggerKey(jobId, group)) == null){
            scheduler.scheduleJob(cronTriggerScheduler(group, cron, jobClass, jobId));
        }else {
            scheduler.rescheduleJob(scheduler.getTrigger(triggerKey(jobId, group)).getKey(), cronTriggerScheduler(group, cron, jobClass, jobId));
        }

        log.info("[QuartzService] updated scheduled device memory address saving with jobId {}", jobId);
    }


    /**
     * create cron Trigger
     * @param group String
     * @param jobId String
     * @return boolean
     */
    @Override
    public boolean unscheduleJob(String group, String jobId) throws SchedulerException {
        return scheduler.unscheduleJob(triggerKey(jobId, group));
    }

    /**
     * unschedule a trigger for a single Date
     * @param key       String
     * @param groupName String
     */
    @Override
    public void unscheduleTrigger(String key, String groupName, Date dateTime) throws SchedulerException {
        Trigger trigger = scheduler.getTrigger(triggerKey(key, groupName));

        JobDetail jobDetail = scheduler.getJobDetail(trigger.getJobKey());
        JobDataMap jobDataMap = jobDetail.getJobDataMap();
        jobDataMap.put(dateTime.toString().concat(Constants.STATUS_CANCELLED.getValue()), Constants.STATUS_CANCELLED);
        jobDataMap.put(dateTime.toString(), dateTime);
        scheduler.addJob(jobDetail, true);
    }

    /**
     * create cron Trigger
     * @param group String
     * @param jobId String
     * @return boolean
     */
    @Override
    public boolean deleteJob(String group, String jobId) throws SchedulerException {
        return scheduler.deleteJob(getJobKey(group, jobId));
    }

    /**
     * create JobDetails for scheduler
     * @param group String
     * @param jobClass Class
     * @param jobId String
     * @return JobDetail
     */
    @Override
    public JobDetail jobDetailScheduler(String group, Class jobClass, String jobId) {
        JobDetailImpl jobDetail = new JobDetailImpl();
        jobDetail.setKey(new JobKey(jobId, group));
        jobDetail.setJobClass(jobClass);
        jobDetail.setDurability(true);
        jobDetail.setRequestsRecovery(true);

        return jobDetail;
    }

    /**
     * create cron Trigger
     * @param group String
     * @param cron String
     * @param jobClass Class
     * @param jobId String
     * @return Trigger
     */
    @Override
    public Trigger cronTriggerScheduler(String group, String cron, Class jobClass, String jobId) {
        return newTrigger()
            .forJob(jobDetailScheduler(group, jobClass, jobId))
            .withIdentity(jobId, group)
            .withPriority(100)
            .withSchedule(cronSchedule(cron)
                .withMisfireHandlingInstructionIgnoreMisfires())
            .build();
    }

    /**
     * Get a list of trigger based on a date interval
     *
     * @param startDate LocalDateTime
     * @param endDate   LocalDateTime
     * @param groupName groupName
     * @return List<Trigger>
     */
    @Override
    public List<CronTriggerImpl> getAllTriggers(@NotNull LocalDateTime startDate, @NotNull LocalDateTime endDate, @NotNull String groupName) throws SchedulerException {
        log.info("getAllJobs {}", groupName);
        List<CronTriggerImpl> dates = new ArrayList<>();

        for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(groupName))) {
            scheduler.getTriggersOfJob(jobKey)
                .stream()
                .map(trigger -> {
                    try {
                        return getNextRuntimes(trigger, startDate, endDate);
                    } catch (SchedulerException e) {
                        throw new RuntimeException(e);
                    }
                })
                .filter(CollectionUtils::isNotEmpty)
                .forEach(dates::addAll);

        }

        return dates;
    }

    /**
     *
     * @param trigger Trigger
     * @param startDate LocalDateTime
     * @param endDate LocalDateTime
     * @return List<Trigger>
     */
    public List<CronTriggerImpl> getNextRuntimes(Trigger trigger, LocalDateTime startDate, LocalDateTime endDate) throws SchedulerException {
        List<CronTriggerImpl> runs = new ArrayList<>();
        Date next = UtilsService.convertToDate(startDate);
        ((CronTriggerImpl) trigger).setStartTime(next);

        Object date = getJobDataMapValueFromTrigger(next.toString(), trigger);

        JobDataMap jobDataMap = scheduler.getJobDetail(trigger.getJobKey()).getJobDataMap();

        while(next != null &&  (UtilsService.convertToLocalDateTime(next).isBefore(endDate) || UtilsService.convertToLocalDateTime(next).isEqual(endDate))
        && (UtilsService.convertToLocalDateTime(next).isEqual(startDate) || UtilsService.convertToLocalDateTime(next).isAfter(startDate))) {
            next = trigger.getFireTimeAfter(next);

            CronTriggerImpl cronTrigger = new CronTriggerImpl();
            BeanUtils.copyProperties(trigger, cronTrigger);
            cronTrigger.setName(trigger.getKey().getName());
            cronTrigger.setNextFireTime(next);
            runs.add(cronTrigger);

            if(date != null && new Date(date.toString()).equals(next)){
                jobDataMap.put(Constants.STATUS_CANCELLED.getValue(), true);
                jobDataMap.put(Constants.DATE.getValue(), next);
            }
        }

        return runs;
    }

    @Override
    public boolean isJobExists(String group, String jobId) throws SchedulerException {
        return scheduler.checkExists(new TriggerKey(jobId, group));
    }

    @Override
    public Object getJobDataMapValueFromTrigger(String key, Trigger trigger) throws SchedulerException {
        JobDataMap jobDataMap = scheduler.getJobDetail(trigger.getJobKey()).getJobDataMap();
        return jobDataMap.get(key);
    }

    @Override
    public void updateSavingStatus(String group, String jobId, boolean save) {

        try {
            JobDetail jobDetail = scheduler.getJobDetail(getJobKey(group, jobId));
            JobDataMap jobDataMap = jobDetail.getJobDataMap() ;

            jobDataMap.put(Constants.SAVE.getValue(), save);

            scheduler.addJob(jobDetail, true);

            log.info("updated saving status for topic {}, value {} ", jobDetail.getKey().getName(), jobDataMap.get(Constants.SAVE.getValue()));
        } catch (SchedulerException e) {
            log.error("error updating memory saving status, error: {}", e.getMessage());
        }
    }

    @Override
    public Object getJobMapValue(Constants group, String jobId, Constants param) throws SchedulerException {
        JobDetail jobDetail = scheduler.getJobDetail(getJobKey(group.getValue(), jobId));

        if (jobDetail == null)
            return false;

        JobDataMap jobDataMap = jobDetail.getJobDataMap() ;

        return jobDataMap.get(param.getValue());
    }

    private JobKey getJobKey(String group, String jobId){
        return JobKey.jobKey(jobId, group);
    }
}
