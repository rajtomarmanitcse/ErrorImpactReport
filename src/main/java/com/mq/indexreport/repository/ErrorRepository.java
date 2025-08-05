package com.mq.indexreport.repository;

import com.mq.indexreport.model.ErrorEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ErrorRepository extends JpaRepository<ErrorEvent, Long> {
}
