package levelGenerators.custom;

import java.util.Random;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;

public class LevelGenerator implements MarioLevelGenerator {
    private static final int SAFE_EDGE_WIDTH = 6;
    private static final int MIN_SECTION_WIDTH = 5;
    private static final int GAP_WIDTH = 2;
    private static final int FINISH_WIDTH = 16;
    private final Random random;

    public LevelGenerator() {
        this(new Random());
    }

    public LevelGenerator(long seed) {
        this(new Random(seed));
    }

    private LevelGenerator(Random random) {
        this.random = random;
    }

    private void fillColumn(MarioLevelModel model, int x, int groundY) {
        for (int y = groundY; y < model.getHeight(); y++) {
            model.setBlock(x, y, MarioLevelModel.GROUND);
        }
    }

    private void fillFlat(MarioLevelModel model, int start, int end, int groundY) {
        for (int x = start; x < end; x++) {
            fillColumn(model, x, groundY);
        }
    }

    private void generateGap(MarioLevelModel model, int start, int width, int groundY) {
        int gapStart = start + (width - GAP_WIDTH) / 2;
        fillFlat(model, start, gapStart, groundY);
        fillFlat(model, gapStart + GAP_WIDTH, start + width, groundY);
    }

    private void generateHill(MarioLevelModel model, int start, int width, int groundY) {
        int rise = 2 + random.nextInt(2);
        int hillWidth = width / 2;
        int hillStart = start + (width - hillWidth) / 2;
        for (int x = start; x < start + width; x++) {
            int height = x >= hillStart && x < hillStart + hillWidth ? rise : 0;
            fillColumn(model, x, groundY - height);
        }
    }

    private void placeRewards(MarioLevelModel model, int start, int width, int groundY) {
        int brickY = groundY - 4;
        int middleX = start + width / 2;
        boolean hasPowerUp = width < 5 || random.nextBoolean();
        for (int x = start; x < start + width; x++) {
            char brick = hasPowerUp && x == middleX
                    ? MarioLevelModel.SPECIAL_QUESTION_BLOCK : MarioLevelModel.NORMAL_BRICK;
            model.setBlock(x, brickY, brick);
        }
        model.setBlock(middleX, brickY - 1, MarioLevelModel.COIN);
    }

    private boolean decorateFlat(MarioLevelModel model, int start, int width, int groundY,
                                 double progress, boolean followsLongRow) {
        if (width >= 6 && random.nextDouble() < 0.12 + 0.32 * progress) {
            int pipeX = start + 2 + random.nextInt(width - 5);
            int height = progress >= 0.5 && random.nextBoolean() ? 2 : 1;
            for (int x = pipeX; x < pipeX + 2; x++) {
                for (int y = groundY - height; y < groundY; y++) {
                    model.setBlock(x, y, MarioLevelModel.PIPE);
                }
            }
            model.setBlock(pipeX, groundY - height - 1, MarioLevelModel.COIN);
            return false;
        }

        int rowWidth = width - 2;
        placeRewards(model, start + 1, rowWidth, groundY);
        if (followsLongRow && groundY >= 7 && random.nextBoolean()) {
            for (int x = start + 1; x < start + 4; x++) {
                model.setBlock(x, groundY - 7, MarioLevelModel.NORMAL_BRICK);
            }
        }
        return rowWidth >= 5;
    }

    private void generateEnemies(MarioLevelModel model, int start, int width, int groundY, double progress) {
        fillFlat(model, start, start + width, groundY);
        // Leave both section edges clear and keep at least one tile between Goombas.
        for (int x = start + 1; x < start + width - 1; x++) {
            if (random.nextDouble() < 0.18 + 0.24 * progress) {
                model.setBlock(x, groundY - 1, MarioLevelModel.GOOMBA);
                x++;
            }
        }
    }

    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        int width = model.getWidth();
        int groundY = model.getHeight() - 2;
        if (width < 3 || groundY < 1) {
            throw new IllegalArgumentException("The level needs at least 3 columns and 3 rows.");
        }

        model.clearMap();
        int finish = Math.max(0, width - FINISH_WIDTH);
        int x = Math.min(SAFE_EDGE_WIDTH, finish);
        fillFlat(model, 0, x, groundY);

        boolean previousSectionHadLongRow = false;
        while (groundY > 3 && finish - x >= MIN_SECTION_WIDTH) {
            double progress = (double) (x - SAFE_EDGE_WIDTH) / (finish - SAFE_EDGE_WIDTH);
            int extraWidth = Math.min(2, (int) (progress * 3));
            int sectionWidth = Math.min(MIN_SECTION_WIDTH + extraWidth + random.nextInt(3), finish - x);
            boolean hasLongRow = false;
            // One of the five choices produces hills (20%).
            switch (random.nextInt(5)) {
                case 0:
                case 4:
                    fillFlat(model, x, x + sectionWidth, groundY);
                    hasLongRow = decorateFlat(model, x, sectionWidth, groundY, progress, previousSectionHadLongRow);
                    break;
                case 1:
                    generateGap(model, x, sectionWidth, groundY);
                    break;
                case 2:
                    generateHill(model, x, sectionWidth, groundY);
                    break;
                case 3:
                    generateEnemies(model, x, sectionWidth, groundY, progress);
                    break;
                default:
                    throw new AssertionError("Unexpected section type");
            }
            previousSectionHadLongRow = hasLongRow;
            x += sectionWidth;
        }

        fillFlat(model, x, width, groundY);
        if (groundY >= 5 && finish >= SAFE_EDGE_WIDTH) {
            placeRewards(model, 1, SAFE_EDGE_WIDTH - 2, groundY);
        }
        model.setBlock(width == 3 ? 0 : 1, groundY - 1, MarioLevelModel.MARIO_START);
        int exitX = width - 2;
        int landingWidth = Math.min(5, Math.max(0, exitX - 4));
        int crestX = exitX - landingWidth - 1;
        int stairHeight = Math.min(7, Math.min(groundY - 1, Math.max(0, crestX - 2)));
        for (int column = 0; column <= stairHeight && stairHeight > 0; column++) {
            int stairX = crestX - stairHeight + column;
            int height = Math.min(column + 1, stairHeight);
            for (int y = groundY - height; y < groundY; y++) {
                model.setBlock(stairX, y, MarioLevelModel.PYRAMID_BLOCK);
            }
        }
        model.setBlock(exitX, groundY - 1, MarioLevelModel.MARIO_EXIT);
        return model.getMap();
    }

    @Override
    public String getGeneratorName() {
        return "RandomLevelGenerator";
    }
}
