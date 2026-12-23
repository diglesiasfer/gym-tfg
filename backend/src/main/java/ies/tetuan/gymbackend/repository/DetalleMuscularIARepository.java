package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.DetalleMuscularIA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetalleMuscularIARepository extends JpaRepository<DetalleMuscularIA, Long> {
}