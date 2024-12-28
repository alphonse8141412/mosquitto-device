package com.faal.mock;

import com.faal.scheduler.Job;
import com.faal.services.MemoryAddressService;
import com.faal.services.SchedulerService;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@RequiredArgsConstructor
@Service
public class CreateSchedulerJobs {

    private static final String GROUP_ID = "DEVICE_VALUE_SAVING";

    private final SchedulerService schedulerService;
    private final MemoryAddressService memoryAddressService;

    @Value("${generateMockMemory}")
    private boolean generateMockMemory;

    @PostConstruct
    public void init(){
        if (generateMockMemory)
            createJobs();
    }

    public void createJobs(){
        CreateMemoryAddress.getMemoryAddress()
            .forEach(memoryAddressDto -> {
                try {
                    memoryAddressService.save(memoryAddressDto);
                    schedulerService.scheduleJob(GROUP_ID, Job.class, memoryAddressDto.getCode(), memoryAddressDto.getSavingCron());
                } catch (SchedulerException e) {
                    throw new RuntimeException(e);
                }
            });
    }
}
