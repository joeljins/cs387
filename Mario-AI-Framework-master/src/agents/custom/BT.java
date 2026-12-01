package agents.custom;

import java.util.*;
import engine.core.MarioForwardModel;
import engine.helper.GameStatus;
import engine.helper.MarioActions;

public class BT {
    public enum Status { SUCCESS, FAILURE }

    public static class Context {
        public MarioForwardModel model;
        public boolean[] action = new boolean[5];
        public float lastY, dy;
        public int airFrames;
        public int waitFrames;
        public boolean waitedThisFrame;
        static final int WAIT_LIMIT = 90;
        static final int LAND_LOOKAHEAD = 3;
        static final int ENEMY_CLEAR = 3;
        static final int SHORT_JUMP = 4;

        int[][] scene() { return model.getScreenSceneObservation(1); }

        int tile(int dx, int dy) {
            int col = model.getMarioScreenTilePos()[0];
            int row = (int) ((model.getMarioFloatPos()[1] - 1) / 16);
            int[][] s = scene();
            int x = col + dx, y = row + dy;
            if (x < 0 || y < 0 || x >= s.length || y >= s[0].length) return 0;
            return s[x][y];
        }
        boolean solid(int dx, int dy) {
            int v = tile(dx, dy);
            return v != MarioForwardModel.OBS_NONE && v != MarioForwardModel.OBS_COIN;
        }
        boolean coin(int dx, int dy) { return tile(dx, dy) == MarioForwardModel.OBS_COIN; }
        void press(MarioActions a, boolean v) { action[a.getValue()] = v; }
    }

    public static abstract class Task {
        protected Context ctx;
        Task(Context c) { ctx = c; }
        public abstract Status run();
        public void addChild(Task t) { throw new UnsupportedOperationException(); }
    }

    public static abstract class Composite extends Task {
        protected List<Task> children = new ArrayList<>();
        Composite(Context c) { super(c); }
        @Override public void addChild(Task t) { children.add(t); }
        @Override public Status run() { return step(0); }
        protected abstract Status step(int i);
    }
    public static class Sequence extends Composite {
        public Sequence(Context c) { super(c); }
        protected Status step(int i) {
            if (i == children.size()) return Status.SUCCESS;
            return children.get(i).run() == Status.SUCCESS ? step(i + 1) : Status.FAILURE;
        }
    }
    public static class Selector extends Composite {
        public Selector(Context c) { super(c); }
        protected Status step(int i) {
            if (i == children.size()) return Status.FAILURE;
            return children.get(i).run() == Status.SUCCESS ? Status.SUCCESS : step(i + 1);
        }
    }

    public static abstract class Decorator extends Task {
        protected Task child;
        Decorator(Context c) { super(c); }
        @Override public void addChild(Task t) { child = t; }
    }
    public static class Inverter extends Decorator {
        public Inverter(Context c) { super(c); }
        public Status run() { return child.run() == Status.SUCCESS ? Status.FAILURE : Status.SUCCESS; }
    }
    public static class Succeeder extends Decorator {
        public Succeeder(Context c) { super(c); }
        public Status run() { child.run(); return Status.SUCCESS; }
    }

    static Status b(boolean v) { return v ? Status.SUCCESS : Status.FAILURE; }

    static boolean hostile(int t) { return (t >= MarioForwardModel.OBS_GOOMBA && t <= MarioForwardModel.OBS_ENEMY_FLOWER) || t == MarioForwardModel.OBS_SHELL; }

    static boolean stompable(int t) { return hostile(t) && t != MarioForwardModel.OBS_SPIKY && t != MarioForwardModel.OBS_SPIKY_WINGED && t != MarioForwardModel.OBS_ENEMY_FLOWER; }

