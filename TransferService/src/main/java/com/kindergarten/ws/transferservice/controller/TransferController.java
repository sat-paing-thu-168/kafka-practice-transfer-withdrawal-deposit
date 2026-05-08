package com.kindergarten.ws.transferservice.controller;

import com.kindergarten.ws.transferservice.model.TransferEntity;
import com.kindergarten.ws.transferservice.service.TransferService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public boolean transfer(@RequestBody TransferEntity transferEntity) {
        return transferService.transfer(transferEntity);
    }
}
