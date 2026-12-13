package com.dikiytechies.ripples_kq;

import com.dikiytechies.ripples_kq.config.AddonConfig;
import com.dikiytechies.ripples_kq.init.AddonDataAttachmentTypes;
import com.dikiytechies.ripples_kq.init.AddonEntityDataSerializers;
import com.dikiytechies.ripples_kq.init.power.AddonStandAbilities;
import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.init.power.AddonStands;
import com.github.standobyte.jojo.config.ModConfigInterface;
import com.github.standobyte.jojo.config.core.RegisterRotpConfigEvent;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

import java.util.UUID;

@Mod(RipplesAddon.MOD_ID)
public class RipplesAddon {
    public static final String MOD_ID = "ripples_kq";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final UUID DEFAULT_UUID = UUID.fromString("55579ffa-a908-43c9-89e5-d6bbc4d2b472");

    public RipplesAddon(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.register(this);

        // vanilla
        AddonDataAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
        AddonEntityDataSerializers.SERIALIZERS.register(modEventBus);
        // stands
        AddonStandAbilities.ABILITIES.register(modEventBus);
        AddonStands.STANDS.register(modEventBus);
        AddonStandEffects.STAND_EFFECTS.register(modEventBus);
    }

    public static ModConfigInterface<AddonConfig.Client, AddonConfig.ClientBroadcast, AddonConfig.Common> config;

    @SubscribeEvent
    private void registerConfig(RegisterRotpConfigEvent event) {
        // not needed
//        switch (event.environment) {
//            case CLIENT -> {
//                config = event.registerConfig(AddonConfig.ID,
//                        AddonConfig.Client::new,
//                        AddonConfig.ClientBroadcast::new,
//                        AddonConfig.Common::new);
//            }
//            case DEDICATED_SERVER -> {
//                config = event.registerConfig(AddonConfig.ID,
//                        null,
//                        AddonConfig.ClientBroadcast::new,
//                        AddonConfig.Common::new);
//            }
//        }

        AddonStands.addStandConfigs(event);
    }

    @SubscribeEvent
    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        AddonPackets.register(event);
    }

    public static ResourceLocation resLoc(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }
}
