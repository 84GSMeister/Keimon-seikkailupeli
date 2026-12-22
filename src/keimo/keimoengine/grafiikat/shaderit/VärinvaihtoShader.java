package keimo.keimoengine.grafiikat.shaderit;

public class VärinvaihtoShader extends Shader {

    public VärinvaihtoShader(int tyyppi) {
        super("värinvaihto");
        if (tyyppi == 0) super.loopNopeus = 0.02f;
        else if (tyyppi == 1) super.loopNopeus = 0.25f;
    }
}
