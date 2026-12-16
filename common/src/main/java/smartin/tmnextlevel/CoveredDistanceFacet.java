package smartin.tmnextlevel;

import com.mojang.serialization.Codec;
import com.redpxnda.nucleus.codec.auto.AutoCodec;

public class CoveredDistanceFacet {
    public static final Codec<CoveredDistanceFacet> CODEC = AutoCodec.of(CoveredDistanceFacet.class).codec();
    public float swim;
    public float walkUnderwater;
    public float walkOnWater;
    public float climb;
    public float sprint;
    public float crouch;
    public float walk;
    public float elytra;
    public float fly;
}
