package com.faal.entities;

import com.faal.enumerate.DeviceStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "device")
@EntityListeners(AuditingEntityListener.class)
@TableGenerator(name = "deviceGen", table = "JPA_SEQUENCES", pkColumnName = "SEQ_KEY", valueColumnName = "SEQ_VALUE", pkColumnValue = "device_id", initialValue = 0, allocationSize = 1)
public class DeviceEntity {

    @Id
    @Column(name = "device_id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "deviceGen")
    private Long id;
    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "creation_date", insertable = true, updatable = false)
    private LocalDateTime creationDate;
    @LastModifiedDate
    @Column(name = "last_update", insertable = false, updatable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime lastUpdate;
    @Column(name = "name")
    private String name;
    @Column(name = "code")
    private String code;
    @Column(name = "description")
    private String description;
    @Column(name = "ip_address")
    private String ipAddress;
    @Column(name = "serial_address")
    private String serialAddress;
    @Column(name = "model")
    private String model;
    @Column(name = "producer")
    private String producer;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private DeviceStatus status;
    @Column(name = "location")
    private String location;
    @ManyToOne
    @JoinColumn(name = "device_type_id")
    private DeviceTypeEntity deviceType;
    @OneToOne
    @JoinColumn(name = "topic_in_id")
    TopicEntity topicIn;
    @OneToOne
    @JoinColumn(name = "topic_out_id")
    TopicEntity topicOut;
    @OneToMany(mappedBy = "device", cascade = CascadeType.MERGE)
    List<MemoryAddressEntity> memoryAddress;
    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeviceMachineEntity> machines;
}

