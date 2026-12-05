package com.playsensor.app.level;

public class LevelFactory {

    public static LevelConfig getLevel(int levelNumber) {
        switch (levelNumber) {
            case 1:
                return createLevel1();
            case 2:
                return createLevel2();
            case 3:
                return createLevel3();
            case 4:
                return createLevel4();
            case 5:
                return createLevel5();
            default:
                return createLevel1();
        }
    }

    private static LevelConfig createLevel1() {
        LevelConfig level = new LevelConfig(1, "Level1-removebg-preview.png", 205f, 65f);

        // Outer wooden boundaries
        level.addWall(0, 0, 168, 375);
        level.addWall(498, 0, 168, 375);
        level.addWall(168, 0, 330, 35);
        level.addWall(168, 342, 330, 33);

        // Inner horizontal maze walls
        level.addWall(168, 115, 232, 16);
        level.addWall(250, 227, 248, 16);
        level.addWall(195, 328, 245, 16);

        // Goal hole
        level.setGoalHole(460f, 300f, 16f);

        return level;
    }

    private static LevelConfig createLevel2() {
        LevelConfig level = new LevelConfig(2, "Level2-removebg-preview.png", 205f, 65f);

        level.addWall(0, 0, 168, 375);
        level.addWall(498, 0, 168, 375);
        level.addWall(168, 0, 330, 35);
        level.addWall(168, 342, 330, 33);

        level.addWall(168, 115, 232, 16);
        level.addWall(250, 227, 248, 16);
        level.addWall(195, 328, 245, 16);

        // 1 Hazard hole
        level.addHazardHole(225f, 134f, 15f);

        level.setGoalHole(460f, 300f, 16f);
        return level;
    }

    private static LevelConfig createLevel3() {
        LevelConfig level = new LevelConfig(3, "Level3-removebg-preview.png", 205f, 65f);

        level.addWall(0, 0, 168, 375);
        level.addWall(498, 0, 168, 375);
        level.addWall(168, 0, 330, 35);
        level.addWall(168, 342, 330, 33);

        level.addWall(168, 115, 232, 16);
        level.addWall(250, 227, 248, 16);
        level.addWall(195, 328, 245, 16);

        // 2 Hazard holes
        level.addHazardHole(245f, 146f, 15f);
        level.addHazardHole(445f, 302f, 15f);

        level.setGoalHole(460f, 300f, 16f);
        return level;
    }

    private static LevelConfig createLevel4() {
        LevelConfig level = new LevelConfig(4, "Level4-removebg-preview.png", 205f, 65f);

        level.addWall(0, 0, 168, 375);
        level.addWall(498, 0, 168, 375);
        level.addWall(168, 0, 330, 35);
        level.addWall(168, 342, 330, 33);

        level.addWall(168, 115, 232, 16);
        level.addWall(250, 227, 248, 16);
        level.addWall(195, 328, 245, 16);

        // 5 Hazard holes
        level.addHazardHole(185f, 314f, 15f);
        level.addHazardHole(245f, 146f, 15f);
        level.addHazardHole(225f, 50f, 15f);
        level.addHazardHole(425f, 302f, 15f);
        level.addHazardHole(455f, 302f, 15f);

        level.setGoalHole(460f, 300f, 16f);
        return level;
    }

    private static LevelConfig createLevel5() {
        LevelConfig level = new LevelConfig(5, "Level5-removebg-preview.png", 205f, 65f);

        level.addWall(0, 0, 168, 375);
        level.addWall(498, 0, 168, 375);
        level.addWall(168, 0, 330, 35);
        level.addWall(168, 342, 330, 33);

        level.addWall(168, 115, 232, 16);
        level.addWall(250, 227, 248, 16);
        level.addWall(195, 328, 245, 16);

        // 6 Hazard holes
        level.addHazardHole(185f, 314f, 15f);
        level.addHazardHole(415f, 290f, 15f);
        level.addHazardHole(445f, 302f, 15f);
        level.addHazardHole(435f, 242f, 15f);
        level.addHazardHole(455f, 110f, 15f);
        level.addHazardHole(455f, 62f, 15f);

        level.setGoalHole(460f, 300f, 16f);
        return level;
    }
}
