package com.faal.entities;

import com.faal.enumerate.Status;
import com.faal.enumerate.TopicType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
@Table(name = "topic")
@EntityListeners(AuditingEntityListener.class)
@TableGenerator(name = "topicGen", table = "JPA_SEQUENCES", pkColumnName = "SEQ_KEY", valueColumnName = "SEQ_VALUE", pkColumnValue = "topic_id", initialValue = 0, allocationSize = 1)
public class TopicEntity {

    @Id
    @Column(name = "topic_id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "topicGen")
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
    @Column(name = "description")
    private String description;
    @Column(name = "qos")
    private int qos;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;
    @Column(name = "topic_type")
    @Enumerated(EnumType.STRING)
    private TopicType type;
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "broker_id")
    BrokerEntity broker;
}
