package repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import topico.Topico;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {
}
