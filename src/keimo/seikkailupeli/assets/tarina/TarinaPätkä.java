package keimo.seikkailupeli.assets.tarina;

import java.util.Arrays;

public class TarinaPätkä {
    
    private int id;
    private String nimi;
    private int pituus;
    private String[] kuvatiedostot;
    private String[] tekstit;
    private String taustamusa;

    public int annaId() {
        return id;
    }

    public String annaNimi() {
        return nimi;
    }

    public int annaPituus() {
        return pituus;
    }

    public String[] annaKuvatiedostot() {
        return kuvatiedostot;
    }

    public String[] annaTekstit() {
        return tekstit;
    }

    public String annaTaustamusa() {
        return taustamusa;
    }

    public void lisääSivu() {
        pituus++;
        tekstit = Arrays.copyOf(tekstit, pituus);
        tekstit[pituus-1] = "teksti " + (pituus-1);
        kuvatiedostot = Arrays.copyOf(kuvatiedostot, pituus);
        kuvatiedostot[pituus-1] = "";
    }

    public void poistaSivu(int sivunumero) {
        String[] tarinanTekstitAlku = Arrays.copyOfRange(tekstit, 0, sivunumero);
        String[] tarinanTekstitLoppu = Arrays.copyOfRange(tekstit, sivunumero+1, pituus);
        String[] tarinanTekstitUusi = new String[tarinanTekstitAlku.length + tarinanTekstitLoppu.length];
        int i = 0;
        for (String s : tarinanTekstitAlku) {
            tarinanTekstitUusi[i] = s;
            i++;
        }
        for (String s : tarinanTekstitLoppu) {
            tarinanTekstitUusi[i] = s;
            i++;
        }
        tekstit = tarinanTekstitUusi;

        String[] tarinanKuvatAlku = Arrays.copyOfRange(kuvatiedostot, 0, sivunumero);
        String[] tarinanKuvatLoppu = Arrays.copyOfRange(kuvatiedostot, sivunumero+1, pituus);
        String[] tarinanKuvatUusi = new String[tarinanKuvatAlku.length + tarinanKuvatLoppu.length];
        i = 0;
        for (String s : tarinanKuvatAlku) {
            tarinanKuvatUusi[i] = s;
            i++;
        }
        for (String s : tarinanKuvatLoppu) {
            tarinanKuvatUusi[i] = s;
            i++;
        }
        kuvatiedostot = tarinanKuvatUusi;
        pituus--;
    }

    public void päivitäId(int uusiId) {
        this.id = uusiId;
    }

    public TarinaPätkä(int id, String nimi, int pituus, String[] kuvatiedostot, String[] tekstit) {
        this.nimi = nimi;
        this.pituus = pituus;
        this.kuvatiedostot = kuvatiedostot;
        this.tekstit = tekstit;
        this.id = id;
    }
}
