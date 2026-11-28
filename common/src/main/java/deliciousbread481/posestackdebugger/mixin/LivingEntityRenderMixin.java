package deliciousbread481.posestackdebugger.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import deliciousbread481.posestackdebugger.PoseStackDebugger;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRenderMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void posestackdebugger$pre(LivingEntity entity, float yaw, float pt,
                                       PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        PoseStackDebugger.onRenderLivingPre(ps, entity);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void posestackdebugger$post(LivingEntity entity, float yaw, float pt,
                                        PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        PoseStackDebugger.onRenderLivingPost(ps, entity);
    }
}