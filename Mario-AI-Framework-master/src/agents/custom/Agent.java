package agents.custom;

import engine.core.MarioAgent;
import engine.core.MarioForwardModel;
import engine.core.MarioTimer;

public class Agent implements MarioAgent {
    private BT.Context ctx;
    private BT.Task root;

    @Override
    public void initialize(MarioForwardModel model, MarioTimer timer) {
        ctx = new BT.Context();
        ctx.model = model;
        ctx.lastY = model.getMarioFloatPos()[1];
        try { root = BTParser.parse("./src/agents/custom/bt.xml", ctx); }
        catch (Exception ex) { throw new RuntimeException(ex); }
    }

    @Override
    public boolean[] getActions(MarioForwardModel model, MarioTimer timer) {
        ctx.model = model;
        float y = model.getMarioFloatPos()[1];
        ctx.dy = y - ctx.lastY;      // > 0 while falling
        ctx.lastY = y;
        ctx.airFrames = model.isMarioOnGround() ? 0 : ctx.airFrames + 1;
        ctx.action = new boolean[5];
        ctx.waitedThisFrame = false;
        root.run();
        if (!ctx.waitedThisFrame) ctx.waitFrames = 0;   // wait streak broken
        return ctx.action;
    }

    @Override
    public String getAgentName() { return "BTAgent"; }
}