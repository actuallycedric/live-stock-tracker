package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
}
