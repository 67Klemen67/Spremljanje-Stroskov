package si.um.feri.stroski.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import si.um.feri.stroski.models.PorabaPoKategoriji;
import si.um.feri.stroski.models.Strosek;
import si.um.feri.stroski.repositories.StrosekRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/pregled")
public class PregledController {

    private final StrosekRepository strosekRepository;

    public PregledController(StrosekRepository strosekRepository) {
        this.strosekRepository = strosekRepository;
    }

    @GetMapping("/poraba")
    public List<PorabaPoKategoriji> vrniPorabo() {
        Map<String, Double> vsotePoKategorijah = new HashMap<>();

        for (Strosek strosek : strosekRepository.findAll()) {
            String kategorija = strosek.getKategorija();

            if (kategorija == null || kategorija.isBlank()) {
                kategorija = "Brez kategorije";
            } else {
                kategorija = kategorija.trim();
            }

            vsotePoKategorijah.merge(kategorija, strosek.getZnesek(), Double::sum);
        }

        double skupnaPoraba = vsotePoKategorijah.values()
                .stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        List<Map.Entry<String, Double>> vnosi =
                new ArrayList<>(vsotePoKategorijah.entrySet());

        vnosi.sort((prvi, drugi) -> {
            int primerjavaZneskov =
                    Double.compare(drugi.getValue(), prvi.getValue());

            if (primerjavaZneskov != 0) {
                return primerjavaZneskov;
            }

            return prvi.getKey().compareToIgnoreCase(drugi.getKey());
        });

        List<PorabaPoKategoriji> rezultat = new ArrayList<>();

        for (Map.Entry<String, Double> vnos : vnosi) {
            double znesek = vnos.getValue();
            double delez = skupnaPoraba == 0 ? 0 : znesek / skupnaPoraba * 100;

            rezultat.add(new PorabaPoKategoriji(
                    vnos.getKey(),
                    znesek,
                    delez
            ));
        }

        return rezultat;
    }
}