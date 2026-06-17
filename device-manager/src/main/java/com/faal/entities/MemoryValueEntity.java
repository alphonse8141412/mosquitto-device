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
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "memory_value")
@EntityListeners(AuditingEntityListener.class)
@ToString
@TableGenerator(name = "memoryValueGen", table = "JPA_SEQUENCES", pkColumnName = "SEQ_KEY", valueColumnName = "SEQ_VALUE", pkColumnValue = "memory_value_id", initialValue = 0, allocationSize = 1)
public class MemoryValueEntity {

    @Id
    @Column(name = "memory_value_id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "memoryValueGen")
    private Long id;
    @LastModifiedDate
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_update", insertable = true, updatable = false)
    private LocalDateTime lastUpdate;
    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "creation_date", insertable = true, updatable = false)
    private LocalDateTime creationDate;
    @Column(name = "value")
    private String value;
    @ManyToOne
    @JoinColumn(name = "memory_address_id")
    private MemoryAddressEntity memoryAddress;
}


