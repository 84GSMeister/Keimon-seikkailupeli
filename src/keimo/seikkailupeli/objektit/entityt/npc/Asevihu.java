package keimo.seikkailupeli.objektit.entityt.npc;

import keimo.keimoengine.grafiikat.*;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.KuvaObjekti;

import java.util.ArrayList;

public class Asevihu extends Vihollinen {

    public int tilanKesto = 100;
    public boolean ampunut = false;
    private Renderöitävä kävelyTekstuuri = Assets.annaTekstuuri("asevihu");
    private Renderöitävä ampumisTekstuuri = Assets.annaTekstuuri("asevihu_ampuminen");
    private Renderöitävä ämpäröityTekstuuri = Assets.annaTekstuuri("asevihu_ämpäröity");
    private Renderöitävä lyötyTekstuuri = Assets.annaTekstuuri("asevihu_lyöty");

    public AsevihuState asevihunTila = AsevihuState.KÄVELY;
    public enum AsevihuState {
        KÄVELY,
        AMPUMINEN;
    }

    public Asevihu(int sijX, int sijY, ArrayList<String> ominaisuusLista) {
        super(sijX, sijY, ominaisuusLista);
        super.hp = 2;
        super.maxHp = super.hp;
        super.vahinko = 1;
        super.nopeus = 3;
        super.tekeeVahinkoa = true;
        super.ampuu = true;
        super.ammusVahinko = 2;
        super.tiedostonNimi = "tiedostot/kuvat/npc/asevihu.gif";
        super.tekstuuri = kävelyTekstuuri;
        super.kilpiTehoaa = true;
        super.sijX = sijX;
        super.sijY = sijY;
        super.hitbox.setLocation(sijX * 64, sijY * 64);
        super.nimi = "Asevihu";
        super.tehoavatAseet.add("Vesiämpäri");
        super.tehoavatAseet.add("Pesäpallomaila");
        super.tekstuuriObjekti = new KuvaObjekti(super.tekstuuri);
        super.asetaTiedot();
    }

    @Override
    public void kukista(String kukistusTapa) {
        switch (kukistusTapa) {
            case "Ämpäri", "Vesiämpäri" -> {
                this.tekstuuri = ämpäröityTekstuuri;
            }
            case "Pesäpallomaila" -> {
                this.tekstuuri = lyötyTekstuuri;
            }
        }
        super.kukista(kukistusTapa);
    }

    @Override
    public void valitseTekstuuri() {
        switch (this.asevihunTila) {
            default: super.tekstuuri = kävelyTekstuuri; break;
            case KÄVELY: super.tekstuuri = kävelyTekstuuri; break;
            case AMPUMINEN: super.tekstuuri = ampumisTekstuuri; break;
        }
        super.valitseTekstuuri();
    }

    @Override
    public String annaNimiSijamuodossa(String sijamuoto) {
        switch (sijamuoto) {
            case "nominatiivi": return "Asevihu";
            case "genetiivi": return "Asevihun";
            case "esiivi": return "Asevihuna";
            case "partitiivi": return "Asevihua";
            case "translatiivi": return "Asevihuksi";
            case "inessiivi": return "Asevihussa";
            case "elatiivi": return "Asevihusta";
            case "illatiivi": return "Asevihuun";
            case "adessiivi": return "Asevihulla";
            case "ablatiivi": return "Asevihulta";
            case "allatiivi": return "Asevihulle";
            default: return "Asevihu";
        }
    }
}
