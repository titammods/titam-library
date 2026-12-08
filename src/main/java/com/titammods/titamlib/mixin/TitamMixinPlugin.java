package com.titammods.titamlib.mixin;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TitamMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger(TitamMixinPlugin.class);
    private static final String REQUIRES_MOD = Type.getDescriptor(RequiresMod.class);

    private final Map<String, Boolean> decisions = new ConcurrentHashMap<>();

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return decisions.computeIfAbsent(mixinClassName, TitamMixinPlugin::evaluate);
    }

    private static boolean evaluate(String mixinClassName) {
        List<String> required = requiredMods(mixinClassName);
        for (String modId : required) {
            if (!isModLoaded(modId)) {
                LOGGER.debug("Skipping mixin {}: mod {} not present", mixinClassName, modId);
                return false;
            }
        }
        return true;
    }

    private static List<String> requiredMods(String mixinClassName) {
        try {
            ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName.replace('.', '/'));
            List<String> mods = new ArrayList<>();
            collect(node.invisibleAnnotations, mods);
            collect(node.visibleAnnotations, mods);
            return mods;
        } catch (Exception e) {
            LOGGER.error("Could not read mixin {}: {}", mixinClassName, e.getMessage());
            return List.of();
        }
    }

    private static void collect(List<AnnotationNode> annotations, List<String> out) {
        if (annotations == null) return;
        for (AnnotationNode annotation : annotations) {
            if (!REQUIRES_MOD.equals(annotation.desc) || annotation.values == null) continue;
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                if (!"value".equals(annotation.values.get(i))) continue;
                Object value = annotation.values.get(i + 1);
                if (value instanceof List<?> list) {
                    for (Object entry : list) out.add(String.valueOf(entry));
                } else if (value != null) {
                    out.add(String.valueOf(value));
                }
            }
        }
    }

    public static boolean isModLoaded(String modId) {
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
