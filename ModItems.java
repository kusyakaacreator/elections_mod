package dev.kusyaka.elections_mod.registry;

import dev.kusyaka.elections_mod.ElectionsMod;
import dev.kusyaka.elections_mod.item.NewLifeItem;
import dev.kusyaka.elections_mod.item.TimeSpeedControllerItem;
import dev.kusyaka.elections_mod.item.RatingItem;
import dev.kusyaka.elections_mod.item.PartiesItem;
import dev.kusyaka.elections_mod.item.ElectionsItem;
import dev.kusyaka.elections_mod.item.NewsItem;
import dev.kusyaka.elections_mod.item.PublicityItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ElectionsMod.MOD_ID);

    public static final RegistryObject<Item> TIME_CONTROLLER = ITEMS.register("time_controller",
            () -> new TimeSpeedControllerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> VOTING_BALLOT = ITEMS.register("voting_ballot",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NEW_LIFE = ITEMS.register("new_life",
            () -> new NewLifeItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> RATING = ITEMS.register("rating",
            () -> new RatingItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PARTIES = ITEMS.register("parties",
            () -> new PartiesItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ELECTIONS = ITEMS.register("elections",
            () -> new ElectionsItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> NEWS = ITEMS.register("news",
            () -> new NewsItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PUBLICITY = ITEMS.register("publicity",
            () -> new PublicityItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> VOTING_BOOTH = ITEMS.register("voting_booth",
            () -> new BlockItem(ModBlocks.VOTING_BOOTH.get(), new Item.Properties()));

    private ModItems() {}
}
