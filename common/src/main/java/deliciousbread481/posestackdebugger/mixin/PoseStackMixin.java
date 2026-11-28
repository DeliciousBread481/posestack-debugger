package deliciousbread481.posestackdebugger.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import deliciousbread481.posestackdebugger.PoseStackDebugger;
import deliciousbread481.posestackdebugger.RemainingOwnersAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.List;

@Mixin(PoseStack.class)
public abstract class PoseStackMixin implements RemainingOwnersAccess {

    @Unique
    private int posestackdebugger$depth = 0;

    @Unique
    private final ArrayDeque<StackTraceElement[]> posestackdebugger$owners = new ArrayDeque<>();

    @Unique
    private boolean posestackdebugger$shouldTrack() {
        return Thread.currentThread().getName().equals("Render thread");
    }

    @Unique
    private boolean posestackdebugger$isGuiInstance() {
        Object gui = PoseStackDebugger.guiPoseStackInstance;
        return gui != null && (Object) this == gui;
    }

    @Unique
    private boolean posestackdebugger$isEngineClass(String c) {
        return c.startsWith("com.mojang.")
                || c.startsWith("net.minecraft.")
                || c.startsWith("net.minecraftforge.")
                || c.startsWith("net.neoforged.")
                || c.startsWith("net.fabricmc.")
                || c.startsWith("org.spongepowered.")
                || c.startsWith("com.llamalad7.mixinextras.")
                || c.startsWith("dev.architectury.")
                || c.startsWith("deliciousbread481.posestackdebugger.")
                || c.startsWith("java.")
                || c.startsWith("sun.")
                || c.startsWith("jdk.");
    }

    @Unique
    private boolean posestackdebugger$looksLikeMixinHandler(String method) {
        return method.contains("handler$")
                || method.contains("wrapOperation")
                || method.contains("wrapMethod")
                || method.startsWith("redirect$")
                || method.startsWith("modify")
                || method.contains("$mixinextras$")
                || method.contains("$zzb")
                || method.contains("$md$");
    }

    @Unique
    private boolean posestackdebugger$isSelfFrame(StackTraceElement e) {
        return e.getMethodName().contains("posestackdebugger")
                || e.getClassName().startsWith("deliciousbread481.posestackdebugger.");
    }

    @Unique
    private String posestackdebugger$firstModCaller(StackTraceElement[] trace) {
        for (StackTraceElement e : trace) {
            if (posestackdebugger$isSelfFrame(e)) continue;
            String c = e.getClassName();
            String m = e.getMethodName();
            if (!posestackdebugger$isEngineClass(c) || posestackdebugger$looksLikeMixinHandler(m)) {
                return c + "#" + m + ":" + e.getLineNumber();
            }
        }
        return "<vanilla/loader>";
    }

    @Unique
    private String posestackdebugger$firstModCaller() {
        return posestackdebugger$firstModCaller(Thread.currentThread().getStackTrace());
    }

    @Unique
    private String posestackdebugger$collectTrace() {
        StringBuilder sb = new StringBuilder();
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (int i = 2; i < stackTrace.length && i < 30; i++) {
            StackTraceElement element = stackTrace[i];
            String className = element.getClassName();
            sb.append("  at ").append(element).append("\n");
            if (!posestackdebugger$isEngineClass(className)) {
                sb.append("  >>> SUSPECT MOD CLASS: ").append(className).append(" <<<\n");
            }
        }
        return sb.toString();
    }

    @Override
    public List<String> posestackdebugger$remainingOwners() {
        return posestackdebugger$leakedOwners(posestackdebugger$owners.size());
    }

