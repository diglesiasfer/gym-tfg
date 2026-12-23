package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.MensajeChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MensajeChatRepository extends JpaRepository<MensajeChat, Long> {
}