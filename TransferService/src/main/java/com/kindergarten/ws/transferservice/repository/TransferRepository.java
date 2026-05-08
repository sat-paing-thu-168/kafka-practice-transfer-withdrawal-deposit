package com.kindergarten.ws.transferservice.repository;

import com.kindergarten.ws.transferservice.model.TransferObj;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<TransferObj, String> {
}
