package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.ClaseGrupal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaseGrupalRepository extends JpaRepository<ClaseGrupal, Long> {}