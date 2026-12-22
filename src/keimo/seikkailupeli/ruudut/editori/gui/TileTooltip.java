package keimo.seikkailupeli.ruudut.editori.gui;

import keimo.keimoengine.fontit.Väri;
import keimo.keimoengine.grafiikat.guikomponentit.TekstiKomponentti;
import keimo.keimoengine.grafiikat.guikomponentit.TooltipTeksti;
import keimo.keimoengine.grafiikat.shaderit.Shader;
import keimo.keimoengine.ikkuna.Ikkuna;

public class TileTooltip extends TooltipTeksti {
    private Ikkuna window1;
    private Väri väri;

    public TileTooltip(String teksti) {
        super(teksti);
        this.scaleX = 0.1f;
        this.scaleY = 0.05f;
        this.tooltipTekstiLabel = new TekstiKomponentti(this.scaleX, this.scaleY, this.offsetX, this.offsetY);
    }

    @Override
    public void päivitäSijainti(int hiiriX, int hiiriY) {
        if (window1 != null) {
            if (window1.getWidth() > 0 && window1.getHeight() > 0) {
                float offsetX = (hiiriX - (window1.getWidth()/2f))/(window1.getWidth()/2f) + 0.15f;
                float offsetY = -(hiiriY - (window1.getHeight()/2f))/(window1.getHeight()/2f) - 0.10f;
                if (offsetX > 0.95) offsetX = 0.95f;
                if (offsetY < -0.95) offsetY = -0.95f;
                tooltipTekstiLabel.muutaKokoa(this.scaleX, this.scaleY, offsetX, offsetY);
            }
        }
    }
    
    @Override
    public void renderöi(Shader shader, Ikkuna window) {
        window1 = window;
        this.tooltipTekstiLabel.renderöiTeksti(teksti, window, teksti.length(), 1, väri);
        shader.bind();
    }

    public void päivitäVäri(Väri väri) {
        this.väri = väri;
    }
}
