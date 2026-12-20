package ua.voidhole;

import com.hbm.api.energymk2.IEnergyReceiverMK2;
import com.hbm.api.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import net.minecraft.util.SoundCategory;
import com.hbm.lib.CapabilityContextProvider;
import com.hbm.lib.ForgeDirection;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TileEntityMachineGlyphidHive extends TileEntityMachineBase
        implements ITickable, IEnergyReceiverMK2, IFluidStandardReceiverMK2, IGUIProvider {
    public static final int WATER_CAPACITY = 10_000;
    public static final int ENERGY_CAPACITY = 50_000;
    public static final int CYCLE_TICKS = 200;
    private static final int WATER_COST = 1_000;
    private static final long ENERGY_COST = 2_500L;

    public final FluidTankNTM water = new FluidTankNTM(Fluids.WATER, WATER_CAPACITY).withOwner(this);
    private final FluidTankNTM[] receiving = {water};
    private long power;
    public boolean enabled = true;
    public int progress;
    private boolean running;
    private AudioWrapper hum;
    private int soundTicks;

    @Override public AudioWrapper createAudioLoop() {
        return MainRegistry.proxy.getLoopedSound(VoidAddon.HIVE_RUNNING, SoundCategory.BLOCKS,
                pos.getX() + .5F, pos.getY() + 1F, pos.getZ() + .5F, getVolume(.35F), 12F, 1F, 20);
    }

    private void updateHum() {
        if (soundTicks <= 0) {
            stopHum();
            return;
        }
        soundTicks--;
        if (hum == null) {
            hum = createAudioLoop();
            hum.startSound();
        } else if (!hum.isPlaying()) {
            hum = rebootAudio(hum);
        }
        hum.updateVolume(getVolume(.35F));
        hum.keepAlive();
    }

    private void stopHum() {
        if (hum != null) {
            hum.stopSound();
            hum = null;
        }
        soundTicks = 0;
    }

    @Override public void onChunkUnload() {
        stopHum();
        super.onChunkUnload();
    }

    @Override public void invalidate() {
        stopHum();
        super.invalidate();
    }

    public TileEntityMachineGlyphidHive() {
        super(1, true, true);
    }

    public ForgeDirection front() {
        ForgeDirection facing = ForgeDirection.getOrientation(getBlockMetadata() - BlockDummyable.offset);
        return facing.offsetY != 0 || facing == ForgeDirection.UNKNOWN ? ForgeDirection.NORTH : facing;
    }

    static BlockPos port(BlockPos center, EnumFacing side, int lane) {
        return center.offset(side, 2).offset(side.rotateY(), lane * 2);
    }
    private BlockPos port(EnumFacing side, int lane) { return port(pos, side, lane); }
    boolean pumpsActive() { return running && soundTicks > 0; }
    private boolean atPort(EnumFacing side) {
        if (side == null || side.getAxis().isVertical() || side == front().toEnumFacing()) return false;
        BlockPos accessor = CapabilityContextProvider.getAccessor(pos);
        for (int lane = -1; lane <= 1; lane++) if (port(side, lane).equals(accessor)) return true;
        return false;
    }
    @Override public String getDefaultName() { return "tile.machine_glyphid_hive.name"; }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return ENERGY_CAPACITY; }
    @Override public void setPower(long value) {
        long clamped = Math.max(0L, Math.min(value, ENERGY_CAPACITY));
        if (power != clamped) {
            power = clamped;
            markDirty();
        }
    }
    @Override public FluidTankNTM[] getReceivingTanks() { return receiving; }
    @Override public FluidTankNTM[] getAllTanks() { return receiving; }
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return false; }

    @Override public boolean canConnect(ForgeDirection side) {
        return atPort(side.toEnumFacing());
    }
    @Override public boolean canConnect(FluidType type, ForgeDirection side) {
        return type == Fluids.WATER && atPort(side.toEnumFacing());
    }

    private boolean permits(Capability<?> cap, EnumFacing side) {
        if (cap != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && cap != CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                && cap != CapabilityEnergy.ENERGY) return true;
        return atPort(side);
    }

    @Override public boolean hasCapability(Capability<?> cap, EnumFacing side) {
        return permits(cap, side) && super.hasCapability(cap, side);
    }
    @Override public <T> T getCapability(Capability<T> cap, EnumFacing side) {
        return permits(cap, side) ? super.getCapability(cap, side) : null;
    }

    @Override
    public void update() {
        if (world.isRemote) {
            updateHum();
            return;
        }
        EnumFacing frontFace = front().toEnumFacing();
        boolean export = world.getTotalWorldTime() % 8 == 0 && !inventory.getStackInSlot(0).isEmpty();
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (side == frontFace) continue;
            ForgeDirection dir = ForgeDirection.getOrientation(side.getIndex());
            for (int lane = -1; lane <= 1; lane++) {
                BlockPos target = port(side, lane).offset(side);
                trySubscribe(Fluids.WATER, world, target, dir);
                trySubscribe(world, target, dir);
                if (export) exportEggs(target, side.getOpposite());
            }
        }

        ItemStack output = inventory.getStackInSlot(0);
        int limit = Math.min(inventory.getSlotLimit(0), ModItems.egg_glyphid.getItemStackLimit());
        boolean wasRunning = running;
        running = enabled && water.getFill() >= WATER_COST && power >= ENERGY_COST &&
                (output.isEmpty() || output.getItem() == ModItems.egg_glyphid) && output.getCount() <= limit - 3;
        if (running) {
            if (++progress == CYCLE_TICKS) {
                int eggs = world.rand.nextInt(5) == 0 ? 3 : 2;
                water.setFill(water.getFill() - WATER_COST);
                setPower(power - ENERGY_COST);
                inventory.setStackInSlot(0, new ItemStack(ModItems.egg_glyphid, output.getCount() + eggs));
                progress = 0;
            }
            markDirty();
        }
        if (running != wasRunning || world.getTotalWorldTime() % 5 == 0) networkPackNT(24);
    }

    private void exportEggs(BlockPos target, EnumFacing inputFace) {
        ItemStack eggs = inventory.getStackInSlot(0);
        if (eggs.isEmpty()) return;
        if (!world.isBlockLoaded(target)) return;
        TileEntity neighbor = world.getTileEntity(target);
        if (neighbor == null || neighbor == this) return;
        IItemHandler handler = neighbor.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, inputFace);
        if (handler == null) return;
        ItemStack remaining = ItemHandlerHelper.insertItemStacked(handler, eggs.copy(), false);
        if (remaining.getCount() != eggs.getCount()) inventory.setStackInSlot(0, remaining);
    }

    public void toggleEnabled() {
        enabled = !enabled;
        markDirty();
        networkPackNT(24);
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        water.serialize(buf);
        buf.writeLong(power).writeInt(progress).writeBoolean(enabled).writeBoolean(running && enabled);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        water.deserialize(buf);
        power = buf.readLong();
        progress = buf.readInt();
        enabled = buf.readBoolean();
        running = buf.readBoolean();
        soundTicks = running ? 20 : 0;
    }
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        water.readFromNBT(tag, "water");
        power = Math.max(0L, Math.min(tag.getLong("power"), ENERGY_CAPACITY));
        progress = MathHelper.clamp(tag.getInteger("progress"), 0, CYCLE_TICKS - 1);
        enabled = !tag.hasKey("enabled") || tag.getBoolean("enabled");
    }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        water.writeToNBT(tag, "water");
        tag.setLong("power", power);
        tag.setInteger("progress", progress);
        tag.setBoolean("enabled", enabled);
        return super.writeToNBT(tag);
    }

    @Override public boolean shouldRenderInPass(int pass) { return pass == 0 || pass == 1; }

    @Override public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.add(-2, 0, -2), pos.add(3, 4, 3));
    }
    @Override public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new ContainerGlyphidHive(player.inventory, this);
    }
    @Override @SideOnly(Side.CLIENT)
    public GuiScreen provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new GUIGlyphidHive(player.inventory, this);
    }
}
