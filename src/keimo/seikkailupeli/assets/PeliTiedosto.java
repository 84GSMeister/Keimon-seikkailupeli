package keimo.seikkailupeli.assets;

import keimo.seikkailupeli.Peli;
import keimo.seikkailupeli.assets.dialogi.VuoropuheDialogiPätkä;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.assets.tarina.TarinaPätkä;

import java.util.HashMap;

public class PeliTiedosto {
    
    protected HashMap<Integer, Huone> huoneKartta = new HashMap<Integer, Huone>();
    protected HashMap<Integer, TarinaPätkä> tarinaKartta = new HashMap<>();
    protected HashMap<Integer, VuoropuheDialogiPätkä> vuoropuheDialogiKartta = new HashMap<>();

    public PeliTiedosto(HashMap<Integer, Huone> huoneKartta, HashMap<Integer, TarinaPätkä> tarinaKartta, HashMap<Integer, VuoropuheDialogiPätkä> vuoropuheDialogiKartta) {
        this.huoneKartta = huoneKartta;
        this.tarinaKartta = tarinaKartta;
        this.vuoropuheDialogiKartta = vuoropuheDialogiKartta;
    }

    public HashMap<Integer, Huone> annaHuoneKartta() {
        return huoneKartta;
    }

    public HashMap<Integer, TarinaPätkä> annaTarinaKartta() {
        return tarinaKartta;
    }

    public HashMap<Integer, VuoropuheDialogiPätkä> annaDialogiKartta() {
        return vuoropuheDialogiKartta;
    }

    public VuoropuheDialogiPätkä etsiDialogi(String dialoginTunniste) {
        for (VuoropuheDialogiPätkä vdp : Peli.peliTiedosto.annaDialogiKartta().values()) {
            if (dialoginTunniste.equals(vdp.annaTunniste())) {
                return vdp;
            }
        }
        return null;
    }

    public int haeDialogiId(String dialoginTunniste) {
        int dialogiId = -1;
        for (VuoropuheDialogiPätkä vdp : Peli.peliTiedosto.annaDialogiKartta().values()) {
            if (dialoginTunniste.equals(vdp.annaTunniste())) {
                dialogiId = vdp.annaId();
                break;
            }
        }
        return dialogiId;
    }

    public TarinaPätkä etsiTarina(String tarinanTunniste) {
        for (TarinaPätkä tp : Peli.peliTiedosto.annaTarinaKartta().values()) {
            if (tarinanTunniste.equals(tp.annaNimi())) {
                return tp;
            }
        }
        return null;
    }

    public int haeTarinaId(String tarinanTunniste) {
        int tarinaId = -1;
        for (TarinaPätkä tp : Peli.peliTiedosto.annaTarinaKartta().values()) {
            if (tarinanTunniste.equals(tp.annaNimi())) {
                tarinaId = tp.annaId();
                break;
            }
        }
        return tarinaId;
    }
}
