package fr.kneaxy.rhopt;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerChunkProvider;

public final class VisibleEntities {
    public static <T extends Entity> List<T> find(World w,Class<? extends T> cls,AxisAlignedBB box,Predicate<? super T> filter) {
        if(!(w instanceof ServerWorld) || !((ServerWorld)w).func_73046_m().func_213162_bc())
            return w.func_175647_a(cls,box,filter);

        // Same Forge search margins, iteration order and per-chunk predicate as World.
        // getChunkNow returns null while a FULL future is pending, instead of joining it.
        final double margin=w.getMaxEntityRadius();
        final int left=MathHelper.func_76128_c((box.field_72340_a-margin)/16.0);
        final int right=MathHelper.func_76143_f((box.field_72336_d+margin)/16.0);
        final int north=MathHelper.func_76128_c((box.field_72339_c-margin)/16.0);
        final int south=MathHelper.func_76143_f((box.field_72334_f+margin)/16.0);
        final ServerChunkProvider chunks=((ServerWorld)w).func_72863_F();
        List<T> found=new ArrayList<>();
        for(int x=left;x<right;x++) for(int z=north;z<south;z++) {
            Chunk c=chunks.func_225313_a(x,z);
            if(c!=null) c.func_177430_a(cls,box,found,filter);
        }
        return found;
    }
}
