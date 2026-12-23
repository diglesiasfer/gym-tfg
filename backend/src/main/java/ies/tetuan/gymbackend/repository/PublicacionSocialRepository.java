package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.PublicacionSocial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicacionSocialRepository extends JpaRepository<PublicacionSocial, Long> {
}