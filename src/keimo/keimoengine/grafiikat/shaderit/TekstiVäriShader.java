package keimo.keimoengine.grafiikat.shaderit;

public class TekstiVäriShader extends Shader {

    public TekstiVäriShader(int tyyppi) {
        super("teksti_värishader");
        super.loopNopeus = 0.02f;
        if (tyyppi == 1) aika += Math.PI/2d;
    }
}
