
package com.supernatural.registry;

import com.supernatural.SupernaturalMod;
import com.supernatural.entities.GhostEntity;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = SupernaturalMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public class ModEntities {

    public static EntityType<GhostEntity> GHOST;

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityType<?>> event) {

        GHOST = EntityType.Builder
                .<GhostEntity>create(GhostEntity::new, EntityClassification.MONSTER)
                .size(0.6F, 1.8F)
                .build(SupernaturalMod.MOD_ID + ":ghost");

        GHOST.setRegistryName(SupernaturalMod.MOD_ID, "ghost");

        event.getRegistry().register(GHOST);
    }
}
