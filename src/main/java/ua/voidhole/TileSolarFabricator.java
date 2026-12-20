package ua.voidhole;

import com.hbm.api.energymk2.IEnergyReceiverMK2;
import com.hbm.api.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import com.hbm.lib.ForgeDirection;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class TileSolarFabricator extends TileEntityMachineBase
        implements ITickable, IEnergyReceiverMK2, IFluidStandardReceiverMK2, IGUIProvider {
    static final int HOLD_PER_TICK = 10_000 / 20;
    static final int TICKS = 6000, COMPRESSION = 1800, FAILURE = 500, ENERGY = 5_000_000, GAS = 50_000, SAFE_POWER = 1_000_000;
    static final int[] AMOUNTS = {16, 64, 64};
    final FluidTankNTM deuterium = new FluidTankNTM(Fluids.DEUTERIUM, GAS).withOwner(this);
    final FluidTankNTM tritium = new FluidTankNTM(Fluids.TRITIUM, GAS).withOwner(this);
    private final FluidTankNTM[] tanks = {deuterium, tritium};
    private long power;
    int progress, compression, instability;
    boolean ready, running, enabled;

    public TileSolarFabricator() { super(4, true, true); }

    static Item ingredient(int i) {
        return i == 0 ? Item.getItemFromBlock(ModBlocks.block_titanium)
                : i == 1 ? VoidAddon.thermalDistributionModule : VoidAddon.gravityModule;
    }

    static int cost(int tick) {
        return (int)(((tick + 1L) * ENERGY / TICKS) - ((long)tick * ENERGY / TICKS));
    }

    ForgeDirection front() {
        ForgeDirection facing = ForgeDirection.getOrientation(getBlockMetadata() - BlockDummyable.offset);
        return facing.offsetY != 0 || facing == ForgeDirection.UNKNOWN ? ForgeDirection.NORTH : facing;
    }

    @Override public String getDefaultName() { return "tile.ntmvoid.solar_fabricator.name"; }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return ENERGY; }
    @Override public void setPower(long amount) {
        long value = Math.max(0, Math.min(ENERGY, amount));
        if (value != power) {
            power = value;
            markDirty();
        }
    }

    @Override public FluidTankNTM[] getReceivingTanks() { return tanks; }
    @Override public FluidTankNTM[] getAllTanks() { return tanks; }
    @Override public boolean canConnect(ForgeDirection side) {
        return side != ForgeDirection.UNKNOWN && side.offsetY == 0;
    }
    @Override public boolean canConnect(FluidType type, ForgeDirection side) {
        return (type == Fluids.DEUTERIUM || type == Fluids.TRITIUM) && canConnect(side);
    }
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot >= 0 && slot < 3 && stack.getItem() == ingredient(slot);
    }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int amount) { return slot == 3 && ready && !compressing(); }

    boolean inputsReady() {
        if (deuterium.getFill() < GAS || tritium.getFill() < GAS) return false;
        for (int i = 0; i < 3; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.getCount() < AMOUNTS[i] || !isItemValidForSlot(i, stack)) return false;
        }
        return true;
    }

    boolean awaitingCompression() {
        return compressing() && compression == 0 && !enabled && !ready;
    }

    void startCompression() {
        if (!awaitingCompression()) return;
        enabled = true;
        markDirty();
        networkPackNT(64);
    }

    void toggle() {
        if (ready || (compressing() && compression == 0) || (progress == 0 && !enabled && !inputsReady())) return;
        enabled = !enabled;
        markDirty();
        networkPackNT(64);
    }

    boolean compressing() { return progress == TICKS; }
    boolean sparking() { return instability > FAILURE * 3 / 4; }

    private AudioWrapper workSound, alarmSound;
    private int soundTicks;

    private AudioWrapper loop(AudioWrapper sound, SoundEvent event, float volume, float range) {
        if (volume <= 0) {
            if (sound != null) sound.stopSound();
            return null;
        }
        if (sound == null || !sound.isPlaying()) {
            if (sound != null) sound.stopSound();
            sound = MainRegistry.proxy.getLoopedSound(event, SoundCategory.BLOCKS,
                    pos.getX() + .5F, pos.getY() + 5.5F, pos.getZ() + .5F, getVolume(volume), range, 1F, 20);
            sound.startSound();
        }
        sound.updateVolume(getVolume(volume));
        sound.keepAlive();
        return sound;
    }

    private void updateSounds() {
        if (soundTicks == 0) {
            stopSounds();
            return;
        }
        soundTicks--;
        workSound = loop(workSound, VoidAddon.SOLAR_RUNNING, running ? .38F : 0F, 18F);
        float alarm = instability > 0 ? .1F + .8F * instability / FAILURE : 0F;
        alarmSound = loop(alarmSound, VoidAddon.SOLAR_ALARM, alarm, 28F);
    }

    private void stopSounds() {
        if (workSound != null) workSound.stopSound();
        if (alarmSound != null) alarmSound.stopSound();
        workSound = alarmSound = null;
        soundTicks = 0;
    }

    @Override public void invalidate() {
        stopSounds();
        super.invalidate();
    }

    @Override public void onChunkUnload() {
        stopSounds();
        super.onChunkUnload();
    }

    float sunSize() {
        if (ready) return 1F;
        if (compressing()) return 3F - 2F * compression / COMPRESSION;
        return 3F * progress / TICKS;
    }

    double shakeAmplitude() {
        return ready ? 0 : .23 * instability / FAILURE;
    }

    private void sparks() {
        if (!sparking()) return;
        for (int i = 0; i < 3; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2;
            double dx = Math.cos(angle), dz = Math.sin(angle);
            double radius = (.5 * sunSize() + shakeAmplitude() + .06) / Math.max(Math.abs(dx), Math.abs(dz));
            world.spawnParticle(net.minecraft.util.EnumParticleTypes.FIREWORKS_SPARK,
                    pos.getX() + .5 + dx * radius, pos.getY() + 5.5 + (world.rand.nextDouble() - .5) * sunSize(),
                    pos.getZ() + .5 + dz * radius, dx * .24, world.rand.nextDouble() * .18, dz * .24);
        }
    }

    private void fail() {
        double x = pos.getX() + .5, y = pos.getY() + 5.5, z = pos.getZ() + .5;
        world.setBlockToAir(pos);
        world.spawnEntity(com.hbm.entity.logic.EntityNukeExplosionMK5.statFac(world, 25, x, y, z));
        com.hbm.entity.effect.EntityNukeTorex.statFac(world, x, y, z, .4F);
    }

    private void advance() {
        running = false;
        if (ready) return;
        if (progress > 0 && !enabled) setPower(power - HOLD_PER_TICK);
        if (progress > 0 && power < SAFE_POWER) {
            instability++;
            markDirty();
            if (instability >= FAILURE) return;
        }
        if (compressing()) {
            if (!enabled) return;
            running = true;
            if (++compression == COMPRESSION) {
                inventory.setStackInSlot(3, new ItemStack(SolarCore.SUN));
                compression = progress = instability = 0;
                ready = true;
                enabled = running = false;
            }
            markDirty();
            return;
        }
        int draw = cost(progress);
        if (power < draw || !enabled || !inputsReady()) return;
        running = true;
        power -= draw;
        if (++progress == TICKS) {
            enabled = running = false;
            for (int i = 0; i < 3; i++) inventory.extractItem(i, AMOUNTS[i], false);
            for (FluidTankNTM tank : tanks) tank.setFill(tank.getFill() - GAS);
        }
        markDirty();
    }

    @Override public void update() {
        if (world.isRemote) {
            updateSounds();
            sparks();
            return;
        }
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            ForgeDirection dir = ForgeDirection.getOrientation(side.getIndex());
            for (int lane = -3; lane <= 3; lane += 3) {
                if (lane == 0 && side == front().toEnumFacing()) continue;
                net.minecraft.util.math.BlockPos target = pos.offset(side, 4).offset(side.rotateY(), lane);
                trySubscribe(world, target, dir);
                for (FluidTankNTM tank : tanks) trySubscribe(tank.getTankType(), world, target, dir);
            }
        }
        boolean wasReady = ready, wasRunning = running;
        ready = !inventory.getStackInSlot(3).isEmpty();
        boolean wasCompressing = compressing(), wasSparking = sparking();
        advance();
        if (running && progress > 0 && world.getTotalWorldTime() % 10 == 0) {
            AxisAlignedBB chamber = new AxisAlignedBB(pos.getX()-1.75, pos.getY()+1.875, pos.getZ()-1.75,
                    pos.getX()+2.75, pos.getY()+9, pos.getZ()+2.75);
            for (net.minecraft.entity.EntityLivingBase mob : world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class, chamber)) {
                if (mob instanceof EntityPlayer && (((EntityPlayer)mob).isCreative() || ((EntityPlayer)mob).isSpectator())) continue;
                mob.attackEntityFrom(net.minecraft.util.DamageSource.IN_FIRE, 4F);
                mob.setFire(3);
            }
        }
        if (instability >= FAILURE) {
            fail();
            return;
        }
        if (ready != wasReady || running != wasRunning || wasCompressing != compressing()
                || wasSparking != sparking() || world.getTotalWorldTime() % (progress > 0 ? 5 : 20) == 0)
            networkPackNT(64);
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        for (FluidTankNTM tank : tanks) tank.serialize(buf);
        buf.writeLong(power).writeInt(progress).writeInt(compression).writeInt(instability).writeBoolean(enabled).writeBoolean(running).writeBoolean(ready);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        for (FluidTankNTM tank : tanks) tank.deserialize(buf);
        power = buf.readLong();
        progress = buf.readInt();
        compression = buf.readInt();
        instability = buf.readInt();
        enabled = buf.readBoolean();
        running = buf.readBoolean();
        ready = buf.readBoolean();
        soundTicks = running || instability > 0 ? 30 : 0;
    }
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        deuterium.readFromNBT(tag, "deuterium");
        tritium.readFromNBT(tag, "tritium");
        power = Math.max(0, Math.min(ENERGY, tag.getLong("power")));
        progress = MathHelper.clamp(tag.getInteger("progress"), 0, TICKS);
        compression = compressing() ? MathHelper.clamp(tag.getInteger("compression"), 0, COMPRESSION - 1) : 0;
        instability = progress == 0 ? 0 : MathHelper.clamp(tag.getInteger("instability"), 0, FAILURE - 1);
        enabled = tag.getBoolean("enabled");
        ready = !inventory.getStackInSlot(3).isEmpty();
    }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        deuterium.writeToNBT(tag, "deuterium");
        tritium.writeToNBT(tag, "tritium");
        tag.setLong("power", power);
        tag.setInteger("progress", progress);
        tag.setInteger("compression", compression);
        tag.setInteger("instability", instability);
        tag.setBoolean("enabled", enabled);
        return super.writeToNBT(tag);
    }
    @Override public boolean shouldRenderInPass(int pass) { return pass == 0 || pass == 1; }

    @SideOnly(Side.CLIENT)
    @Override public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.add(-3, 0, -3), pos.add(4, 10, 4));
    }
    @Override public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new ContainerSolar(player.inventory, this);
    }
    @Override @SideOnly(Side.CLIENT)
    public GuiScreen provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new GuiSolar(player.inventory, this);
    }
}
