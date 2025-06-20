package com.yugo.token.repository;

import com.yugo.token.model.ProvisionToken;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProvisionTokenRepository extends JpaRepository<ProvisionToken, UUID> {

}