    static boolean enemyIn(Context c, boolean stompOnly, float dxMin, float dxMax, float dyMin, float dyMax) {
        float[] m = c.model.getMarioFloatPos();
        float[] e = c.model.getEnemiesFloatPos();
        for (int i = 0; i + 2 < e.length; i += 3) {
            int t = (int) e[i];
            if (stompOnly ? !stompable(t) : !hostile(t)) continue;
            float dx = e[i + 1] - m[0], dy = e[i + 2] - m[1];
            if (dx >= dxMin && dx <= dxMax && dy >= dyMin && dy <= dyMax) return true;
        }
        return false;
    }

    static boolean coinIn(Context c, int dx0, int dx1, int dy0, int dy1) {
        for (int dx = dx0; dx <= dx1; dx++)
            for (int dy = dy0; dy <= dy1; dy++)
                if (c.coin(dx, dy)) return true;
        return false;
    }

    public static class EnemyAhead extends Task {
        public EnemyAhead(Context c) { super(c); }
        public Status run() { return b(enemyIn(ctx, true, 0, 48, -24, 16)); }
    }
    public static class EnemyBelow extends Task {
        public EnemyBelow(Context c) { super(c); }
        public Status run() { return b(enemyIn(ctx, true, -12, 24, 4, 64)); }
    }
    public static class InAir extends Task {
        public InAir(Context c) { super(c); }
        public Status run() { return b(!ctx.model.isMarioOnGround()); }
    }
    public static class OnGround extends Task {
        public OnGround(Context c) { super(c); }
        public Status run() { return b(ctx.model.isMarioOnGround()); }
    }
    public static class CanJump extends Task {
        public CanJump(Context c) { super(c); }
        public Status run() { return b(ctx.model.mayMarioJump()); }
    }
    public static class WallAhead extends Task {
        public WallAhead(Context c) { super(c); }
        public Status run() { return b(ctx.solid(1, 0) || ctx.solid(2, 0) || ctx.solid(2, -1)); }
    }
    public static class PitAhead extends Task {
        public PitAhead(Context c) { super(c); }
        public Status run() {
            for (int dy = 1; dy < 8; dy++)
                if (ctx.solid(1, dy)) return Status.FAILURE;
            return Status.SUCCESS;
        }
    }
    public static class EnemyAbove extends Task {
        public EnemyAbove(Context c) { super(c); }
        public Status run() { return b(enemyIn(ctx, false, -24, 24, -80, -16)); }
    }
    public static class WaitedTooLong extends Task {
        public WaitedTooLong(Context c) { super(c); }
        public Status run() { return b(ctx.waitFrames >= Context.WAIT_LIMIT); }
    }

    public static class JumpIsSafe extends Task {
        public JumpIsSafe(Context c) { super(c); }
        public Status run() {
            MarioForwardModel sim = ctx.model.clone();
            int modeBefore = sim.getMarioMode();
            boolean[] a = new boolean[5];
            a[MarioActions.RIGHT.getValue()] = true;
            for (int i = 0; i < 25; i++) {
                a[MarioActions.JUMP.getValue()] = i < Context.SHORT_JUMP;
                sim.advance(a);
                if (sim.getMarioMode() < modeBefore) return Status.FAILURE;
                if (sim.getGameStatus() == GameStatus.LOSE) return Status.FAILURE;
            }
            return Status.SUCCESS;
        }
    }
    public static class GroundAhead extends Task {
        public GroundAhead(Context c) { super(c); }
        public Status run() {
            for (int dy = 1; dy < 8; dy++)
                if (ctx.solid(Context.LAND_LOOKAHEAD, dy)) return Status.SUCCESS;
            return Status.FAILURE;
        }
    }
    public static class EnemyOverhead extends Task {
        public EnemyOverhead(Context c) { super(c); }
        public Status run() {
            return b(enemyIn(ctx, false, -16 * Context.ENEMY_CLEAR, 16 * Context.ENEMY_CLEAR, -80, -16));
        }
    }
    public static class ShortJumpBudget extends Task {
        public ShortJumpBudget(Context c) { super(c); }
        public Status run() { return b(ctx.airFrames < Context.SHORT_JUMP); }
    }
    public static class Falling extends Task {
        public Falling(Context c) { super(c); }
        public Status run() { return b(!ctx.model.isMarioOnGround() && ctx.model.getMarioFloatVelocity()[1] > 0); }
    }
    public static class OverGround extends Task {
        public OverGround(Context c) { super(c); }
        public Status run() {
            for (int dy = 1; dy <= 4; dy++)
                if (ctx.solid(0, dy)) return Status.SUCCESS;
            return Status.FAILURE;
        }
    }
    public static class CoinAbove extends Task {
        public CoinAbove(Context c) { super(c); }
        public Status run() { return b(coinIn(ctx, 0, 1, -5, -1)); }
    }
    public static class CoinAhead extends Task {
        public CoinAhead(Context c) { super(c); }
        public Status run() { return b(coinIn(ctx, 1, 7, -2, 2)); }
    }
    public static class CoinBehind extends Task {
        public CoinBehind(Context c) { super(c); }
        public Status run() { return b(coinIn(ctx, -7, -1, -1, 1)); }
    }
    public static class RisingWithJumpAvailable extends Task {
        public RisingWithJumpAvailable(Context c) { super(c); }
        public Status run() { return b(!ctx.model.isMarioOnGround() && ctx.model.getMarioCanJumpHigher()); }
    }

