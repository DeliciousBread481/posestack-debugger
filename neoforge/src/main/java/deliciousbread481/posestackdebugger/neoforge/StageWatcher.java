package deliciousbread481.posestackdebugger.neoforge;

import deliciousbread481.posestackdebugger.PoseStackDebugger;
import deliciousbread481.posestackdebugger.WorldRenderWatchdog;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = PoseStackDebugger.MOD_ID)
public class StageWatcher {

    @SubscribeEvent
    public static void onStage(RenderLevelStageEvent e) {
        WorldRenderWatchdog.onStage(String.valueOf(e.getStage()));
    }
}