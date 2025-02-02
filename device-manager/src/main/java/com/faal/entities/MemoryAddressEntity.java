package com.faal.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "memory_address")
@EntityListeners(AuditingEntityListener.class)
@TableGenerator(name = "memoryAddressGen", table = "JPA_SEQUENCES", pkColumnName = "SEQ_KEY", valueColumnName = "SEQ_VALUE", pkColumnValue = "memory_address_id", initialValue = 0, allocationSize = 1)
public class MemoryAddressEntity {

    @Id
    @Column(name = "memory_address_id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "memoryAddressGen")
    private Long id;
    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    @LastModifiedDate
    @Column(name = "last_update")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime lastUpdate;
    @Column(name = "name")
    private String name;
    @Column(name = "code")
    private String code;
    @Column(name = "address")
    private String address;
    @Column(name = "description")
    private String description;
    @Column(name = "auto_save")
    private boolean autoSave;
    @Column(name = "saving_cron")
    private String savingCron;
    @Column(name = "sampling_rate")
    private Long samplingRate;
    @Column(name = "realtime_values_to_maintain")
    private Long realtimeValuesToMaintain;
    @Column(name = "unit_of_measurement")
    String unitOfMeasurement;
    @ManyToOne()
    @JoinColumn(name = "device_id")
    private DeviceEntity device;
    @OneToMany(mappedBy = "memoryAddress", fetch = FetchType.LAZY)
    private List<MemoryValueEntity> values;
}
