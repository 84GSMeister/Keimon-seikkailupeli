package keimo.seikkailupeli.objektit.kenttäkohteet.kerättävä;

import keimo.seikkailupeli.assets.KuvaObjekti;
import keimo.seikkailupeli.objektit.kenttäkohteet.KenttäKohde;

public abstract class Kerättävä extends KenttäKohde {

    private int keräysAnimaatioAika = 0;
    protected KuvaObjekti keräysEfekti;

    public Kerättävä(int sijX, int sijY) {
        super(sijX, sijY, null);
    }
    
    public int annaKeräysAnimaatioAika() {
        return keräysAnimaatioAika;
    }

    public KuvaObjekti annaKeräysEfektiKuvaObjekti() {
        return keräysEfekti;
    }

    public void vähennäKeräysAnimaatioAikaa() {
        this.keräysAnimaatioAika--;
    }
    
    public void kerää() {
        keräysAnimaatioAika = 80;
    }
}
