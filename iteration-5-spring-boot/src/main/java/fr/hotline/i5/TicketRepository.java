package fr.hotline.i5;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @EntityGraph(attributePaths = "client")
    Optional<Ticket> findWithClientById(Long id);

    @EntityGraph(attributePaths = "client")
    List<Ticket> findAllByOrderByDateCreationDescIdDesc();
}
