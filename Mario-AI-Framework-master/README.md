## Setup:
Set `Mario-AI-Framework-master` as the working directory.

#### Generator
In `Mario-AI-Framework-master/src/GenerateLevel.java`, make sure the generator used is `levelGenerators.custom.LevelGenerator()`, from our custom package. Running `GenerateLevel.java`, generates a level that the set agent plays.

#### Play and Experiment with Levels
In `Mario-AI-Framework-master/src/PlayLevel.java`, make sure ` getLevel()` has `"./levels/cs387/lvl-seed-<xx>.txt"` as the string parameter, `<xx>` is any of the levels from 00 to 19.

#### Third-party code and libraries
This project was built off of the examples from the original Mario-AI-Framework-master. No other third-party codes or libraries were used.

## Algorithm: Constructive Procedural Generation (Rule-Based Generation)

My level generator implements a constructive procedural generation algorithm. It creates Mario levels incrementally by dividing the level into smaller sections and applying predefined construction rules to each section.

The algorithm starts by creating a safe starting area and reserving space for the finishing area. It then generates sections of varying widths and randomly selects one of four terrain types: flat terrain, gaps, hills, or enemy sections. Each terrain type is generated using a dedicated method that follows specific construction rules.

The generator also incorporates progressive difficulty. As the player moves toward the end of the level, the probability of encountering enemies and pipes increases, and sections can become wider. Additionally, rewards such as coins, bricks, and question blocks are placed throughout the level.

Randomization allows the generator to produce different level layouts, while predefined rules maintain a consistent structure and help avoid unreasonable obstacle placement.

The generator also supports reproducibility through a random seed, allowing the same level to be generated again for testing.