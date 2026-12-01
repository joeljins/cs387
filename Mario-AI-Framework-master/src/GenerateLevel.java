import engine.helper.GameStatus;
import engine.core.MarioGame;
import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

public class GenerateLevel {
    public static void printResults(MarioResult result) {
        System.out.println("****************************************************************");
        System.out.println("Game Status: " + result.getGameStatus().toString() +
                " Percentage Completion: " + result.getCompletionPercentage());
        System.out.println("Lives: " + result.getCurrentLives() + " Coins: " + result.getCurrentCoins() +
                " Remaining Time: " + (int) Math.ceil(result.getRemainingTime() / 1000f));
        System.out.println("Mario State: " + result.getMarioMode() +
                " (Mushrooms: " + result.getNumCollectedMushrooms() + " Fire Flowers: " + result.getNumCollectedFireflower() + ")");
        System.out.println("Total Kills: " + result.getKillsTotal() + " (Stomps: " + result.getKillsByStomp() +
                " Fireballs: " + result.getKillsByFire() + " Shells: " + result.getKillsByShell() +
                " Falls: " + result.getKillsByFall() + ")");
        System.out.println("Bricks: " + result.getNumDestroyedBricks() + " Jumps: " + result.getNumJumps() +
                " Max X Jump: " + result.getMaxXJump() + " Max Air Time: " + result.getMaxJumpAirTime());
        System.out.println("****************************************************************");
    }

    private static final int PLAY_TIME_SECONDS = 60;

    private static String generate(long seed) {
        MarioLevelGenerator generator = new levelGenerators.custom.LevelGenerator(seed);
        return generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(1000));
    }

    private static MarioResult testLevel(String level, boolean showGame) {
        return new MarioGame().runGame(
                new agents.robinBaumgarten.Agent(), level, PLAY_TIME_SECONDS, 0, showGame);
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--validate")) {
            int count = Integer.parseInt(args[1]);
            long firstSeed = Long.parseLong(args[2]);
            if (count <= 0) {
                throw new IllegalArgumentException("Validation requires a positive level count.");
            }

            int wins = 0;
            for (int i = 0; i < count; i++) {
                long seed = firstSeed + i;
                MarioResult result = testLevel(generate(seed), false);
                if (result.getGameStatus() == GameStatus.WIN) {
                    wins++;
                }
                System.out.printf("seed=%d status=%s completion=%.1f%%%n",
                        seed, result.getGameStatus(), 100 * result.getCompletionPercentage());
            }
            System.out.printf("Passed %d/%d levels%n", wins, count);
            if (wins != count) {
                System.exit(1);
            }
            return;
        }

        long seed = args.length == 0 ? new java.util.Random().nextLong() : Long.parseLong(args[0]);
        System.out.println("Seed: " + seed);
        printResults(testLevel(generate(seed), true));
    }
}
