package ua.voidhole;

import com.hbm.lib.ForgeDirection;
import com.hbm.tileentity.TileEntityProxyCombo;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class SolarFabricator extends ShapedMachine {
    public SolarFabricator() {
        super(Material.IRON, "ntmvoid:solar_fabricator", true);
        setTranslationKey("ntmvoid.solar_fabricator");
        com.hbm.blocks.ModBlocks.ALL_BLOCKS.remove(this);
        solid(-56, 0, -56, 56, 30, 56);
        solid(-55, 145, -55, 55, 160, 55);
        for (int x : new int[]{-45,45}) for (int z : new int[]{-45,45})
            solid(x-9, 30, z-9, x+9, 145, z+9);
        solid(-14.5, 30, -56, 14.5, 45, -44);
        for (int y : new int[]{30,132}) {
            solid(-24, y, -14, 24, y+13, 14);
            solid(-14, y, -24, 14, y+13, 24);
            solid(-19, y, -19, 19, y+13, 19);
        }
    }

    @Override public int[] getDimensions() { return new int[] {9, 0, 3, 3, 3, 3}; }
    @Override public int getOffset() { return 3; }

    @Override public TileEntity createNewTileEntity(World world, int meta) {
        if (meta >= 12) return new TileSolarFabricator();
        if (meta >= 6) return new TileEntityProxyCombo().inventory().power().fluid();
        return null;
    }

    @Override public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int offset) {
        super.fillSpace(world, x, y, z, dir, offset);
        BlockPos center = new BlockPos(x, y, z).offset(dir.toEnumFacing(), offset);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos corner = center.offset(side, 3).offset(side.rotateY(), 3);
            makeExtra(world, corner.getX(), corner.getY(), corner.getZ());
            if (side != dir.toEnumFacing()) {
                BlockPos port = center.offset(side, 3);
                makeExtra(world, port.getX(), port.getY(), port.getZ());
            }
        }
    }

    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
            EnumHand hand, EnumFacing side, float x, float y, float z) {
        return standardOpenBehavior(world, pos, player, 0);
    }
}
