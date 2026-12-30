package com.mysticscrolls.network;

import com.mysticscrolls.power.infection.PossessionMovement;

import io.netty.buffer.ByteBuf;

import net.minecraft.entity.player.EntityPlayerMP;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPossessInput implements IMessage {

    public float forward;
    public float strafe;
    public boolean jump;
    public boolean sneak;
    public float yaw;
    public float pitch;

    public PacketPossessInput() {}

    public PacketPossessInput(float forward, float strafe, boolean jump, boolean sneak, float yaw, float pitch) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.sneak = sneak;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        forward = buf.readFloat();
        strafe = buf.readFloat();
        jump = buf.readBoolean();
        sneak = buf.readBoolean();
        yaw = buf.readFloat();
        pitch = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(forward);
        buf.writeFloat(strafe);
        buf.writeBoolean(jump);
        buf.writeBoolean(sneak);
        buf.writeFloat(yaw);
        buf.writeFloat(pitch);
    }

    public static class Handler implements IMessageHandler<PacketPossessInput, IMessage> {
        @Override
        public IMessage onMessage(final PacketPossessInput msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> PossessionMovement.apply(player, msg));
            return null;
        }
    }
}
