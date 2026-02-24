package org.example.service;

import org.example.model.Historique;
import java.util.List;

public interface IHistoriqueService {

    void ajouterHistorique(Historique h);

    void supprimerHistorique(int id);

    List<Historique> getAllHistorique();

    Historique getHistoriqueById(int id);

    void modifierHistorique(Historique historique);
}
