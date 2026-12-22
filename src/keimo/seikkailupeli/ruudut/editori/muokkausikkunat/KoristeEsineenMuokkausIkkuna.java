package keimo.seikkailupeli.ruudut.editori.muokkausikkunat;

import keimo.keimoengine.ikkuna.DialogiIkkunat;
import keimo.seikkailupeli.assets.dialogi.VuoropuheDialogiPätkä;
import keimo.seikkailupeli.objektit.kenttäkohteet.VisuaalinenObjekti;
import keimo.seikkailupeli.ruudut.editori.dialogieditori.DialogiEditoriRuutu;

import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Choice;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Checkbox;

public class KoristeEsineenMuokkausIkkuna {

    private static Frame ikkuna;
    private static Checkbox katsottavaCheckbox;
    private static Choice dialogiValinta;

    public static void luoIkkuna(VisuaalinenObjekti obj) {
        boolean avaaIkkuna = true;
        if (obj.onkoEste()) {
            String viesti = "Huom! Objekti on este-tyyppinen (tiedostonimessä \"_e\"). Este-objektien kohdalle ei voi kävellä, joten katsomisdialogin määrittäminen niille on turhaa. Haluatko kuitenkin avata muokkausvalikon?";
            avaaIkkuna = DialogiIkkunat.viestiIkkuna("Valittu objekti on este", viesti, "yesno", "warning", false);
        }
        if (avaaIkkuna) {
            if (ikkuna == null || (ikkuna != null && !ikkuna.isVisible())) {
                ikkuna = new Frame();

                Label huomLabel = new Label("Väliaikainen koriste-esineen muokkausikkuna");
                huomLabel.setForeground(Color.red);

                Panel yläPaneeli = new Panel();
                yläPaneeli.add(huomLabel);

                Label katsottavaLabel = new Label("Katsottava");
                Label dialogiValintaLabel = new Label("Katsomisdialogi");
                
                Panel lomakeVasenPaneeli = new Panel();
                lomakeVasenPaneeli.setLayout(new GridLayout(2, 1));
                lomakeVasenPaneeli.add(katsottavaLabel);
                lomakeVasenPaneeli.add(dialogiValintaLabel);

                katsottavaCheckbox = new Checkbox();
                katsottavaCheckbox.setState(obj.onkoKatsottava());
                katsottavaCheckbox.addItemListener(e -> {
                    dialogiValinta.setEnabled(katsottavaCheckbox.getState());
                });
                dialogiValinta = new Choice();
                for (int i = 0; i < DialogiEditoriRuutu.editorinDialogiKartta.size(); i++) {
                    if (DialogiEditoriRuutu.editorinDialogiKartta.get(i) != null) {
                        VuoropuheDialogiPätkä vdp = DialogiEditoriRuutu.editorinDialogiKartta.get(i);
                        dialogiValinta.add("" + vdp.annaId() + ": " + vdp.annaTunniste());
                    }
                }
                for (VuoropuheDialogiPätkä vdp : DialogiEditoriRuutu.editorinDialogiKartta.values()) {
                    if (vdp.annaTunniste().equals(obj.annaKatsomisDialogi())) {
                        dialogiValinta.select(vdp.annaId() + ": " + obj.annaKatsomisDialogi());
                        break;
                    }
                }
                dialogiValinta.setPreferredSize(new Dimension(200, 50));

                Panel lomakeOikeaPaneeli = new Panel();
                lomakeOikeaPaneeli.setLayout(new GridLayout(2, 1));
                lomakeOikeaPaneeli.add(katsottavaCheckbox);
                lomakeOikeaPaneeli.add(dialogiValinta);

                Button okNappi = new Button("OK");
                okNappi.addActionListener(e -> {
                    tallennaMuutokset(obj);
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

                System.out.println("" + obj.annaSijX() + ", " + obj.annaSijY());
                System.out.println("katsottava: " + obj.onkoKatsottava());
                System.out.println("dialogi: " + obj.annaKatsomisDialogi());
            }
        }
    }

    private static void tallennaMuutokset(VisuaalinenObjekti obj) {
        try {
            boolean katsottava = katsottavaCheckbox.getState();
            System.out.println("katsottava valittu: " + katsottava);
            String dialogi = null;
            if (katsottava) {
                String valikkoTeksti = dialogiValinta.getSelectedItem();
                dialogi = valikkoTeksti.substring(valikkoTeksti.indexOf(": ") +2, valikkoTeksti.length());
                System.out.println("Dialogi valittu: " + dialogi);
            }
            obj.asetaKatsomisDialogi(dialogi);
            obj.päivitäLisäOminaisuudet();
            if (ikkuna != null) ikkuna.dispose();
        }
        catch (Exception e) {
            e.printStackTrace();
            DialogiIkkunat.viestiIkkuna("Virhe objektin asetusten tallentamisessa", "Koriste-esineen asetuksia ei voitu tallentaa. Tarkista syötearvot.", "ok", "error", false);
        }
    }
}
