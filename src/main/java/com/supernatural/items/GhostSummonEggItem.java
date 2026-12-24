
package com.supernatural.items;

import com.supernatural.registry.ModEntities;

import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import com.supernatural.entities.GhostEntity;

public class GhostSummonEggItem extends Item {

    public GhostSummonEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType onItemUse(ItemUseContext context) {

        World world = context.getWorld();

        if (!world.isRemote) {

            BlockPos pos = context.getPos().offset(context.getFace());

            GhostEntity ghost = ModEntities.GHOST.create(world);

            if (ghost != null) {

                ghost.setPosition(
                        pos.getX() + 0.5D,
                        pos.getY(),
                        pos.getZ() + 0.5D
                );

                world.addEntity(ghost);

                if (context.getPlayer() != null &&
                    !context.getPlayer().abilities.isCreativeMode) {

                    context.getItem().shrink(1);
                }
            }
        }

        return ActionResultType.SUCCESS;
    }
}
