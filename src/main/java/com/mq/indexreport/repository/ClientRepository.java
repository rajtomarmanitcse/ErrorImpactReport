package com.mq.indexreport.repository;


import com.mq.indexreport.model.ClientProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<ClientProduct, Long> {

    List<ClientProduct> findByProductId(String productId);
}
