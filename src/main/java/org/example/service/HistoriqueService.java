package org.example.service;

import org.example.model.Historique;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HistoriqueService implements IHistoriqueService {

    private List<Historique> historiques = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public void ajouterHistorique(Historique h) {
        h.setId(idCounter++);
        h.setDate(LocalDateTime.now());
        historiques.add(h);
    }

    @Override
    public void supprimerHistorique(int id) {
        historiques.removeIf(h -> h.getId() == id);
    }

    @Override
    public List<Historique> getAllHistorique() {
        return historiques;
    }

    @Override
    public Historique getHistoriqueById(int id) {
        Optional<Historique> h = historiques.stream().filter(hist -> hist.getId() == id).findFirst();
        return h.orElse(null);
    }
}
