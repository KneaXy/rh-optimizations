package fr.kneaxy.rhopt.mixins;

import java.util.List;
import fr.kneaxy.rhopt.Requirements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="rhskillable.rhskillable.handler.HandlerAptitude",remap=false)
public abstract class Lookup {
    @Inject(method="getValue(Ljava/lang/String;)Ljava/util/List;", at=@At("HEAD"), cancellable=true, require=0)
    private static void rhopt$lookup(String id, CallbackInfoReturnable<List<?>> result) {
        if (!Requirements.supported) return;
        try {
            result.setReturnValue(Requirements.get(id));
        } catch (LinkageError changed) {
            Requirements.supported=false;
            System.out.println("[RH-Optimizations] Not compatible with this version of RHSkillable, left unchanged: "+changed);
        }
    }
}