    public static class MoveRight extends Task {
        public MoveRight(Context c) { super(c); }
        public Status run() { ctx.press(MarioActions.RIGHT, true); ctx.press(MarioActions.LEFT, false); return Status.SUCCESS; }
    }
    public static class MoveLeft extends Task {
        public MoveLeft(Context c) { super(c); }
        public Status run() { ctx.press(MarioActions.LEFT, true); ctx.press(MarioActions.RIGHT, false); return Status.SUCCESS; }
    }
    public static class SpeedOn extends Task {
        public SpeedOn(Context c) { super(c); }
        public Status run() { ctx.press(MarioActions.SPEED, true); return Status.SUCCESS; }
    }
    public static class PressJump extends Task {
        public PressJump(Context c) { super(c); }
        public Status run() { ctx.press(MarioActions.JUMP, true); return Status.SUCCESS; }
    }
    public static class WaitAndCount extends Task {
        public WaitAndCount(Context c) { super(c); }
        public Status run() { ctx.waitFrames++; ctx.waitedThisFrame = true; return Status.SUCCESS; }
    }
    public static class Wait extends Task {
        public Wait(Context c) { super(c); }
        public Status run() { return Status.SUCCESS; }
    }

    public static Task makeLeaf(String name, Context c) {
        switch (name) {
            case "EnemyAhead": return new EnemyAhead(c);
            case "EnemyBelow": return new EnemyBelow(c);
            case "InAir": return new InAir(c);
            case "OnGround": return new OnGround(c);
            case "CanJump": return new CanJump(c);
            case "WallAhead": return new WallAhead(c);
            case "PitAhead": return new PitAhead(c);
            case "Falling": return new Falling(c);
            case "GroundAhead": return new GroundAhead(c);
            case "EnemyOverhead": return new EnemyOverhead(c);
            case "EnemyAbove": return new EnemyAbove(c);
            case "WaitedTooLong": return new WaitedTooLong(c);
            case "JumpIsSafe": return new JumpIsSafe(c);
            case "WaitAndCount": return new WaitAndCount(c);
            case "ShortJumpBudget": return new ShortJumpBudget(c);
            case "OverGround": return new OverGround(c);
            case "CoinAbove": return new CoinAbove(c);
            case "CoinAhead": return new CoinAhead(c);
            case "CoinBehind": return new CoinBehind(c);
            case "RisingWithJumpAvailable": return new RisingWithJumpAvailable(c);
            case "MoveRight": return new MoveRight(c);
            case "MoveLeft": return new MoveLeft(c);
            case "SpeedOn": return new SpeedOn(c);
            case "PressJump": return new PressJump(c);
            case "Wait": return new Wait(c);
            default: throw new IllegalArgumentException("Unknown task: " + name);
        }
    }
}