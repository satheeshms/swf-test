package com.softwarefactory.registry.team.repository;

import java.util.UUID;

import com.softwarefactory.registry.team.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, UUID> {
}
