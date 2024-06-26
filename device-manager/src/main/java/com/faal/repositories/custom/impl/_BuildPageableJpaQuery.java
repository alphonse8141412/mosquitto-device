package com.faal.repositories.custom.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.EntityPath;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class _BuildPageableJpaQuery<T> {
    public JPAQuery<T> buildQuery(EntityManager entityManager, BooleanBuilder builder, EntityPath<?> qEntity){
        JPAQuery<T> jpaQuery = new JPAQuery<>(entityManager);
        JPAQuery<T> query = jpaQuery.from(qEntity);

        query.where(builder);
        return query;
    }

    public Page<T> builder(EntityManager entityManager, BooleanBuilder builder, EntityPath<?> qEntity, Pageable pageable){
        JPAQuery<T> query = this.buildQuery(entityManager,builder, qEntity);
        long total = query.fetchCount();

        int pageSize = pageable.getPageSize();
        int offset = (int) pageable.getOffset();

        query.offset(offset);

        query.limit(pageSize);

        PathBuilder<T> entityPath = new PathBuilder<>(query.getType(), qEntity.getMetadata());

        for (Sort.Order order : pageable.getSort()) {
            PathBuilder<Object> path = entityPath.get(order.getProperty());
            query.orderBy(new OrderSpecifier(Order.valueOf(order.getDirection().name()), path));
        }

        return new PageImpl<T>(query.fetch(), pageable, total);

    }
}
