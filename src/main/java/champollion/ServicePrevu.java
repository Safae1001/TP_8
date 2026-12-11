package champollion;

/** Volumes horaires prévus pour une UE. */
public class ServicePrevu {
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(int volumeCM, int volumeTD, int volumeTP) {
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
    }

    public int getVolumeCM() { return volumeCM; }
    public int getVolumeTD() { return volumeTD; }
    public int getVolumeTP() { return volumeTP; }

    public void ajoute(int cm, int td, int tp) {
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    public int volumePour(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }
}