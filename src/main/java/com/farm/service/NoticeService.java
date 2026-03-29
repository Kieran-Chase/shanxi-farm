package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Notice;
import com.farm.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NoticeService {
    @Autowired private NoticeMapper noticeMapper;

    public IPage<Notice> getNoticeList(int page, int size, Integer type, Integer status) {
        LambdaQueryWrapper<Notice> qw = new LambdaQueryWrapper<>();
        if (type != null) qw.eq(Notice::getType, type);
        if (status != null) qw.eq(Notice::getStatus, status);
        else qw.eq(Notice::getStatus, 1); // 默认已发布
        qw.orderByDesc(Notice::getCreateTime);
        return noticeMapper.selectPage(new Page<>(page, size), qw);
    }

    public Notice getNoticeDetail(Long id) {
        return noticeMapper.selectById(id);
    }

    public void addNotice(Notice notice) {
        if (notice.getStatus() == null) notice.setStatus(1);
        noticeMapper.insert(notice);
    }

    public void updateNotice(Notice notice) {
        noticeMapper.updateById(notice);
    }

    public void deleteNotice(Long id) {
        noticeMapper.deleteById(id);
    }
}
