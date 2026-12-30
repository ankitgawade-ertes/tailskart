package com.tailskart.catalog.service;

import com.tailskart.catalog.domain.StockMovement;
import com.tailskart.catalog.domain.Variant;
import com.tailskart.catalog.repository.StockMovementRepository;
import com.tailskart.catalog.repository.VariantRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {
    private final VariantRepository variantRepo;
    private final StockMovementRepository movementRepo;

    public StockService(VariantRepository variantRepo, StockMovementRepository movementRepo) {
        this.variantRepo = variantRepo;
        this.movementRepo = movementRepo;
    }

    @Transactional
    public Variant adjustStock(String variantId, int delta, Enums.StockReason reason, String note, String actor) {
        Variant v = variantRepo.findById(variantId)
                .orElseThrow(() -> ApiException.notFound("Variant not found"));
        int next = v.getStock() + delta;
        if (next < 0) {
            throw ApiException.badRequest("Insufficient stock for " + v.getLabel());
        }
        v.setStock(next);
        variantRepo.save(v);

        StockMovement m = new StockMovement();
        m.setVariantId(variantId);
        m.setDelta(delta);
        m.setBalance(next);
        m.setReason(reason);
        m.setNote(note);
        m.setActor(actor);
        movementRepo.save(m);
        return v;
    }
}
