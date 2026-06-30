package com.ecom.ai.service;

import com.ecom.ai.entity.SysUser;
import com.ecom.ai.repository.SysUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户上下文：从 SecurityContext 解析用户与所属店铺。
 */
@Component
public class UserContext {

    private final SysUserRepository userRepository;

    public UserContext(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : auth.getName();
    }

    public SysUser currentUser() {
        String username = currentUsername();
        if (username == null) {
            return null;
        }
        return userRepository.findByUsername(username).orElse(null);
    }

    /** 当前用户的所属店铺；未登录则返回 1（演示默认店铺）。 */
    public Long currentShopId() {
        SysUser u = currentUser();
        if (u != null && u.getShopId() != null) {
            return u.getShopId();
        }
        return 1L;
    }
}
