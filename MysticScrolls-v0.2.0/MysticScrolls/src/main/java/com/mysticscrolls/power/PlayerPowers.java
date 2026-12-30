package com.mysticscrolls.power;

import com.mysticscrolls.MysticScrolls;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public final class PlayerPowers {

    private PlayerPowers() {}

    private static NBTTagCompound data(EntityPlayer player) {
        NBTTagCompound root = player.getEntityData();
        if (!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        NBTTagCompound persisted = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!persisted.hasKey(MysticScrolls.MODID, 10)) {
            persisted.setTag(MysticScrolls.MODID, new NBTTagCompound());
        }
        return persisted.getCompoundTag(MysticScrolls.MODID);
    }

    public static Power getActive(EntityPlayer player) {
        return Power.byId(data(player).getInteger("active"));
    }

    public static void setActive(EntityPlayer player, Power power) {
        data(player).setInteger("active", power.getId());
    }

    public static int getUnlocked(EntityPlayer player) {
        return data(player).getInteger("unlocked");
    }

    public static boolean isUnlocked(EntityPlayer player, Power power) {
        return (getUnlocked(player) & power.mask()) != 0;
    }

    public static boolean unlock(EntityPlayer player, Power power) {
        if (isUnlocked(player, power)) return false;
        data(player).setInteger("unlocked", getUnlocked(player) | power.mask());
        return true;
    }

    public static void setTimer(EntityPlayer player, String key, int ticks) {
        long until = ticks <= 0 ? 0L : player.world.getTotalWorldTime() + ticks;
        data(player).setLong(key, until);
    }

    public static int timerLeft(EntityPlayer player, String key) {
        long left = data(player).getLong(key) - player.world.getTotalWorldTime();
        return left > 0L ? (int) left : 0;
    }

    // --- Possession (Infection) ---

    public static int getPossessedMobId(EntityPlayer player) {
        return data(player).getInteger("possessed_mob");
    }

    public static int getCocoonId(EntityPlayer player) {
        return data(player).getInteger("cocoon_id");
    }

    public static void setPossession(EntityPlayer player, int mobId, int cocoonId) {
        NBTTagCompound d = data(player);
        d.setInteger("possessed_mob", mobId);
        d.setInteger("cocoon_id", cocoonId);
    }

        public static void setCocoonPos(EntityPlayer player, double x, double y, double z, int dim) {
        NBTTagCompound d = data(player);
        d.setBoolean("has_cocoon_pos", true);
        d.setDouble("cocoon_x", x);
        d.setDouble("cocoon_y", y);
        d.setDouble("cocoon_z", z);
        d.setInteger("cocoon_dim", dim);
    }

    public static boolean hasCocoonPos(EntityPlayer player) {
        return data(player).getBoolean("has_cocoon_pos");
    }

    public static double getCocoonX(EntityPlayer player) {
        return data(player).getDouble("cocoon_x");
    }

    public static double getCocoonY(EntityPlayer player) {
        return data(player).getDouble("cocoon_y");
    }

    public static double getCocoonZ(EntityPlayer player) {
        return data(player).getDouble("cocoon_z");
    }

    public static int getCocoonDim(EntityPlayer player) {
        return data(player).getInteger("cocoon_dim");
    }

    public static void setSavedFlight(EntityPlayer player, boolean allowFlying, boolean isFlying) {
        NBTTagCompound d = data(player);
        d.setBoolean("orig_allow_fly", allowFlying);
        d.setBoolean("orig_is_fly", isFlying);
    }

    public static boolean getSavedAllowFlying(EntityPlayer player) {
        return data(player).getBoolean("orig_allow_fly");
    }

    public static boolean getSavedIsFlying(EntityPlayer player) {
        return data(player).getBoolean("orig_is_fly");
    }

    public static void clearPossession(EntityPlayer player) {
        NBTTagCompound d = data(player);
        d.setInteger("possessed_mob", -1);
        d.setInteger("cocoon_id", -1);
        d.setBoolean("has_cocoon_pos", false);
        d.setBoolean("orig_allow_fly", false);
        d.setBoolean("orig_is_fly", false);
    }


    public static boolean isPossessing(EntityPlayer player) {
        return getPossessedMobId(player) > 0;
    }

    public static void clearStates(EntityPlayer player) {
        NBTTagCompound d = data(player);
        d.setLong("surcharge", 0L);
        d.setLong("weapons", 0L);
        d.setLong("void_astral", 0L);
        d.setLong("void_walk", 0L);
        clearPossession(player);
    }

    public static void copyFrom(EntityPlayer oldPlayer, EntityPlayer newPlayer) {
        NBTTagCompound oldRoot = oldPlayer.getEntityData();
        if (oldRoot.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            newPlayer.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG,
                    oldRoot.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).copy());
        }
        clearStates(newPlayer);
    }
}
