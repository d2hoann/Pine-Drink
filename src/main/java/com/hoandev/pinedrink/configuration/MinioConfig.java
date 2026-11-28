package com.hoandev.pinedrink.configuration;

import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for MinIO client.
 */
@Configuration
@Slf4j
public class MinioConfig {

    /**
     * Tạo MinIO client với endpoint và thông tin xác thực đã cấu hình.
     *
     * @param properties cấu hình của thành phần đang khởi tạo
     * @return MinIO client với endpoint và thông tin xác thực đã cấu hình
     */
    @Bean
    public MinioClient minioClient(MinioProperties properties) {
        log.info("Initializing MinIO client with endpoint: {}", properties.getEndpoint());
        return MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
    }

}
