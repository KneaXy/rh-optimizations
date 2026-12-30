package fr.kneaxy.rhopt;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/** Both supported mods are optional: a part is skipped when its mod is missing, and reported when it cannot be applied. */
public final class Compatibility implements IMixinConfigPlugin {
    private static final String UNFIT = "[RH-Optimizations] Not compatible with this version, left unchanged: ";

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(target) != null;
        } catch (Exception | LinkageError missing) {
            String mod = target.startsWith("com.lycanitesmobs.") ? "lycanitesmobs" : "rhskillable";
            if (FMLLoader.getLoadingModList().getModFileById(mod) != null) System.out.println(UNFIT + name(target));
            return false;
        }
    }

    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        String part = name(target);
        if (!calls(node, null)) {
            System.out.println(UNFIT + part);
            return;
        }
        System.out.println("[RH-Optimizations] Active: " + part);
        // This part changes two methods: tell when only one of them fits.
        if (part.equals("TargetingGoal"))
            for (String method : new String[] {"getPossibleTargets", "callNearbyForHelp"})
                if (!calls(node, method)) System.out.println(UNFIT + part + "." + method);
    }

    private static String name(String target) {
        return target.substring(target.lastIndexOf('.') + 1);
    }

    /** True if this method, or any method when the name is null, uses this mod. */
    private static boolean calls(ClassNode node, String name) {
        for (MethodNode method : node.methods) {
            if (name != null && !method.name.equals(name)) continue;
            for (AbstractInsnNode code = method.instructions.getFirst(); code != null; code = code.getNext())
                if (code instanceof MethodInsnNode && ((MethodInsnNode) code).name.contains("rhopt$")) return true;
        }
        return false;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
