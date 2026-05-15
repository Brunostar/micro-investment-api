package com.microinvest.api.service;

import com.microinvest.api.domain.AppUser;
import com.microinvest.api.repository.AppUserRepository;
import com.microinvest.api.web.dto.CreateUserRequest;
import com.microinvest.api.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;

    @Value("${microinvest.user.initial-funding-balance}")
    private BigDecimal initialFundingBalance;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (appUserRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        var user = new AppUser(request.email().trim(), request.name(), initialFundingBalance);
        user = appUserRepository.save(user);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return toResponse(requireUser(id));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listUsers(Pageable pageable) {
        return appUserRepository.findAll(pageable).map(UserService::toResponse);
    }

    @Transactional(readOnly = true)
    public AppUser requireUser(Long id) {
        return appUserRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private static UserResponse toResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getFundingBalance());
    }
}
