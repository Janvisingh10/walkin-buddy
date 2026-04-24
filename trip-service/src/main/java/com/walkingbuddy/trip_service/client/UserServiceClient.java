package com.walkingbuddy.trip_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-service",
        fallback = UserServiceClient.UserServiceFallback.class
)
public interface UserServiceClient {

    @GetMapping("/api/users/{id}")
    Object getUserById(@PathVariable("id") Long id);

    @org.springframework.stereotype.Component
    class UserServiceFallback implements UserServiceClient {
        @Override
        public Object getUserById(Long id) {
            return null;
        }
    }
}