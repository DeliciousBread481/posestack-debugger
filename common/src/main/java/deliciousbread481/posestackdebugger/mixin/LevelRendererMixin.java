package deliciousbread481.posestackdebugger.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import deliciousbread481.posestackdebugger.PoseStackDebugger;
import deliciousbread481.posestackdebugger.WorldRenderWatchdog;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @WrapOperation(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    ordinal = 0
            )
    )
    private void posestackdebugger$grabStack(PoseStack ps, Operation<Void> original) {
        WorldRenderWatchdog.onRenderLevelPre(ps);
        original.call(ps);
    }

    @WrapOperation(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V"
            )
    )
    private void posestackdebugger$wrapCheck(LevelRenderer self, PoseStack ps, Operation<Void> original) {
        int depth = PoseStackDebugger.depthOf(ps);
        if (depth != 0) {
            WorldRenderWatchdog.reportFinalCheck(ps, depth);
        }
        original.call(self, ps);
    }
}