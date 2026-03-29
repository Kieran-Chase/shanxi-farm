package com.farm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.farm.common.Result;
import com.farm.entity.Notice;
import com.farm.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {
    @Autowired private NoticeService noticeService;

    @GetMapping("/list")
    public Result<IPage<Notice>> list(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) Integer type,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(noticeService.getNoticeList(page, size, type, status));
    }

    @GetMapping("/detail/{id}")
    public Result<Notice> detail(@PathVariable Long id) {
        return Result.ok(noticeService.getNoticeDetail(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Notice notice) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        notice.setPublisherId(userId);
        noticeService.addNotice(notice);
        return Result.ok();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Notice notice) {
        noticeService.updateNotice(notice);
        return Result.ok();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.ok();
    }
}
