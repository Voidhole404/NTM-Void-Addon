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

public class MachineGlyphidHive extends ShapedMachine {
    public MachineGlyphidHive(Material material, String name) {
        super(material, "ntmvoid:" + name, true);
        setTranslationKey(name);
        com.hbm.blocks.ModBlocks.ALL_BLOCKS.remove(this);
        solid(-40, 0, -40, 40, 16, 40);
        solid(22.5, 16, -30, 38.5, 48, -14);
        solid(23, 16, -10, 38, 18, 21);
        for (int z : new int[]{-2, 13}) solid(24, 18, z-6, 37, 44, z+6);
        shell(16, 37, 36.25, 10.5);
        shell(16, 37, 29.75, 24.5);
        shell(16, 37, 16.75, 31.5);
        shell(37, 44, 29.75, 10.5);
        shell(37, 44, 23.25, 17.5);
        shell(37, 44, 16.75, 24.5);
        shell(44, 51, 16.75, 10.5);
    }

    private void shell(int y, int top, double width, double depth) {
        solid(-width, y, -depth, width-14, top, depth);
    }

    @Override public int[] getDimensions() { return new int[] {3, 0, 2, 2, 2, 2}; }
    @Override public int getOffset() { return 2; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        if (meta >= 12) return new TileEntityMachineGlyphidHive();
        if (meta >= 6) return new TileEntityProxyCombo().inventory().power().fluid();
        return null;
    }

    @Override
    public void fillSpace(World world, int x, int y, int z, ForgeDirection direction, int offset) {
        super.fillSpace(world, x, y, z, direction, offset);
        BlockPos center = new BlockPos(x, y, z).offset(direction.toEnumFacing(), offset);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (side == direction.toEnumFacing()) continue;
            for (int i = -1; i <= 1; i++) {
                BlockPos port = TileEntityMachineGlyphidHive.port(center, side, i);
                makeExtra(world, port.getX(), port.getY(), port.getZ());
            }
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        return standardOpenBehavior(world, pos, player, 0);
    }
}
