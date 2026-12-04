package dev.kusyaka.elections_mod.registry;

import dev.kusyaka.elections_mod.ElectionsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ElectionsMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ELECTIONS = TABS.register("elections",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.elections_mod.main"))
                    .icon(() -> new ItemStack(ModItems.VOTING_BOOTH.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.VOTING_BOOTH.get());
                        output.accept(ModItems.VOTING_BALLOT.get());
                        output.accept(ModItems.TIME_CONTROLLER.get());
                        output.accept(ModItems.RATING.get());
                        output.accept(ModItems.PARTIES.get());
                        output.accept(ModItems.ELECTIONS.get());
                        output.accept(ModItems.NEWS.get());
                        output.accept(ModItems.PUBLICITY.get());
                        output.accept(ModItems.NEW_LIFE.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
