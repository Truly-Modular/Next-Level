package smartin.tmnextlevel;

import com.redpxnda.nucleus.facet.entity.SimpleEntityFacet;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import smartin.miapi.entity.EntityHelper;
import smartin.miapi.events.MiapiEvents;
import smartin.miapi.item.modular.ModularItem;
import smartin.tmnextlevel.mixin.ServerPlayerAccessor;

import java.util.function.Consumer;

public class XpGainManager {

    public static void checkMovementStatistics(ServerPlayer player, double d, double e, double f) {
        if (player.isPassenger() || ServerPlayerAccessor.callNextLevelDidNotMove(d, e, f)) {
            return;
        }

        SimpleEntityFacet<CoveredDistanceFacet> facet = Tmnextlevel.FACET.get(player);
        NextLevelConfig config = Tmnextlevel.CONFIG;

        if (facet == null) return;

        CoveredDistanceFacet distance = facet.get();

        if (player.isSwimming()) {
            distance.swim += (float) Math.sqrt(d * d + e * e + f * f) * 100.0f;
            checkDistance(player, distance.swim, config.movementXP.swim, value -> distance.swim = value);

        } else if (player.isEyeInFluid(FluidTags.WATER)) {
            distance.walkUnderwater += (float) Math.sqrt(d * d + e * e + f * f) * 100.0f;
            checkDistance(player, distance.walkUnderwater, config.movementXP.walkUnderwater, value -> distance.walkUnderwater = value);

        } else if (player.isInWater()) {
            distance.walkOnWater += (float) Math.sqrt(d * d + f * f) * 100.0f;
            checkDistance(player, distance.walkOnWater, config.movementXP.walkOnWater, value -> distance.walkOnWater = value);

        } else if (player.onClimbable()) {
            if (e > 0.0F) {
                distance.climb += (float) e * 100.0f;
                checkDistance(player, distance.climb, config.movementXP.climb, value -> distance.climb = value);
            }

        } else if (player.onGround()) {
            float moved = (float) Math.sqrt(d * d + f * f) * 100.0f;

            if (player.isSprinting()) {
                distance.sprint += moved;
                checkDistance(player, distance.sprint, config.movementXP.sprint, value -> distance.sprint = value);

            } else if (player.isCrouching()) {
                distance.crouch += moved;
                checkDistance(player, distance.crouch, config.movementXP.crouch, value -> distance.crouch = value);

            } else {
                distance.walk += moved;
                checkDistance(player, distance.walk, config.movementXP.walk, value -> distance.walk = value);
            }

        } else if (player.isFallFlying()) {
            distance.elytra += (float) Math.sqrt(d * d + e * e + f * f) * 100.0f;
            checkDistance(player, distance.elytra, config.movementXP.elytra, value -> distance.elytra = value);

        } else {
            distance.fly += (float) Math.sqrt(d * d + f * f) * 100.0f;
            checkDistance(player, distance.fly, config.movementXP.fly, value -> distance.fly = value);
        }
    }

    private static void checkDistance(ServerPlayer player, float coveredDistance, int blocksPerXp, Consumer<Float> reset) {
        float requiredDistance = blocksPerXp * 100.0F;

        if (blocksPerXp > 0 && coveredDistance >= requiredDistance) {
            reset.accept(0.0F);
            awardXp(player);
        }
    }

    private static void awardXp(ServerPlayer player) {
        EntityHelper.getEquipedNonHandItems(player).forEach(item -> {
            if (canReceiveXp(item)) {
                addXp(item, 1);
            }
        });
    }

    public static void setupXPGain() {
        MiapiEvents.LIVING_HURT_AFTER.register(new MiapiEvents.LivingHurt() {
            @Override public EventResult hurt(MiapiEvents.LivingHurtEvent event) {
                event.getMainCausingStacks().forEach(stack -> {
                    if (canReceiveXp(stack)) {
                        addXp(stack, Math.ceil(event.amount * Tmnextlevel.CONFIG.rawDamageRatio));
                    }
                });
                event.defender.getArmorAndBodyArmorSlots().forEach(armor -> {
                    if (canReceiveXp(armor)) {
                        addXp(armor, (event.amount * Tmnextlevel.CONFIG.rawDamageRatioArmor));
                    }
                });
                return EventResult.pass();
            }
        });

        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (!level.isClientSide()) {
                ItemStack miningItem = player.getMainHandItem();
                if (canReceiveXp(miningItem)) {
                    addXp(miningItem, Math.round(Tmnextlevel.CONFIG.mineBlockXpBonus));
                }
            }
            return EventResult.pass();
        });
        MiapiEvents.MODULAR_ITEM_DAMAGE.register(
                (damage, itemStack, level) ->
                        addXp(itemStack, damage * Tmnextlevel.CONFIG.durabilityXpRatio));
    }

    public static void addXp(ItemStack stack, double xp) {
        stack.update(Upgrade.XP_COMPONENT, 0.0, (old) -> old + xp);
    }

    public static boolean canReceiveXp(ItemStack miningItem) {
        return ModularItem.isModularItem(miningItem) && miningItem.isDamageableItem();
    }
}