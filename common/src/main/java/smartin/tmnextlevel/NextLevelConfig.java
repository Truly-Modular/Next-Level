package smartin.tmnextlevel;

import com.redpxnda.nucleus.codec.auto.AutoCodec;
import com.redpxnda.nucleus.codec.auto.ConfigAutoCodec;
import com.redpxnda.nucleus.util.Color;
import com.redpxnda.nucleus.util.Comment;

@ConfigAutoCodec.ConfigClassMarker
public class NextLevelConfig {

    @AutoCodec.Name("level_to_xp")
    public String levelToXp = "(x+3)^1.5+150";

    @AutoCodec.Name("raw_damage_dealt_to_xp_ratio")
    public float rawDamageRatio = 1;

    @AutoCodec.Name("raw_damage_recieved_to_xp_ratio")
    public float rawDamageRatioArmor = 0.3f;

    @AutoCodec.Name("mine_block_xp_bonus")
    public float mineBlockXpBonus = 1;

    @AutoCodec.Name("movement_xp_gain")
    public MovementXP movementXP = new MovementXP();

    @AutoCodec.Name("durability_xp_ratio")
    public float durabilityXpRatio = 1.0f;

    @ConfigAutoCodec.ConfigClassMarker
    @Comment("""
            amount of blocks until 1xp is gained for each worn armor piece.
            """)
    public static class MovementXP {

        @AutoCodec.Name("swim")
        public int swim = 100;

        @AutoCodec.Name("walk_underwater")
        public int walkUnderwater = 100;

        @AutoCodec.Name("walk_on_water")
        public int walkOnWater = 100;

        @AutoCodec.Name("climb")
        public int climb = 50;

        @AutoCodec.Name("sprint")
        public int sprint = 130;

        @AutoCodec.Name("crouch")
        public int crouch = 70;

        @AutoCodec.Name("walk")
        public int walk = 100;

        @AutoCodec.Name("elytra")
        public int elytra = 1000;

        @AutoCodec.Name("fly")
        public int fly = 200;
    }
}
