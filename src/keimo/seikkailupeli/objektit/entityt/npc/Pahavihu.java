package keimo.seikkailupeli.objektit.entityt.npc;

import keimo.keimoengine.grafiikat.Renderöitävä;
import keimo.seikkailupeli.assets.Assets;
import keimo.seikkailupeli.assets.KuvaObjekti;

import java.util.ArrayList;

public class Pahavihu extends Vihollinen {

    private Renderöitävä vakioTekstuuri = Assets.annaTekstuuri("pahavihu");
    private Renderöitävä lyötyTekstuuri = Assets.annaTekstuuri("pahavihu_lyöty");

    public Pahavihu(int sijX, int sijY, ArrayList<String> ominaisuusLista) {
        super(sijX, sijY, ominaisuusLista);
        super.hp = 5;
        super.maxHp = super.hp;
        super.vahinko = 2;
        super.nopeus = 4;
        super.tekeeVahinkoa = true;
        super.tiedostonNimi = "tiedostot/kuvat/npc/pahavihu.gif";
        super.tekstuuri = vakioTekstuuri;
        super.kilpiTehoaa = true;
        super.sijX = sijX;
        super.sijY = sijY;
        super.hitbox.setLocation(sijX * 64, sijY * 64);
        super.nimi = "Pahavihu";
        super.tehoavatAseet.add("Pesäpallomaila");
        super.tekstuuriObjekti = new KuvaObjekti(super.tekstuuri);
        super.asetaTiedot();
    }

    @Override
    public void kukista(String kukistusTapa) {
        switch (kukistusTapa) {
            case "Pesäpallomaila" -> {
                this.tekstuuri = lyötyTekstuuri;
            }
        }
        super.kukista(kukistusTapa);
    }

    @Override
    public String annaNimiSijamuodossa(String sijamuoto) {
        switch (sijamuoto) {
            case "nominatiivi":  return "Paha vihu";
            case "genetiivi":    return "Pahan vihun";
            case "esiivi":       return "Pahana vihuna";
            case "partitiivi":   return "Pahaa vihua";
            case "translatiivi": return "Pahaksi vihuksi";
            case "inessiivi":    return "Pahassa vihussa";
            case "elatiivi":     return "Pahasta vihusta";
            case "illatiivi":    return "Pahaan vihuun";
            case "adessiivi":    return "Pahalla vihulla";
            case "ablatiivi":    return "Pahalta vihulta";
            case "allatiivi":    return "Pahalle vihulle";
            default:             return "Paha vihu";
        }
    }
}