    @Override
    public List<String> posestackdebugger$leakedOwners(int count) {
        List<String> out = new java.util.ArrayList<>();
        int i = 0;
        for (StackTraceElement[] trace : posestackdebugger$owners) {
            if (i++ >= count) break;
            StringBuilder sb = new StringBuilder("元凶: ").append(posestackdebugger$firstModCaller(trace));
            for (StackTraceElement e : trace) {
                if (posestackdebugger$isSelfFrame(e)) continue;
                boolean suspect = !posestackdebugger$isEngineClass(e.getClassName())
                        || posestackdebugger$looksLikeMixinHandler(e.getMethodName());
                sb.append("\n        ").append(suspect ? ">>> " : "    ").append(e);
            }
            out.add(sb.toString());
        }
        return out;
    }

    @Inject(method = "pushPose", at = @At("HEAD"))
    private void posestackdebugger$onPushPose(CallbackInfo ci) {
        if (!posestackdebugger$shouldTrack()) return;
        posestackdebugger$depth++;
        posestackdebugger$owners.push(Thread.currentThread().getStackTrace());
    }

    @Inject(method = "popPose", at = @At("HEAD"))
    private void posestackdebugger$onPopPose(CallbackInfo ci) {
        if (!posestackdebugger$shouldTrack()) return;
        posestackdebugger$depth--;

        String matchedOwner = posestackdebugger$owners.isEmpty()
                ? "<none>" : posestackdebugger$firstModCaller(posestackdebugger$owners.pop());
        String popper = posestackdebugger$firstModCaller();

        if (posestackdebugger$depth < 0) {
            StringBuilder sb = new StringBuilder();
            sb.append("=== POSESTACK UNDERFLOW (popPose) DETECTED ===\n");
            sb.append("instance: ").append(posestackdebugger$isGuiInstance()
                    ? "GUI" : "NON-GUI(世界/阴影渲染等)").append("\n");
            sb.append("depth: ").append(posestackdebugger$depth).append("\n");
            sb.append("pop 调用方:        ").append(popper).append("\n");
            sb.append("被弹层的 push 调用方: ").append(matchedOwner).append("\n");
            sb.append("Stack trace:\n");
            sb.append(posestackdebugger$collectTrace());

            PoseStackDebugger.log("UNDERFLOW", sb.toString());

            int real = PoseStackDebugger.depthOf((PoseStack) (Object) this);
            posestackdebugger$depth = Math.max(real, 0);
            posestackdebugger$owners.clear();
        }
    }

    @Inject(method = "last", at = @At("HEAD"))
    private void posestackdebugger$onLast(CallbackInfoReturnable<PoseStack.Pose> cir) {
        if (!posestackdebugger$shouldTrack()) return;
        if (posestackdebugger$depth < 0) {
            String reader = posestackdebugger$firstModCaller();
            StringBuilder sb = new StringBuilder();
            sb.append("=== POSESTACK EMPTY READ (last) DETECTED ===\n");
            sb.append("instance: ").append(posestackdebugger$isGuiInstance()
                    ? "GUI" : "NON-GUI(世界/阴影渲染等)").append("\n");
            sb.append("depth: ").append(posestackdebugger$depth)
                    .append("  (真实栈已空，last()/getLast() 即将抛 NoSuchElementException)\n");
            sb.append("空栈读取调用方: ").append(reader).append("\n");
            sb.append("Stack trace:\n");
            sb.append(posestackdebugger$collectTrace());

            PoseStackDebugger.log("EMPTY READ", sb.toString());
        }
    }

    @Inject(method = "pushPose", at = @At("TAIL"))
    private void posestackdebugger$onPushPoseTail(CallbackInfo ci) {
        if (!posestackdebugger$shouldTrack()) return;
        if (posestackdebugger$depth > 64) {
            StringBuilder sb = new StringBuilder();
            sb.append("=== POSESTACK OVERFLOW WARNING ===\n");
            sb.append("pushPose() depth abnormally high: ").append(posestackdebugger$depth).append("\n");
            sb.append("Stack trace:\n");
            sb.append(posestackdebugger$collectTrace());

            PoseStackDebugger.log("OVERFLOW WARNING", sb.toString());
        }
    }
}