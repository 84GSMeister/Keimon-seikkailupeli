package keimo.seikkailupeli.ruudut.editori.muokkausikkunat;

import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.seikkailupeli.assets.huone.Huone;
import keimo.seikkailupeli.objektit.Suunnallinen;
import keimo.seikkailupeli.objektit.Suunnallinen.Suunta;
import keimo.seikkailupeli.objektit.kenttäkohteet.warp.Warp;
import keimo.seikkailupeli.ruudut.editori.EditoriRuutu;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Choice;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

public class WarpMuokkausIkkuna {
    
    private static Frame ikkuna;
    private static Choice kohdehuoneValinta;
    private static TextField kohdeXTeksti;
    private static TextField kohdeYTeksti;
    private static Choice suuntaValinta;

    public static void luoIkkuna(Warp warp) {
        if (ikkuna == null || (ikkuna != null && !ikkuna.isVisible())) {
            ikkuna = new Frame();

            Label huomLabel = new Label("Väliaikainen warp-muokkausikkuna");
            huomLabel.setForeground(Color.red);

            Panel yläPaneeli = new Panel();
            yläPaneeli.add(huomLabel);

            Label kohdehuoneLabel = new Label("Kohdehuone");
            Label kohdeXLabel = new Label("Kohteen X-ruutu");
            Label kohdeYLabel = new Label("Kohteen Y-ruutu");
            Label suuntaLabel = new Label("Suunta");
            
            Panel lomakeVasenPaneeli = new Panel();
            lomakeVasenPaneeli.setLayout(new GridLayout(4, 1));
            lomakeVasenPaneeli.add(kohdehuoneLabel);
            lomakeVasenPaneeli.add(kohdeXLabel);
            lomakeVasenPaneeli.add(kohdeYLabel);
            lomakeVasenPaneeli.add(suuntaLabel);

            kohdehuoneValinta = new Choice();
            for (int i = 0; i < EditoriRuutu.editorinHuoneKartta.size(); i++) {
                if (EditoriRuutu.editorinHuoneKartta.get(i) != null) {
                    Huone h = EditoriRuutu.editorinHuoneKartta.get(i);
                    kohdehuoneValinta.add("" + h.annaId() + ": " + h.annaNimi());
                }
            }
            kohdehuoneValinta.select("" + warp.annaKohdeHuone() + ": " + EditoriRuutu.editorinHuoneKartta.get(warp.annaKohdeHuone()).annaNimi());
            kohdehuoneValinta.setPreferredSize(new Dimension(200, 50));
            kohdeXTeksti = new TextField("" + warp.annaKohdeRuutuX());
            kohdeXTeksti.setPreferredSize(new Dimension(200, 50));
            kohdeYTeksti = new TextField("" + warp.annaKohdeRuutuY());
            kohdeYTeksti.setPreferredSize(new Dimension(200, 50));
            suuntaValinta = new Choice();
            suuntaValinta.add("Vasen");
            suuntaValinta.add("Oikea");
            suuntaValinta.add("Alas");
            suuntaValinta.add("Ylös");
            suuntaValinta.select("" + warp.annaSuunta());
            suuntaValinta.setPreferredSize(new Dimension(200, 50));

            Panel lomakeOikeaPaneeli = new Panel();
            lomakeOikeaPaneeli.setLayout(new GridLayout(4, 1));
            lomakeOikeaPaneeli.add(kohdehuoneValinta);
            lomakeOikeaPaneeli.add(kohdeXTeksti);
            lomakeOikeaPaneeli.add(kohdeYTeksti);
            lomakeOikeaPaneeli.add(suuntaValinta);

            Button okNappi = new Button("OK");
            okNappi.addActionListener(e -> {
                tallennaMuutokset(warp);
            });
            Button peruutaNappi = new Button("Peruuta");
            peruutaNappi.addActionListener(e -> {
                ikkuna.dispose();
            });

            Panel nappiPaneeli = new Panel();
            nappiPaneeli.setLayout(new FlowLayout());
            nappiPaneeli.add(okNappi);
            nappiPaneeli.add(peruutaNappi);

            ikkuna.setLayout(new BorderLayout());
            ikkuna.add(yläPaneeli, BorderLayout.NORTH);
            ikkuna.add(lomakeVasenPaneeli, BorderLayout.WEST);
            ikkuna.add(lomakeOikeaPaneeli, BorderLayout.EAST);
            ikkuna.add(nappiPaneeli, BorderLayout.SOUTH);
            ikkuna.addWindowListener(
                new WindowAdapter() {
                    public void windowClosing(WindowEvent e) {
                        ikkuna.dispose();
                    }
                }
            );
            ikkuna.setTitle("Muokkaa objektia");
            ikkuna.setSize(new Dimension(400, 200));
            ikkuna.setLocationRelativeTo(null);
            ikkuna.setResizable(false);
            ikkuna.setAlwaysOnTop(true);
            ikkuna.setVisible(true);
            ikkuna.requestFocus();
        }
    }

    private static void tallennaMuutokset(Warp warp) {
        try {
            String huoneIdString = kohdehuoneValinta.getSelectedItem().substring(0, kohdehuoneValinta.getSelectedItem().indexOf(":"));
            int luontiKohdeHuone = Integer.parseInt(huoneIdString);
            int luontiKohdeX = Integer.parseInt(kohdeXTeksti.getText());
            int luontiKohdeY = Integer.parseInt(kohdeYTeksti.getText());
            Suunta suunta = Suunnallinen.haeSuunta(suuntaValinta.getSelectedItem());
            Huone kohdeHuone = EditoriRuutu.editorinHuoneKartta.get(luontiKohdeHuone);
            if (luontiKohdeX >= kohdeHuone.annaKoko()) {
                DialogiIkkunat.viestiIkkuna("Virhe warpin asetusten tallentamisessa", "Kohteen X-ruutu on kohdehuoneen kentän ulkopuolella!", "ok", "error", false);
            }
            else if (luontiKohdeY >= kohdeHuone.annaKoko()) {
                DialogiIkkunat.viestiIkkuna("Virhe warpin asetusten tallentamisessa", "Kohteen Y-ruutu on kohdehuoneen kentän ulkopuolella!", "ok", "error", false);
            }
            else if (luontiKohdeX < 0 || luontiKohdeY < 0) {
                throw new NumberFormatException();
            }
            else {
                warp.asetaKohdeHuone(luontiKohdeHuone);
                warp.asetaKohdeRuudut(luontiKohdeX, luontiKohdeY);
                warp.asetaSuunta(suunta);
                ArrayList<String> lisäOminaisuudet = new ArrayList<>();
                lisäOminaisuudet.add("kohdehuone=" + luontiKohdeHuone);
                lisäOminaisuudet.add("kohderuutuX=" + luontiKohdeX);
                lisäOminaisuudet.add("kohderuutuY=" + luontiKohdeY);
                lisäOminaisuudet.add("suunta=" + suunta);
                warp.päivitäLisäOminaisuudet();
                if (ikkuna != null) ikkuna.dispose();
            }
        }
        catch (NumberFormatException e) {
            e.printStackTrace();
            DialogiIkkunat.viestiIkkuna("Virhe warpin asetusten tallentamisessa", "Warpin asetuksia ei voitu tallentaa. Tarkista, että kohderuudut ovat positiivisia kokonaislukuja.", "ok", "error", false);
        }
        catch (Exception e) {
            e.printStackTrace();
            DialogiIkkunat.viestiIkkuna("Virhe warpin asetusten tallentamisessa", "Warpin asetuksia ei voitu tallentaa. Tarkista syötearvot.", "ok", "error", false);
        }
    }
}
