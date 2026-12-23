package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.LogroCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogroCatalogoRepository extends JpaRepository<LogroCatalogo, Long> {
}