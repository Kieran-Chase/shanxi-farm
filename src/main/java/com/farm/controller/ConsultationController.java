package com.farm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.farm.common.Result;
import com.farm.entity.Consultation;
import com.farm.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/consultation")
public class ConsultationController {
    @Autowired private ConsultationService consultationService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/list")
    public Result<IPage<Consultation>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) Long productId,
                                             @RequestParam(required = false) Long userId) {
        return Result.ok(consultationService.getConsultationList(page, size, productId, userId));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Consultation consultation) {
        consultation.setUserId(currentUserId());
        consultationService.addConsultation(consultation);
        return Result.ok();
    }

    /**
     * 农户查看自己名下产品的待回复咨询
     * 权限：ROLE_FARMER（已在 SecurityConfig 中配置）
     */
    @GetMapping("/farmer/pending")
    public Result<IPage<Consultation>> farmerPending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(consultationService.getFarmerPendingConsultations(currentUserId(), page, size));
    }

    @PutMapping("/reply/{id}")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        consultationService.replyConsultation(id, body.get("reply"), currentUserId());
        return Result.ok();
    }
}
