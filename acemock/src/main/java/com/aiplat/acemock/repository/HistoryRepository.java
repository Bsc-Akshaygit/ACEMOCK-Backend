package com.aiplat.acemock.repository;

import com.aiplat.acemock.entity.History;
import com.aiplat.acemock.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistoryRepository extends JpaRepository<History,Integer> {
    List<History> findByUser(UserEntity user);
    Optional<History> findByIdAndUser(int id, UserEntity user);
}
