package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.HadoopJob;
import com.farm.mapper.HadoopJobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class HadoopJobService {

    @Autowired
    private HadoopJobMapper hadoopJobMapper;

    public Page<HadoopJob> getJobList(int page, int size, String status, String jobType) {
        Page<HadoopJob> pageObj = new Page<>(page, size);
        QueryWrapper<HadoopJob> wrapper = new QueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (jobType != null && !jobType.isEmpty()) {
            wrapper.eq("job_type", jobType);
        }

        wrapper.orderByDesc("create_time");
        return hadoopJobMapper.selectPage(pageObj, wrapper);
    }

    public HadoopJob getJobById(Long id) {
        return hadoopJobMapper.selectById(id);
    }

    public HadoopJob createJob(String jobName, String jobType, String inputPath, String outputPath) {
        HadoopJob job = new HadoopJob();
        job.setJobId(UUID.randomUUID().toString());
        job.setJobName(jobName);
        job.setJobType(jobType);
        job.setStatus("PENDING");
        job.setInputPath(inputPath);
        job.setOutputPath(outputPath);
        job.setProgress(0);
        job.setCreateTime(LocalDateTime.now());

        hadoopJobMapper.insert(job);
        return job;
    }

    public void updateJobStatus(Long id, String status, Integer progress, String errorMsg) {
        HadoopJob job = hadoopJobMapper.selectById(id);
        if (job != null) {
            job.setStatus(status);
            job.setProgress(progress);
            job.setErrorMsg(errorMsg);

            if ("RUNNING".equals(status) && job.getStartTime() == null) {
                job.setStartTime(LocalDateTime.now());
            }
            if (("SUCCESS".equals(status) || "FAILED".equals(status)) && job.getEndTime() == null) {
                job.setEndTime(LocalDateTime.now());
            }

            hadoopJobMapper.updateById(job);
        }
    }

    public Map<String, Object> getJobStatistics() {
        Map<String, Object> stats = new HashMap<>();

        QueryWrapper<HadoopJob> wrapper = new QueryWrapper<>();
        stats.put("total", hadoopJobMapper.selectCount(wrapper));

        wrapper = new QueryWrapper<>();
        wrapper.eq("status", "RUNNING");
        stats.put("running", hadoopJobMapper.selectCount(wrapper));

        wrapper = new QueryWrapper<>();
        wrapper.eq("status", "SUCCESS");
        stats.put("success", hadoopJobMapper.selectCount(wrapper));

        wrapper = new QueryWrapper<>();
        wrapper.eq("status", "FAILED");
        stats.put("failed", hadoopJobMapper.selectCount(wrapper));

        return stats;
    }

    public void simulateJobExecution(Long jobId) {
        new Thread(() -> {
            try {
                updateJobStatus(jobId, "RUNNING", 0, null);
                Thread.sleep(2000);

                updateJobStatus(jobId, "RUNNING", 30, null);
                Thread.sleep(2000);

                updateJobStatus(jobId, "RUNNING", 60, null);
                Thread.sleep(2000);

                updateJobStatus(jobId, "RUNNING", 90, null);
                Thread.sleep(2000);

                updateJobStatus(jobId, "SUCCESS", 100, null);
            } catch (Exception e) {
                updateJobStatus(jobId, "FAILED", 0, e.getMessage());
            }
        }).start();
    }
}
