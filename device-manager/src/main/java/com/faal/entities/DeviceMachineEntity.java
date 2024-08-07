package com.faal.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * The persistent class for the deviceMachine database table.
 */
@Data
@Entity
@Table(name = "device_machine")
@EntityListeners(AuditingEntityListener.class)
@TableGenerator(name = "deviceMachineGen", table = "JPA_SEQUENCES", pkColumnName = "SEQ_KEY", valueColumnName = "SEQ_VALUE", pkColumnValue = "deviceMachine_id", initialValue = 0, allocationSize = 1)
public class DeviceMachineEntity {

    @Id
    @Column(name = "device_machine_id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "deviceMachineGen")
    private Long id;
    @Column(name = "machine_id")
    private Long machineId;
    @Column(name = "machine_name")
    private String machineName;
    @Column(name = "creation_date")
    @CreatedDate
    private LocalDateTime creationDate;
    @Column(name = "last_update")
    @LastModifiedDate
    private LocalDateTime lastUpdate;
    @ManyToOne
    @JoinColumn(name = "device_id")
    private DeviceEntity device;
}
