package com.mysticscrolls.entity;

import java.util.UUID;

import com.mysticscrolls.power.PlayerPowers;
import com.mysticscrolls.power.infection.Possession;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityInfectedCocoon extends Entity {

    private static final DataParameter<Boolean> IS_TEMP =
            EntityDataManager.createKey(EntityInfectedCocoon.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> HOST_ID =
            EntityDataManager.createKey(EntityInfectedCocoon.class, DataSerializers.VARINT);

    private UUID ownerId;
    private int maxLifeTicks = 24; // 1.2s pour le cocon de transformation sur le mob

    public EntityInfectedCocoon(World world) {
        super(world);
        this.setSize(0.9F, 1.9F);
    }

    public EntityInfectedCocoon(World world, EntityPlayer owner, EntityLiving host) {
        this(world, owner, host, false);
    }

    public EntityInfectedCocoon(World world, EntityPlayer owner, EntityLiving host, boolean temporary) {
        this(world);
        this.ownerId = owner.getUniqueID();
        this.dataManager.set(IS_TEMP, temporary);
        this.dataManager.set(HOST_ID, host != null ? host.getEntityId() : -1);
        if (host != null && temporary) {
            this.setSize(Math.max(0.8F, host.width * 1.15F), Math.max(1.2F, host.height * 1.15F));
        }
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(IS_TEMP, false);
        this.dataManager.register(HOST_ID, -1);
    }

    public boolean isTemporary() {
        return this.dataManager.get(IS_TEMP);
    }

    public int getHostId() {
        return this.dataManager.get(HOST_ID);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isTemporary();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.isTemporary()) {
            return false;
        }
        if (!this.world.isRemote && amount > 0.0F) {
            // Si le cocon du joueur est attaque/brise, la possession s'interrompt et le mob meurt
            EntityPlayer owner = (ownerId != null) ? this.world.getPlayerEntityByUUID(ownerId) : null;
            if (owner instanceof EntityPlayerMP && PlayerPowers.isPossessing(owner)) {
                Possession.endPossession((EntityPlayerMP) owner, true);
            } else {
                this.setDead();
            }
            return true;
        }
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // Le cocon de transformation suit le mob et disparait a la fin de l'animation
        if (this.isTemporary()) {
            int hid = this.getHostId();
            if (hid > 0) {
                Entity host = this.world.getEntityByID(hid);
                if (host != null && host.isEntityAlive()) {
                    this.setPosition(host.posX, host.posY, host.posZ);
                    this.rotationYaw = host.rotationYaw;
                }
            }
            if (this.world.isRemote) {
                if (this.ticksExisted % 2 == 0) {
                    this.world.spawnParticle(EnumParticleTypes.SPELL_WITCH,
                            this.posX + (this.rand.nextDouble() - 0.5D) * this.width * 1.1D,
                            this.posY + this.rand.nextDouble() * this.height,
                            this.posZ + (this.rand.nextDouble() - 0.5D) * this.width * 1.1D,
                            0.0D, 0.05D, 0.0D);
                }
                return;
            }
            if (this.ticksExisted >= this.maxLifeTicks) {
                this.setDead();
            }
            return;
        }

        if (this.world.isRemote) {
            if (this.ticksExisted % 4 == 0) {
                this.world.spawnParticle(EnumParticleTypes.SPELL_WITCH,
                        this.posX + (this.rand.nextDouble() - 0.5D) * 0.8D,
                        this.posY + this.rand.nextDouble() * 1.8D,
                        this.posZ + (this.rand.nextDouble() - 0.5D) * 0.8D,
                        0.0D, 0.02D, 0.0D);
            }
            return;
        }
        EntityPlayer owner = (ownerId != null) ? this.world.getPlayerEntityByUUID(ownerId) : null;
        if (owner == null || !owner.isEntityAlive() || !PlayerPowers.isPossessing(owner)) {
            this.setDead();
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasUniqueId("owner")) this.ownerId = compound.getUniqueId("owner");
        if (compound.hasKey("is_temp")) this.dataManager.set(IS_TEMP, compound.getBoolean("is_temp"));
        if (compound.hasKey("host_id")) this.dataManager.set(HOST_ID, compound.getInteger("host_id"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        if (this.ownerId != null) compound.setUniqueId("owner", this.ownerId);
        compound.setBoolean("is_temp", this.isTemporary());
        compound.setInteger("host_id", this.getHostId());
    }
}
