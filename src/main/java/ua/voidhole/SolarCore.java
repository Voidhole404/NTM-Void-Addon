package ua.voidhole;

import com.hbm.main.MainRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;


public final class SolarCore extends Block {
    static final SolarCore SUN = new SolarCore("solar_core", 0xffc341);
    static final SolarCore[] ALL = {
            SUN,
            new SolarCore("red_dwarf", 0xff3315),
            new SolarCore("blue_giant", 0x209cff),
            new SolarCore("white_dwarf", 0xc8e4ff),
            new SolarCore("neutron_star", 0xa034ff),
            new SolarCore("void_star", 0x7002bc)
    };

    final int haloColor;

    private SolarCore(String name, int haloColor) {
        super(Material.ROCK);
        this.haloColor = haloColor;
        setRegistryName(VoidAddon.id(name));
        setTranslationKey(VoidAddon.ID + "." + name);
        setCreativeTab(MainRegistry.blockTab);
        setHardness(4F);
        setLightLevel(1F);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new Emitter(); }

    public static final class Emitter extends TileEntity implements ITickable {
        @Override public boolean shouldRenderInPass(int pass) { return pass == 1; }

        @Override public AxisAlignedBB getRenderBoundingBox() {
            return new AxisAlignedBB(pos).grow(1.1);
        }

        private SolarLight light;
        private int ticks;

        @Override public void update() {
            if (getBlockType() != SUN) return;
            if (light == null) {
                light = new SolarLight(pos);
                SolarLight.sources(world).add(light);
            }
            ticks++;
            light.refresh(world);
            if (world.isRemote || (ticks - 1) % 5 != 0) return;
            AxisAlignedBB bounds = new AxisAlignedBB(pos);
            for (EntityLivingBase mob : world.getEntitiesWithinAABB(EntityLivingBase.class, bounds.grow(2))) {
                if (mob.isImmuneToFire() || mob instanceof EntityPlayer && (((EntityPlayer)mob).isSpectator() || ((EntityPlayer)mob).isCreative())) continue;
                AxisAlignedBB box = mob.getEntityBoundingBox();
                double x = Math.max(0, Math.max(bounds.minX - box.maxX, box.minX - bounds.maxX));
                double y = Math.max(0, Math.max(bounds.minY - box.maxY, box.minY - bounds.maxY));
                double z = Math.max(0, Math.max(bounds.minZ - box.maxZ, box.minZ - bounds.maxZ));
                if (x*x + y*y + z*z <= 4) {
                    mob.attackEntityFrom(DamageSource.LAVA, 4F);
                    mob.setFire(15);
                }
            }
        }

        private void detach() {
            if (light != null) {
                SolarLight.sources(world).remove(light);
                light.redraw(world);
                light = null;
            }
        }

        @Override public void onChunkUnload() {
            detach();
            super.onChunkUnload();
        }

        @Override public void invalidate() {
            detach();
            super.invalidate();
        }
    }
}
