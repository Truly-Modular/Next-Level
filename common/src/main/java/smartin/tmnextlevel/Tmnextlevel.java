package smartin.tmnextlevel;

import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.parser.ParseException;
import com.mojang.serialization.JsonOps;
import com.redpxnda.nucleus.config.ConfigBuilder;
import com.redpxnda.nucleus.config.ConfigManager;
import com.redpxnda.nucleus.config.ConfigType;
import com.redpxnda.nucleus.facet.FacetKey;
import com.redpxnda.nucleus.facet.entity.SimpleEntityFacet;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import io.netty.handler.codec.DecoderException;
import net.minecraft.resources.ResourceLocation;
import smartin.miapi.Miapi;
import smartin.miapi.datapack.ReloadHandlerBuilder;
import smartin.miapi.item.modular.PropertyResolver;
import smartin.miapi.item.modular.StatResolver;
import smartin.miapi.modules.PropertyHolder;
import smartin.miapi.modules.properties.util.ModuleProperty;
import smartin.miapi.registries.RegistryInventory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public final class Tmnextlevel {
    public static final String MOD_ID = "tmnextlevel";
    public static NextLevelConfig CONFIG = new NextLevelConfig();
    public static FacetKey<SimpleEntityFacet<CoveredDistanceFacet>> FACET = SimpleEntityFacet.createSimple(Miapi.id("",""),CoveredDistanceFacet.CODEC)
            .syncToClientsOnSet(false)
            .build(new CoveredDistanceFacet());

    public static void init() {
        ReloadHandlerBuilder
                .builder("miapi/upgrade")
                .codec(Upgrade.CODEC, ((b, id, upgrade, registryAccess) -> {
                    ResourceLocation shortId = Miapi.id(id.toString()
                            .replaceFirst("miapi/upgrade/", "")
                            .replaceFirst(".json", ""));
                    Upgrade.UPGRADE_MIAPI_REGISTRY.register(shortId, upgrade);
                }))
                .clear(Upgrade.UPGRADE_MIAPI_REGISTRY::clear)
                .syncToClient(true)
                .register();

        RegistryInventory.EDIT_OPTION_MIAPI_REGISTRY.register(Miapi.id("module_upgrades"), new UpgradeEditOption());
        RegistryInventory.MODULE_PROPERTY_MIAPI_REGISTRY.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "runtime_upgrade_transfer_property"), new UpgradeProperty());

        StatResolver.registerResolver("module_upgrade", (data, instance) -> {
            if (instance.data().containsKey(Upgrade.UPGRADE_ID)) {
                ResourceLocation id = Miapi.id(data.replaceFirst("\\.", ":"));

                var levelMap = Upgrade.MODULE_UPGRADE_ID_CODEC.decode(JsonOps.INSTANCE, instance.data().get(Upgrade.UPGRADE_ID)).getOrThrow(
                        (s) -> new DecoderException("Could not decode UpgradeID " + s));
                return levelMap.getFirst().getOrDefault(id, 0);

            }
            return 0;
        });
        RegistryInventory.COMPONENT_TYPE_REGISTRAR.register(Miapi.id("module_upgrade_xp"), () -> Upgrade.XP_COMPONENT);

        LifecycleEvent.SETUP.register(() -> {
            PropertyResolver.register(Miapi.id(MOD_ID, "upgrade"), (moduleInstance, oldMap) -> {
                AtomicReference<Map<ModuleProperty<?>, Object>> map = new AtomicReference<>(new ConcurrentHashMap<>(oldMap));
                var json = moduleInstance.data().get(Upgrade.UPGRADE_ID);

                if (json != null) {
                    Upgrade.MODULE_UPGRADE_ID_CODEC.parse(JsonOps.INSTANCE, json).result().ifPresent(upgrades -> {
                        for (ResourceLocation upgradeId : upgrades.keySet()) {
                            int level = upgrades.get(upgradeId);
                            Upgrade upgrade = Upgrade.UPGRADE_MIAPI_REGISTRY.get(upgradeId);
                            if (upgrade != null) {
                                PropertyHolder selectedHolder = null;
                                int bestLevel = Integer.MIN_VALUE;
                                for (Map.Entry<Integer, PropertyHolder> entry : upgrade.properties().entrySet()) {
                                    int keyLevel = entry.getKey();
                                    if (keyLevel <= level && keyLevel > bestLevel) {
                                        bestLevel = keyLevel;
                                        selectedHolder = entry.getValue();
                                    }
                                }
                                if (selectedHolder != null) {
                                    map.set(selectedHolder.applyHolder(map.get(), Optional.of(upgrade.name())));
                                }
                            }
                        }
                    });
                }
                return map.get();
            }, List.of(Miapi.id("skin")));
        });

        CommandRegistrationEvent.EVENT.register((serverCommandSourceCommandDispatcher, registryAccess, listener) -> {
            XpCommands.register(serverCommandSourceCommandDispatcher);
        });
        ConfigManager.register(
                ConfigBuilder
                        .automatic(NextLevelConfig.class)
                        .automaticScreen()
                        .type(ConfigType.SERVER_CLIENT_SYNCED)
                        .id(ResourceLocation.fromNamespaceAndPath(MOD_ID, "config"))
                        .fileLocation("tm_next_level")
                        .creator(NextLevelConfig::new)
                        .updateListener((s) -> {
                            CONFIG = s;
                            Expression nextExpression = new Expression(s.levelToXp);
                            try {
                                for (int x = 0; x < 100; x++) {
                                    nextExpression.and("x", x).evaluate().getNumberValue().intValue();
                                }
                            } catch (EvaluationException | ParseException e) {
                                Miapi.LOGGER.error("could not parse function for XP", e);
                            }
                            Upgrade.expression = nextExpression;
                        })
                        .build());
        XpGainManager.setupXPGain();
    }

}
