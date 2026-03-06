package com.fisec_sse.service.BIC;

import com.fisec_sse.repository.BicDirectoryRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BicRedisCacheService {

    private final RedisTemplate<String, String> redisTemplate;
    private final BicDirectoryRepository bicDirectoryRepository;

    private static final String BIC_SET = "BIC_DIRECTORY";

    @PostConstruct
    public void loadBicDirectory() {

        System.out.println("Loading BIC directory into Redis...");

        List<String> bics = bicDirectoryRepository.findAllBics();

        for (String bic : bics) {
            redisTemplate.opsForSet().add(BIC_SET, bic);
        }

        System.out.println("Loaded BIC count: " + bics.size());
    }

    public boolean exists(String bic) {

        Boolean exists =
                redisTemplate.opsForSet().isMember(BIC_SET, bic);

        return Boolean.TRUE.equals(exists);
    }
}