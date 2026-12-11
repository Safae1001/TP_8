package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Un enseignant possède un service prévu et des interventions planifiées. */
public class Enseignant extends Personne {
    private final Map<UE, ServicePrevu> servicesPrevus = new HashMap<>();
    private final List<Intervention> interventions = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /** Total du service prévu, converti en heures équivalent TD. */
    public int heuresPrevues() {
        double total = 0.0;
        for (ServicePrevu service : servicesPrevus.values()) {
            total += equivalentTD(service);
        }
        return (int) Math.round(total);
    }

    /** Service prévu pour une UE, en heures équivalent TD. */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu service = servicesPrevus.get(ue);
        return service == null ? 0 : (int) Math.round(equivalentTD(service));
    }

    /** Ajoute des volumes au service prévu de l'UE. */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        Objects.requireNonNull(ue, "L'UE ne doit pas être null");
        ServicePrevu service = servicesPrevus.get(ue);
        if (service == null) {
            servicesPrevus.put(ue, new ServicePrevu(volumeCM, volumeTD, volumeTP));
        } else {
            service.ajoute(volumeCM, volumeTD, volumeTP);
        }
    }

    /** Ajoute une intervention si le cumul planifié reste dans le service prévu. */
    public void ajouteIntervention(Intervention intervention) {
        Objects.requireNonNull(intervention, "L'intervention ne doit pas être null");
        UE ue = Objects.requireNonNull(intervention.getUe(), "L'UE de l'intervention ne doit pas être null");
        TypeIntervention type = Objects.requireNonNull(intervention.getType(), "Le type ne doit pas être null");
        if (intervention.getDuree() <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive");
        }

        ServicePrevu service = servicesPrevus.get(ue);
        int volumeAutorise = service == null ? 0 : service.volumePour(type);
        int dejaPlanifie = 0;
        for (Intervention existante : interventions) {
            if (!existante.isAnnulee() && existante.getUe() == ue && existante.getType() == type) {
                dejaPlanifie += existante.getDuree();
            }
        }
        if (dejaPlanifie + intervention.getDuree() > volumeAutorise) {
            throw new IllegalArgumentException("Le service prévu serait dépassé pour cette UE et ce type");
        }
        interventions.add(intervention);
    }

    /** Nombre d'heures encore à planifier pour une UE et un type donnés. */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        Objects.requireNonNull(ue, "L'UE ne doit pas être null");
        Objects.requireNonNull(type, "Le type ne doit pas être null");
        ServicePrevu service = servicesPrevus.get(ue);
        int prevu = service == null ? 0 : service.volumePour(type);
        int planifie = 0;
        for (Intervention intervention : interventions) {
            if (!intervention.isAnnulee() && intervention.getUe() == ue && intervention.getType() == type) {
                planifie += intervention.getDuree();
            }
        }
        return prevu - planifie;
    }

    /** Un enseignant est en sous-service si son service prévu est inférieur à 192 h équivalent TD. */
    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    private double equivalentTD(ServicePrevu service) {
        return 1.5 * service.getVolumeCM()
                + service.getVolumeTD()
                + 0.75 * service.getVolumeTP();
    }
}