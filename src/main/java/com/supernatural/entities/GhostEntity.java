
package com.supernatural.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GhostEntity extends MobEntity {

    private static final DataParameter<Integer> GHOST_VARIANT =
            EntityDataManager.createKey(
                    GhostEntity.class,
                    DataSerializers.VARINT
            );

    private int attackCooldown = 0;
    private int banishCooldown = 0;
    private int banishTimer = 0;

    public GhostEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);

        this.noClip = true;
        this.setNoGravity(true);

        // Выбираем разновидность один раз при создании.
        if (!world.isRemote) {
            chooseRandomVariant();
        }
    }

    @Override
    protected void registerData() {
        super.registerData();
        this.dataManager.register(GHOST_VARIANT, 0);
    }

    private void chooseRandomVariant() {
        if (this.world.isRemote) {
            return;
        }

        // 0–29: женщина (30%)
        // 30–49: девочка (20%)
        // 50–69: мальчик (20%)
        // 70–89: неопознанный ребёнок (20%)
        // 90–99: искажённый мужчина (10%)

        int roll = this.world.rand.nextInt(100);

        GhostVariant variant;

        if (roll < 30) {
            variant = GhostVariant.WOMAN;
        } else if (roll < 50) {
            variant = GhostVariant.LITTLE_GIRL;
        } else if (roll < 70) {
            variant = GhostVariant.LITTLE_BOY;
        } else if (roll < 90) {
            variant = GhostVariant.UNKNOWN_CHILD;
        } else {
            variant = GhostVariant.DISTORTED_MAN;
        }

        this.dataManager.set(GHOST_VARIANT, variant.ordinal());

        applyVariantAttributes();
        this.setHealth((float) variant.getHealth());
    }

    public GhostVariant getVariant() {
        int index = this.dataManager.get(GHOST_VARIANT);
        GhostVariant[] variants = GhostVariant.values();

        if (index < 0 || index >= variants.length) {
            return GhostVariant.WOMAN;
        }

        return variants[index];
    }

    public void setVariant(GhostVariant variant) {
        if (variant == null) {
            return;
        }

        this.dataManager.set(GHOST_VARIANT, variant.ordinal());

        applyVariantAttributes();

        this.setHealth(Math.min(
                this.getHealth(),
                (float) variant.getHealth()
        ));
    }

    private void applyVariantAttributes() {
        GhostVariant variant = getVariant();

        if (this.getAttribute(SharedMonsterAttributes.MAX_HEALTH) != null) {
            this.getAttribute(SharedMonsterAttributes.MAX_HEALTH)
                    .setBaseValue(variant.getHealth());
        }

        if (this.getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED)
                    .setBaseValue(variant.getSpeed());
        }
    }

    public float getAttackDamage() {
        return getVariant().getDamage();
    }

    @Override
    protected void registerAttributes() {
        super.registerAttributes();

        this.getAttribute(SharedMonsterAttributes.MAX_HEALTH)
                .setBaseValue(20.0D);

        this.getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED)
                .setBaseValue(0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(
                1,
                new LookAtGoal(this, PlayerEntity.class, 16.0F)
        );
    }

    @Override
    public void writeAdditional(CompoundNBT compound) {
        super.writeAdditional(compound);

        compound.putString("GhostVariant", getVariant().name());
    }

    @Override
    public void readAdditional(CompoundNBT compound) {
        super.readAdditional(compound);

        if (compound.contains("GhostVariant")) {
            try {
                setVariant(GhostVariant.valueOf(
                        compound.getString("GhostVariant")
                ));
            } catch (IllegalArgumentException exception) {
                setVariant(GhostVariant.WOMAN);
            }
        } else {
            setVariant(GhostVariant.WOMAN);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {

        if (this.world.isRemote) {
            return false;
        }

        if (source.getTrueSource() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) source.getTrueSource();

            ItemStack heldItem = player.getHeldItemMainhand();

            boolean ironWeapon =
                    heldItem.getItem() == Items.IRON_SWORD ||
                    heldItem.getItem() == Items.IRON_AXE;

            if (ironWeapon && banishCooldown <= 0 && banishTimer <= 0) {
                banishTimer = 100;
                banishCooldown = 200;

                this.setInvisible(true);
                this.setMotion(0.0D, 0.0D, 0.0D);
            }
        }

        return false;
    }

    @Override
    public void livingTick() {
        super.livingTick();

        this.noClip = true;
        this.setNoGravity(true);

        if (attackCooldown > 0) {
            attackCooldown--;
        }

        if (banishCooldown > 0) {
            banishCooldown--;
        }

        if (banishTimer > 0) {
            banishTimer--;

            this.setInvisible(true);
            this.setMotion(0.0D, 0.0D, 0.0D);

            if (banishTimer <= 0) {
                this.setInvisible(false);
            }

            return;
        }

        if (!this.world.isRemote) {
            PlayerEntity player = this.world.getClosestPlayer(this, 12.0D);

            if (player != null) {
                Vec3d ghostPos = this.getPositionVec();
                Vec3d playerPos = player.getPositionVec();

                double dx = playerPos.x - ghostPos.x;
                double dy = playerPos.y + 1.0D - ghostPos.y;
                double dz = playerPos.z - ghostPos.z;

                double distance = Math.sqrt(
                        dx * dx + dy * dy + dz * dz
                );

                if (distance > 2.0D) {
                    this.setMotion(new Vec3d(
                            dx / distance * 0.08D,
                            dy / distance * 0.08D,
                            dz / distance * 0.08D
                    ));
                } else {
                    this.setMotion(new Vec3d(0.0D, 0.0D, 0.0D));

                    if (distance < 1.5D && attackCooldown <= 0) {
                        player.attackEntityFrom(
                                DamageSource.causeMobDamage(this),
                                getAttackDamage()
                        );

                        attackCooldown = 20;
                    }
                }
            }
        }
    }

    @Override
    public boolean canDespawn(double distanceToClosestPlayer) {
        return false;
    }
}
