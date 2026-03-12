package edu.hitsz.application;

/**
 * 简单难度游戏类
 * 特点：
 * - 敌机数量较少
 * - 敌机血量较低，速度较慢
 * - 英雄机射击周期较短
 * - Boss出现分数阈值较低
 * - Boss血量较低
 * - 无动态难度调整
 */
public class SimpleGame extends GameTemplate {

    public SimpleGame(String difficulty, boolean soundEnabled) {
        super(difficulty, soundEnabled);
    }

    @Override
    protected void initializeGameParameters() {
        // 简单难度参数设置
        this.enemyMaxNumber = 3;  // 敌机最大数量较少
        this.cycleDuration = 800;  // 敌机产生周期较长
        this.eliteProbability = 0.2;  // 精英敌机概率较低
        this.elitePlusProbability = 0.05;  // 超级精英敌机概率很低
        this.bossScoreThreshold = 800;  // Boss出现分数阈值较高
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 3;  // 最多3个敌机
    }

    @Override
    protected EnemyConfig getEnemyConfig() {
        return new EnemyConfig(
                20,  // mobHp: 普通敌机血量较低
                8,   // mobSpeedY: 普通敌机速度较慢
                30,  // eliteHp: 精英敌机血量较低
                6,   // eliteBaseSpeedY: 精英敌机速度较慢
                60,  // elitePlusHp: 超级精英敌机血量较低
                5    // elitePlusBaseSpeedY: 超级精英敌机速度较慢
        );
    }

    @Override
    protected int getHeroShootCycle() {
        return 180;  // 英雄机射击周期较短，火力更猛
    }

    @Override
    protected int getBossScoreThreshold() {
        return 300;  // Boss出现分数阈值较低
    }

    @Override
    protected int getBossHp() {
        return 1500;  // Boss血量较低
    }

    @Override
    protected void updateDifficulty() {
        // 简单难度不进行动态调整，保持稳定
        // 空实现
    }
}


