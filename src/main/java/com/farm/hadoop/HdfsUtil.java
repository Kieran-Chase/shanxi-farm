package com.farm.hadoop;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * HDFS 文件操作工具类
 * 用于与Hadoop HDFS交互，实现数据的上传、下载、读取等操作
 */
@Slf4j
@Component
public class HdfsUtil {

    @Value("${hadoop.hdfs-uri}")
    private String hdfsUri;

    @Value("${hadoop.user}")
    private String hdfsUser;

    private Configuration conf;

    @PostConstruct
    public void init() {
        conf = new Configuration();
        conf.set("fs.defaultFS", hdfsUri);
        conf.set("dfs.client.use.datanode.hostname", "true");
        log.info("HDFS初始化完成, URI: {}", hdfsUri);
    }

    private FileSystem getFs() throws Exception {
        return FileSystem.get(new URI(hdfsUri), conf, hdfsUser);
    }

    /**
     * 上传文件到HDFS
     */
    public void uploadFile(String localPath, String hdfsPath) throws Exception {
        try (FileSystem fs = getFs()) {
            Path src = new Path(localPath);
            Path dst = new Path(hdfsPath);
            fs.copyFromLocalFile(src, dst);
            log.info("文件上传成功: {} -> {}", localPath, hdfsPath);
        }
    }

    /**
     * 从HDFS下载文件
     */
    public void downloadFile(String hdfsPath, String localPath) throws Exception {
        try (FileSystem fs = getFs()) {
            fs.copyToLocalFile(false, new Path(hdfsPath), new Path(localPath), true);
            log.info("文件下载成功: {} -> {}", hdfsPath, localPath);
        }
    }

    /**
     * 创建HDFS目录
     */
    public boolean mkdir(String path) throws Exception {
        try (FileSystem fs = getFs()) {
            return fs.mkdirs(new Path(path));
        }
    }

    /**
     * 列出HDFS目录下的文件
     */
    public List<String> listFiles(String path) throws Exception {
        List<String> files = new ArrayList<>();
        try (FileSystem fs = getFs()) {
            FileStatus[] statuses = fs.listStatus(new Path(path));
            for (FileStatus status : statuses) {
                files.add(status.getPath().toString() + (status.isDirectory() ? "/" : ""));
            }
        }
        return files;
    }

    /**
     * 读取HDFS文件内容
     */
    public String readFile(String path) throws Exception {
        try (FileSystem fs = getFs();
             FSDataInputStream in = fs.open(new Path(path));
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }

    /**
     * 删除HDFS文件/目录
     */
    public boolean delete(String path, boolean recursive) throws Exception {
        try (FileSystem fs = getFs()) {
            return fs.delete(new Path(path), recursive);
        }
    }

    /**
     * 检查文件是否存在
     */
    public boolean exists(String path) throws Exception {
        try (FileSystem fs = getFs()) {
            return fs.exists(new Path(path));
        }
    }

    /**
     * 写入数据到HDFS（用于将分析结果写入HDFS）
     */
    public void writeFile(String path, String content) throws Exception {
        try (FileSystem fs = getFs();
             FSDataOutputStream out = fs.create(new Path(path), true)) {
            out.write(content.getBytes("UTF-8"));
            out.flush();
            log.info("数据写入HDFS成功: {}", path);
        }
    }
}
