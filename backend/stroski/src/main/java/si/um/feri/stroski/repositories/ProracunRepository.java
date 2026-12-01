package si.um.feri.stroski.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import si.um.feri.stroski.models.Proracun;

import java.time.LocalDate;
import java.util.Optional;

public interface ProracunRepository extends JpaRepository<Proracun, Long> {
    Optional<Proracun> findByZacetekObdobjaAndKonecObdobja(LocalDate zacetekObdobja, LocalDate konecObdobja);
}