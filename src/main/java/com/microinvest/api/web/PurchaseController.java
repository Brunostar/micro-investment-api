package com.microinvest.api.web;

import com.microinvest.api.service.PurchaseService;
import com.microinvest.api.web.dto.RecordPurchaseRequest;
import com.microinvest.api.web.dto.RecordPurchaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/{userId}/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public RecordPurchaseResponse recordPurchase(@PathVariable Long userId, @Valid @RequestBody RecordPurchaseRequest request) {
        return purchaseService.recordPurchase(userId, request);
    }
}
