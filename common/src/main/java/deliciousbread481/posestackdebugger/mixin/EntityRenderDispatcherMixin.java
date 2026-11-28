package deliciousbread481.posestackdebugger.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import deliciousbread481.posestackdebugger.WorldRenderWatchdog;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void posestackdebugger$pre(Entity e, double x, double y, double z, float yaw,
                                       float pt, PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        WorldRenderWatchdog.pushCtx("entity:" + e.getType().toShortString()
                + "(" + e.getClass().getName() + ")", ps);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void posestackdebugger$post(Entity e, double x, double y, double z, float yaw,
                                        float pt, PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        WorldRenderWatchdog.popCtx("entity:" + e.getType().toShortString(), ps);
    }
}