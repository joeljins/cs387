package levelGenerators.custom;

import java.util.Random;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;


public class LevelGenerator implements MarioLevelGenerator {
    private final int GROUND_Y_LOCATION = 13;
    private final float GROUND_PROB = 0.4f;
    private final int OBSTACLES_LOCATION = 10;
    private final float OBSTACLES_PROB = 0.1f;
    private final int COLLECTIBLE_LOCATION = 3;
    private final float COLLECTIBLE_PROB = 0.05f;
    private final float ENMEY_PROB = 0.1f;
    private final int FLOOR_PADDING = 3;

    private Random random = new Random();


    public int generateFlatSection(MarioLevelModel model, int startX) {
        int groundHeight = model.getHeight() - 2;
        int width = random.nextInt(5) + 5;

        for (int x = startX; x < startX + width && x < model.getWidth(); x++) {
            for (int y = groundHeight; y < model.getHeight(); y++) {
                model.setBlock(x, y, MarioLevelModel.GROUND);
            }
        }
        return width;
    }

    public int generateGapSection(MarioLevelModel model, int startX) {
        int groundHeight = model.getHeight() - 2;
        int width = random.nextInt(5) + 5;
        int gapWidth = 2;

        for (int x = startX; x < startX + width && x < model.getWidth(); x++) {

            if (x >= startX + (width - gapWidth) / 2 &&
                x < startX + (width - gapWidth) / 2 + gapWidth) {
                continue;
            }

            for (int y = groundHeight; y < model.getHeight(); y++) {
                model.setBlock(x, y, MarioLevelModel.GROUND);
            }
        }

        return width;
    }

    public int generateHillSection(MarioLevelModel model, int startX) {
        int groundHeight = model.getHeight() - 2;
        int width = random.nextInt(5) + 5;
        int hillHeight = random.nextInt(3) + 2;
        int hillWidth = width / 2;

        for (int x = startX; x < startX + width && x < model.getWidth(); x++) {

            int currentGround = groundHeight;

            if (x >= startX + (width - hillWidth) / 2 &&
                x < startX + (width + hillWidth) / 2) {
                currentGround -= hillHeight;
            }

            for (int y = currentGround; y < model.getHeight(); y++) {
                model.setBlock(x, y, MarioLevelModel.GROUND);
            }
        }

        return width;
    }

    public int generateEnemySection(MarioLevelModel model, int startX) {
        int groundHeight = model.getHeight() - 2;
        int width = random.nextInt(5) + 5;

        // Generate flat ground
        for (int x = startX; x < startX + width && x < model.getWidth(); x++) {
            for (int y = groundHeight; y < model.getHeight(); y++) {
                model.setBlock(x, y, MarioLevelModel.GROUND);
            }

            // Randomly place enemies
            if (x > startX && random.nextDouble() < 0.3) {
                char enemy = MarioLevelModel.GOOMBA;
                model.setBlock(x, groundHeight - 1, enemy);
            }
        }

        return width;
    }


    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        model.clearMap();
        
        int x = 0;

        while (x < model.getWidth()) {
            int choice = random.nextInt(4);

        switch (choice) {
            case 0:
                x += generateFlatSection(model, x);
                break;
            case 1:
                x += generateGapSection(model, x);
                break;
            case 2:
                x += generateHillSection(model, x);
                break;
            case 3:
                x += generateEnemySection(model, x);
                break;
        }
        }
        model.setBlock(model.getWidth() - 2,
               model.getHeight() - 3,
               MarioLevelModel.MARIO_EXIT);
        return model.getMap();
    }

    @Override
    public String getGeneratorName() {
        return "RandomLevelGenerator";
    }

}
