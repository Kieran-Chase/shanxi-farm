package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Consultation;
import com.farm.mapper.ConsultationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsultationService {
    @Autowired private ConsultationMapper consultationMapper;

    public IPage<Consultation> getConsultationList(int page, int size, Long productId, Long userId) {
        LambdaQueryWrapper<Consultation> qw = new LambdaQueryWrapper<>();
        if (productId != null) qw.eq(Consultation::getProductId, productId);
        if (userId != null) qw.eq(Consultation::getUserId, userId);
        qw.orderByDesc(Consultation::getCreateTime);
        return consultationMapper.selectPage(new Page<>(page, size), qw);
    }

    /**
     * 查询指定农户名下产品的待回复咨询
     */
    public IPage<Consultation> getFarmerPendingConsultations(Long farmerId, int page, int size) {
        return consultationMapper.selectFarmerPending(new Page<>(page, size), farmerId);
    }

    public void addConsultation(Consultation consultation) {
        consultation.setStatus(0); // 待回复
        consultationMapper.insert(consultation);
    }

    public void replyConsultation(Long id, String reply, Long replyUserId) {
        Consultation c = consultationMapper.selectById(id);
        if (c == null) throw new RuntimeException("咨询不存在");
        c.setReply(reply);
        c.setReplyUserId(replyUserId);
        c.setReplyTime(LocalDateTime.now());
        c.setStatus(1); // 已回复
        consultationMapper.updateById(c);
    }
}
