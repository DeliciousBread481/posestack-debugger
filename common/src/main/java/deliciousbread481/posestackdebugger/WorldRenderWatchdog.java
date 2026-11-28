package deliciousbread481.posestackdebugger;

import com.mojang.blaze3d.vertex.PoseStack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class WorldRenderWatchdog {

    private static PoseStack worldStack;
    private static int baseline = -1;
    private static int lastStageDepth = -1;
    private static String lastStage = "ENTER";

    private static final Deque<Ctx> ctxStack = new ArrayDeque<>();

    private record Ctx(String name, int depth) {}

    private WorldRenderWatchdog() {}

    public static void onRenderLevelPre(PoseStack ps) {
        worldStack = ps;
        baseline = PoseStackDebugger.depthOf(ps);
        lastStageDepth = baseline;
        lastStage = "ENTER";
        ctxStack.clear();
    }

    public static void onStage(String stage) {
        if (worldStack == null) return;
        int now = PoseStackDebugger.depthOf(worldStack);
        if (now != lastStageDepth) {
            report("STAGE IMBALANCE",
                    "阶段 " + lastStage + " -> " + stage + " 之间发生泄漏",
                    lastStageDepth, now);
        }
        lastStageDepth = now;
        lastStage = stage;
    }

    public static void reportFinalCheck(PoseStack ps, int depth) {
        if (worldStack == null) worldStack = ps;
        report("WORLD IMBALANCE", "checkPoseStack 发现残留 (深度=" + depth + ")",
                lastStageDepth, depth);
        dumpRemainingCtx();
    }

    public static void pushCtx(String name, PoseStack ps) {
        ctxStack.push(new Ctx(name, PoseStackDebugger.depthOf(ps)));
    }

    public static void popCtx(String name, PoseStack ps) {
        int now = PoseStackDebugger.depthOf(ps);
        Ctx c = ctxStack.isEmpty() ? null : ctxStack.pop();
        int before = c == null ? -1 : c.depth();
        if (before >= 0 && now != before) {
            report("RENDERER IMBALANCE",
                    name + " 渲染期间深度变化", before, now);
        }
    }

    private static void dumpRemainingCtx() {
        if (ctxStack.isEmpty()) return;
        StringBuilder sb = new StringBuilder("未正常返回的渲染上下文（渲染器抛异常嫌疑）:\n");
        for (Ctx c : ctxStack) {
            sb.append("  ").append(c.name()).append(" 进入深度=").append(c.depth()).append('\n');
        }
        PoseStackDebugger.log("LEAKED CTX", sb.toString());
    }

    private static void report(String type, String where, int before, int now) {
        StringBuilder sb = new StringBuilder();
        sb.append(where)
          .append(" | 深度 ").append(before).append(" -> ").append(now)
          .append(" (baseline=").append(baseline).append(", lastStage=").append(lastStage).append(")\n");
        if (worldStack instanceof RemainingOwnersAccess acc) {
            List<String> owners = acc.posestackdebugger$remainingOwners();
            if (!owners.isEmpty()) {
                sb.append("残留 push 调用方（未被 pop 的即为元凶）:\n");
                for (String owner : owners) {
                    sb.append("  ").append(owner).append('\n');
                }
            }
        }
        PoseStackDebugger.log(type, sb.toString());
    }
}