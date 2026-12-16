package ua.voidhole;

import com.hbm.blocks.BlockDummyable;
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

public class MachineGlyphidHive extends BlockDummyable {
    public MachineGlyphidHive(Material material, String name) {
        super(material, "ntmvoid:" + name, true);
        setTranslationKey(name);
        com.hbm.blocks.ModBlocks.ALL_BLOCKS.remove(this);
    }

    @Override public int[] getDimensions() { return new int[] {1, 0, 1, 1, 1, 1}; }
    @Override public int getOffset() { return 1; }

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
                BlockPos port = center.offset(side).offset(side.rotateY(), i);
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
