package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(EnumConnectionState.class)
public interface EnumConnectionStateAccessor {
    @Invoker("registerPacket")
    EnumConnectionState invokeRegisterPacket(EnumPacketDirection direction, Class<? extends Packet<? extends INetHandler>> packetClass);

    @Accessor("STATES_BY_CLASS")
    static Map<Class<? extends Packet<?>>, EnumConnectionState> getStatesByClass() {
        throw new AssertionError();
    }
}