package champollion;

import java.time.LocalDate;

/** Une séance planifiée pour un enseignant. */
public class Intervention {
    private final LocalDate debut;
    private final int heureDebut;
    private final int duree;
    private boolean annulee;
    private final UE ue;
    private final Salle salle;
    private final TypeIntervention type;

    /**
     * @param debut date de l'intervention
     * @param heureDebut heure de début (par exemple 8 pour 8 h)
     * @param duree durée en heures
     * @param ue UE concernée
     * @param salle salle concernée
     * @param type type CM, TD ou TP
     */
    public Intervention(LocalDate debut, int heureDebut, int duree,
                        UE ue, Salle salle, TypeIntervention type) {
        this.debut = debut;
        this.heureDebut = heureDebut;
        this.duree = duree;
        this.ue = ue;
        this.salle = salle;
        this.type = type;
    }

    public LocalDate getDebut() { return debut; }
    public int getHeureDebut() { return heureDebut; }
    public int getDuree() { return duree; }
    public boolean isAnnulee() { return annulee; }
    public UE getUe() { return ue; }
    public Salle getSalle() { return salle; }
    public TypeIntervention getType() { return type; }
    public void annuler() { annulee = true; }
} 