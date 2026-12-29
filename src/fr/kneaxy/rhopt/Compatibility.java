package fr.kneaxy.rhopt;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/** Both supported mods are optional: a part is skipped when its mod is missing, and reported when it cannot be applied. */
public final class Compatibility implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(target) != null;
        } catch (Exception | LinkageError missing) {
            return false;
        }
    }

    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        String part = target.substring(target.lastIndexOf('.') + 1);
        System.out.println(calls(node) ? "[RH-Optimizations] Active: " + part
            : "[RH-Optimizations] Not compatible with this version, left unchanged: " + part);
    }

    private static boolean calls(ClassNode node) {
        for (MethodNode method : node.methods)
            for (AbstractInsnNode code = method.instructions.getFirst(); code != null; code = code.getNext())
                if (code instanceof MethodInsnNode && ((MethodInsnNode) code).name.contains("rhopt$")) return true;
        return false;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
