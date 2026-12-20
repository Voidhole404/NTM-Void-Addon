package ua.voidhole;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class SolarLight {
    public interface Access {
        List<SolarLight> ntmvoid$sources();
    }

    public static List<SolarLight> sources(World world) {
        return ((Access)world).ntmvoid$sources();
    }

    public static final ThreadLocal<Integer> UPDATING = ThreadLocal.withInitial(() -> 0);
    private static final int R = 100, N = R * 2 + 1, PLANE = N*N;
    private final BlockPos center;
    private volatile byte[] levels;
    private byte[] pending;
    private int slice;
    private volatile boolean dirty = true;

    SolarLight(BlockPos center) {
        this.center = center.toImmutable();
    }

    public static int sample(World world, BlockPos pos, int vanilla) {
        if (vanilla >= 15) return vanilla;
        List<SolarLight> lights = sources(world);
        if (lights.isEmpty() || UPDATING.get() != 0) return vanilla;
        for (SolarLight light : lights) {
            byte[] data = light.levels;
            if (data == null) continue;
            int x = pos.getX() - light.center.getX() + R;
            int y = pos.getY() - light.center.getY() + R;
            int z = pos.getZ() - light.center.getZ() + R;
            if (x >= 0 && x < N && y >= 0 && y < N && z >= 0 && z < N)
                vanilla = Math.max(vanilla, data[x + N*y + PLANE*z]);
        }
        return vanilla;
    }

    public void changed(BlockPos pos) {
        if (center.distanceSq(pos) <= R*R) dirty = true;
    }

    public void chunkChanged(int x, int z) {
        if (Math.abs(center.getX() - x*16 - 8) <= R+8 && Math.abs(center.getZ() - z*16 - 8) <= R+8)
            dirty = true;
    }

    void redraw(World world) {
        if (world.isRemote) world.markBlockRangeForRenderUpdate(center.add(-R,-R,-R), center.add(R,R,R));
    }

    private static int offset(int i) {
        return (i & 1) == 0 ? i/2 : -(i+1)/2;
    }

    void refresh(World world) {
        if (pending == null) {
            if (!dirty) return;
            dirty = false;
            pending = new byte[N*PLANE];
            slice = 0;
        }
        byte[] next = pending;
        long deadline = System.nanoTime() + 2500000L;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        while (slice < N) {
            int k = slice++;
            if (k > 0 && System.nanoTime() >= deadline) {
                slice--;
                return;
            }
            int z = offset(k);
            for (int j = 0; j < N; j++) {
                int y = offset(j);
                int yz = y*y + z*z;
                if (yz > R*R || center.getY()+y < 0 || center.getY()+y >= world.getHeight()) continue;
                for (int i = 0; i < N; i++) {
                    int x = offset(i);
                    int square = yz + x*x;
                    if (square > R*R) break;
                    int index = (R+x) + N*(R+y) + PLANE*(R+z);
                    if (square == 0) {
                        next[index] = 15;
                        continue;
                    }
                    int parent = 0;
                    if (x != 0) parent = next[index - Integer.signum(x)];
                    if (y != 0) parent = Math.max(parent, next[index - N*Integer.signum(y)]);
                    if (z != 0) parent = Math.max(parent, next[index - PLANE*Integer.signum(z)]);
                    if (parent == 0) continue;
                    at.setPos(center.getX()+x, center.getY()+y, center.getZ()+z);
                    if (!world.isBlockLoaded(at, false)) continue;
                    int opacity = world.getBlockState(at).getLightOpacity(world, at);
                    int level = 15 - (int)(Math.sqrt(square)*14/R);
                    next[index] = (byte)Math.max(0, Math.min(level, parent - opacity));
                }
            }
        }
        pending = null;
        if (!java.util.Arrays.equals(levels, next)) {
            levels = next;
            redraw(world);
        }
    }
}
