package smartin.tmnextlevel.mixin;

import org.spongepowered.asm.mixin.gen.Invoker;

@org.spongepowered.asm.mixin.Mixin(net.minecraft.server.level.ServerPlayer.class) public interface ServerPlayerAccessor {
    @Invoker("didNotMove")
    static boolean callNextLevelDidNotMove(double d, double e, double f) {throw new UnsupportedOperationException();}
}
