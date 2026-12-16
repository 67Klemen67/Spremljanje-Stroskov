package si.um.feri.stroski.repositories;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;
import si.um.feri.stroski.models.Strosek;

import java.time.LocalDate;
import java.util.List;

public interface StrosekRepository extends JpaRepository<Strosek, Long> {
    // Nova metoda za iskanje in razvrščanje hkrati
    List<Strosek> findByNazivContainingIgnoreCase(String naziv, Sort sort);

    List<Strosek> findByDatumBetween(LocalDate od, LocalDate doDatuma);

    @Modifying
    @Transactional
    @Query("UPDATE Strosek s SET s.kategorija = :novoIme WHERE s.kategorija = :staroIme")
    int prenesiStroske(@Param("staroIme") String staroIme, @Param("novoIme") String novoIme);

    boolean existsByKategorija(String kategorija);
}