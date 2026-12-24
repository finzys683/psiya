
package com.supernatural.registry;

import com.supernatural.SupernaturalMod;
import com.supernatural.items.GhostSummonEggItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = SupernaturalMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public class ModItems {

    public static Item GHOST_SUMMON_EGG;

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {

        GHOST_SUMMON_EGG = new GhostSummonEggItem(
                new Item.Properties()
                        .group(ItemGroup.MISC)
                        .maxStackSize(16)
        );

        GHOST_SUMMON_EGG.setRegistryName(
                new ResourceLocation(
                        SupernaturalMod.MOD_ID,
                        "ghost_summon_egg"
                )
        );

        event.getRegistry().register(GHOST_SUMMON_EGG);
    }
}
