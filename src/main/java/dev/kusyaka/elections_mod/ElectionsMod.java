package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.client.ClientEvents;
import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.registry.ModBlocks;
import dev.kusyaka.elections_mod.registry.ModCreativeTabs;
import dev.kusyaka.elections_mod.registry.ModItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ElectionsMod.MOD_ID)
public class ElectionsMod {
    public static final String MOD_ID = "elections_mod";

    public ElectionsMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(new ClientEvents()));
    }

}
