package ua.voidhole;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid=VoidAddon.ID)
public final class Smoking {
    static final int DURATION = 4200; // 3 min 30 s at 20 TPS
    private static final String KEY = "ntmvoid.smokingTicks";
    static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("ntmvoid:smoking");
    static void register() {
        CHANNEL.registerMessage(StateHandler.class, State.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(DiscardHandler.class, Discard.class, 1, Side.SERVER);
    }
    static int remaining(EntityPlayer player) { return player.getEntityData().getInteger(KEY); }
    static void set(EntityPlayerMP player, int ticks) {
        if (ticks == 0) player.getEntityData().removeTag(KEY);
        else player.getEntityData().setInteger(KEY, ticks);
        State message = new State(player);
        CHANNEL.sendTo(message, player);
        CHANNEL.sendToAllTracking(message, player);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) e.player;
        int ticks = remaining(player);
        if (ticks == 1) set(player, 0);
        else if (ticks > 1) player.getEntityData().setInteger(KEY, ticks - 1);
    }
    @SubscribeEvent public static void tracking(StartTracking e) {
        if (e.getEntityPlayer() instanceof EntityPlayerMP && e.getTarget() instanceof EntityPlayer)
            CHANNEL.sendTo(new State((EntityPlayer) e.getTarget()), (EntityPlayerMP) e.getEntityPlayer());
    }
    @SubscribeEvent public static void login(PlayerLoggedInEvent e) { syncSelf(e.player); }
    @SubscribeEvent public static void dimension(PlayerChangedDimensionEvent e) { syncSelf(e.player); }
    private static void syncSelf(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) CHANNEL.sendTo(new State(player), (EntityPlayerMP) player);
    }
    @SubscribeEvent public static void death(LivingDeathEvent e) {
        if (!(e.getEntityLiving() instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) e.getEntityLiving();
        if (remaining(player) > 0) set(player, 0);
    }
    public static final class State implements IMessage {
        UUID id;
        int ticks, dimension;
        public State() {}
        State(EntityPlayer player) { id=player.getUniqueID(); ticks=remaining(player); dimension=player.dimension; }
        public void toBytes(ByteBuf b){ b.writeLong(id.getMostSignificantBits()).writeLong(id.getLeastSignificantBits()).writeInt(ticks).writeInt(dimension); }
        public void fromBytes(ByteBuf b){ id=new UUID(b.readLong(),b.readLong()); ticks=b.readInt(); dimension=b.readInt(); }
    }
    public static final class StateHandler implements IMessageHandler<State,IMessage> {
        public IMessage onMessage(State message,MessageContext ctx){ SmokingClient.receive(message); return null; }
    }
    public static final class Discard implements IMessage {
        public void toBytes(ByteBuf b){}
        public void fromBytes(ByteBuf b){}
    }
    public static final class DiscardHandler implements IMessageHandler<Discard,IMessage> {
        public IMessage onMessage(Discard message,MessageContext ctx){
            EntityPlayerMP player=ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> { if (remaining(player)>0) set(player,0); });
            return null;
        }
    }
}
