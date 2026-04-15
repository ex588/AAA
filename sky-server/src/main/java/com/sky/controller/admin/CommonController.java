package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Autowired
    private AliOssUtil aliOssUtil;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file){
        log.info("文件上传：{}",file);

        try {
            // 1. 生成唯一文件名（调用工具类方法）
            String fileName = AliOssUtil.generateFileName(file.getOriginalFilename());

            // 2. 上传，拿到返回的图片URL
            String filePath = aliOssUtil.upload(file.getBytes(), fileName);

            // 3. 把URL返回给前端（必须！）
            return Result.success(filePath);

        } catch (IOException e) {
            log.error("文件上传失败：{}",e.getMessage());
            // 上传失败，返回错误信息
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }
    }
}