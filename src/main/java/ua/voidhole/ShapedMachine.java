package ua.voidhole;

import com.hbm.blocks.BlockDummyable;
import com.hbm.lib.ForgeDirection;
import java.util.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

abstract class ShapedMachine extends BlockDummyable {
    private final Map<Integer, List<AxisAlignedBB>> cells = new HashMap<>();

    ShapedMachine(Material material, String name, boolean flag) {
        super(material, name, flag);
    }

    private static int key(int side, int x, int y, int z) {
        return (((side * 16 + y) * 16 + x) * 16 + z);
    }

    final void solid(double x, double y, double z, double X, double Y, double Z) {
        AxisAlignedBB raw = new AxisAlignedBB(x/16, y/16, z/16, X/16, Y/16, Z/16);
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            ForgeDirection dir = ForgeDirection.getOrientation(facing.getIndex());
            AxisAlignedBB b = getAABBRotationOffset(raw, .5, 0, .5, dir);
            for (int i = MathHelper.floor(b.minX); i < b.maxX; i++)
                for (int j = MathHelper.floor(b.minY); j < b.maxY; j++)
                    for (int k = MathHelper.floor(b.minZ); k < b.maxZ; k++) {
                        AxisAlignedBB local = b.offset(-i, -j, -k).intersect(FULL_BLOCK_AABB);
                        cells.computeIfAbsent(key(facing.getIndex(), i, j, k), v -> new ArrayList<>()).add(local);
                    }
        }
    }

    private List<AxisAlignedBB> parts(IBlockAccess world, BlockPos pos) {
        BlockPos core = findCore(world, pos);
        if (core == null) return Collections.singletonList(FULL_BLOCK_AABB);
        IBlockState state = world.getBlockState(core);
        if (state.getBlock() != this) return Collections.singletonList(FULL_BLOCK_AABB);
        return cells.getOrDefault(key(state.getValue(META) - offset, pos.getX()-core.getX(),
                pos.getY()-core.getY(), pos.getZ()-core.getZ()), Collections.emptyList());
    }

    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return false; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return parts(world, pos).isEmpty(); }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        AxisAlignedBB b = getCollisionBoundingBox(state, world, pos);
        return b == null ? new AxisAlignedBB(0,0,0,0,0,0) : b;
    }

    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        AxisAlignedBB result = null;
        for (AxisAlignedBB box : parts(world, pos)) result = result == null ? box : result.union(box);
        return result;
    }

    @Override public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB area,
            List<AxisAlignedBB> hits, Entity entity, boolean actual) {
        for (AxisAlignedBB box : parts(world, pos)) addCollisionBoxToList(pos, area, hits, box);
    }

    @Override public RayTraceResult collisionRayTrace(IBlockState state, World world, BlockPos pos, Vec3d start, Vec3d end) {
        RayTraceResult closest = null;
        for (AxisAlignedBB box : parts(world, pos)) {
            RayTraceResult hit = rayTrace(pos, start, end, box);
            if (hit != null && (closest == null || start.squareDistanceTo(hit.hitVec) < start.squareDistanceTo(closest.hitVec))) closest = hit;
        }
        return closest;
    }
}
