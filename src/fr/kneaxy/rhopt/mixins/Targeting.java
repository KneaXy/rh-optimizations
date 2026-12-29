package fr.kneaxy.rhopt.mixins;

import java.util.List;
import java.util.function.Predicate;
import fr.kneaxy.rhopt.VisibleEntities;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="com.lycanitesmobs.core.entity.goals.targeting.TargetingGoal",remap=false)
public abstract class Targeting {
    @Redirect(method={"getPossibleTargets","callNearbyForHelp"},
        at=@At(value="INVOKE",target="Lnet/minecraft/world/World;func_175647_a(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        require=0,allow=2)
    private <T extends Entity> List<T> rhopt$search(World world, Class<? extends T> cls, AxisAlignedBB box, Predicate<? super T> predicate) {
        return VisibleEntities.find(world,cls,box,predicate);
    }
}
