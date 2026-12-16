package smartin.tmnextlevel.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import smartin.tmnextlevel.XpGainManager;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    @Inject(
            method = "Lnet/minecraft/server/level/ServerPlayer;checkMovementStatistics(DDD)V",
            at = @At("HEAD"),
            cancellable = true
    )
    public void tm_next_level$update_message(double d, double e, double f, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        XpGainManager.checkMovementStatistics(player, d, e, f);
    }
}
