package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.SystemLog;
import com.farm.mapper.SystemLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SystemLogService {

    @Autowired
    private SystemLogMapper systemLogMapper;

    public Page<SystemLog> getLogPage(int page, int size, String module, String username, LocalDateTime startTime, LocalDateTime endTime) {
        Page<SystemLog> pageObj = new Page<>(page, size);
        QueryWrapper<SystemLog> wrapper = new QueryWrapper<>();

        if (module != null && !module.isEmpty()) {
            wrapper.eq("module", module);
        }
        if (username != null && !username.isEmpty()) {
            wrapper.like("username", username);
        }
        if (startTime != null) {
            wrapper.ge("create_time", startTime);
        }
        if (endTime != null) {
            wrapper.le("create_time", endTime);
        }

        wrapper.orderByDesc("create_time");
        return systemLogMapper.selectPage(pageObj, wrapper);
    }

    public void saveLog(SystemLog log) {
        log.setCreateTime(LocalDateTime.now());
        systemLogMapper.insert(log);
    }

    public void deleteLog(Long id) {
        systemLogMapper.deleteById(id);
    }

    public void clearLogs(LocalDateTime before) {
        QueryWrapper<SystemLog> wrapper = new QueryWrapper<>();
        if (before != null) {
            wrapper.lt("create_time", before);
        }
        systemLogMapper.delete(wrapper);
    }

    public List<String> getModules() {
        return systemLogMapper.selectList(new QueryWrapper<SystemLog>().select("DISTINCT module"))
                .stream()
                .map(SystemLog::getModule)
                .distinct()
                .toList();
    }
}
