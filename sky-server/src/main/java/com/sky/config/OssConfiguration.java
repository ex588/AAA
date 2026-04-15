package com.sky.config;

import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置类，用于创建阿里云文件上传工具类对象
 * 这个类 = OSS 工具类的 “工厂”它的工作只有三步：
 * 读取你配置的 4 个阿里云参数
 * 自动创建好上传工具
 * 交给 Spring，让你随时用
 * 想上传使用
 * @Autowired
 * private AliOssUtil aliOssUtil;
 * 就可以了
 */

@Configuration
@Slf4j
public class OssConfiguration {
    @Bean
    public AliOssUtil getAilOssUtil(AliOssProperties aliOssProperties){
        log.info("开始创建阿里云文件上传工具类对象",aliOssProperties);
        return new AliOssUtil(
                aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName()
        );


    }
}
