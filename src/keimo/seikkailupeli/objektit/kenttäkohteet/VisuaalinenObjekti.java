package keimo.seikkailupeli.objektit.kenttäkohteet;

import keimo.seikkailupeli.assets.Assets;

import java.util.ArrayList;

public class VisuaalinenObjekti extends KenttäKohde {

    private String tekstuurinNimi;

    public VisuaalinenObjekti(int sijX, int sijY, ArrayList<String> ominaisuusLista) {
        super(sijX, sijY, ominaisuusLista);
        super.nimi = "Koriste-esine";
        if (ominaisuusLista != null) {
            for (String ominaisuus : ominaisuusLista) {
                if (ominaisuus.startsWith("kuva=")) {
                    this.tiedostonNimi = ominaisuus.substring(5);
                    this.katsomisTeksti = ominaisuus.substring(5, ominaisuus.length()-4);
                    this.tekstuurinNimi = this.katsomisTeksti;
                }
                else if (ominaisuus.startsWith("dialogi=")) {
                    this.katsomisDialogi = ominaisuus.substring(8);
                }
            }
            if (tiedostonNimi.endsWith("_e.png")) {
                this.este = true;
            }
        }
        this.tekstuuri = Assets.annaKoristeEsineTekstuuri(this.tekstuurinNimi);
        päivitäLisäOminaisuudet();
        super.asetaTiedot();
    }

    @Override
    public String annaNimiSijamuodossa(String sijamuoto) {
        return katsomisTeksti;
    }

    public String annaTekstuurinNimi() {
        return tekstuurinNimi;
    }
    
    public String annaKuvanTiedostoNimi() {
        return tiedostonNimi;
    }

    public boolean onkoKatsottava() {
        return this.katsomisDialogi != null;
    }

    private String katsomisDialogi;
    public String annaKatsomisDialogi() {
        return katsomisDialogi;
    }
    public void asetaKatsomisDialogi(String dialogi) {
        if (dialogi == null) {
            this.katsomisDialogi = null;
        }
        else {
            this.katsomisDialogi = dialogi;
        }
        päivitäLisäOminaisuudet();
    }

    public void päivitäLisäOminaisuudet() {
        if (this.lisäOminaisuudet != null) {
            this.lisäOminaisuudet.removeIf(ominaisuus -> ominaisuus.startsWith("kuva="));
            this.lisäOminaisuudet.add("kuva="+ tiedostonNimi);
            this.lisäOminaisuudet.removeIf(ominaisuus -> ominaisuus.startsWith("katsottava="));
            this.lisäOminaisuudet.removeIf(ominaisuus -> ominaisuus.startsWith("dialogi="));
            if (this.katsomisDialogi != null) this.lisäOminaisuudet.add("dialogi=" + katsomisDialogi);
            this.lisäOminaisuudet.removeIf(ominaisuus -> ominaisuus.startsWith("tavoite="));
            super.asetaTiedot();
        }
    }
}
