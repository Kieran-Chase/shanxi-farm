package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.HadoopJob;
import com.farm.service.HadoopJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/hadoop")
public class HadoopJobController {

    @Autowired
    private HadoopJobService hadoopJobService;

    @GetMapping("/jobs")
    public ResponseEntity<Map<String, Object>> getJobs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String jobType) {

        Page<HadoopJob> jobPage = hadoopJobService.getJobList(page, size, status, jobType);

        Map<String, Object> response = new HashMap<>();
        response.put("jobs", jobPage.getRecords());
        response.put("total", jobPage.getTotal());
        response.put("page", jobPage.getCurrent());
        response.put("size", jobPage.getSize());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<HadoopJob> getJobById(@PathVariable Long id) {
        HadoopJob job = hadoopJobService.getJobById(id);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(job);
    }

    @PostMapping("/jobs")
    public ResponseEntity<HadoopJob> createJob(@RequestBody Map<String, String> request) {
        String jobName = request.get("jobName");
        String jobType = request.get("jobType");
        String inputPath = request.get("inputPath");
        String outputPath = request.get("outputPath");

        HadoopJob job = hadoopJobService.createJob(jobName, jobType, inputPath, outputPath);
        hadoopJobService.simulateJobExecution(job.getId());

        return ResponseEntity.ok(job);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(hadoopJobService.getJobStatistics());
    }

    @PostMapping("/jobs/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelJob(@PathVariable Long id) {
        hadoopJobService.updateJobStatus(id, "FAILED", 0, "Job cancelled by user");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Job cancelled successfully");
        return ResponseEntity.ok(response);
    }
}
