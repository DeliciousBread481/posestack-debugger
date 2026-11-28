package deliciousbread481.posestackdebugger.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import deliciousbread481.posestackdebugger.WorldRenderWatchdog;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private <E extends BlockEntity> void posestackdebugger$pre(E be, float pt, PoseStack ps,
            MultiBufferSource buf, CallbackInfo ci) {
        WorldRenderWatchdog.pushCtx("blockentity:" + be.getClass().getName(), ps);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private <E extends BlockEntity> void posestackdebugger$post(E be, float pt, PoseStack ps,
            MultiBufferSource buf, CallbackInfo ci) {
        WorldRenderWatchdog.popCtx("blockentity:" + be.getClass().getName(), ps);
    }
}