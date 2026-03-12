package edu.hitsz.application;

/**
 * 普通难度游戏类
 * 特点：
 * - 敌机数量适中
 * - 敌机血量适中，速度适中
 * - 英雄机射击周期适中
 * - Boss出现分数阈值适中
 * - Boss血量适中
 * - 随着游戏时长增加而提升难度
 */
public class NormalGame extends GameTemplate {

    public NormalGame(String difficulty, boolean soundEnabled) {
        super(difficulty, soundEnabled);
    }

    @Override
    protected void initializeGameParameters() {
        // 普通难度参数设置
        this.enemyMaxNumber = 7;  // 敌机最大数量适中
        this.cycleDuration = 600;  // 敌机产生周期适中
        this.eliteProbability = 0.3;  // 精英敌机概率适中
        this.elitePlusProbability = 0.15;  // 超级精英敌机概率适中
        this.bossScoreThreshold = 500;  // Boss出现分数阈值适中
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 5;  // 最多5个敌机
    }

    @Override
    protected EnemyConfig getEnemyConfig() {
        return new EnemyConfig(
                40,  // mobHp: 普通敌机血量适中
                11,  // mobSpeedY: 普通敌机速度适中
                50,  // eliteHp: 精英敌机血量适中
                9,  // eliteBaseSpeedY: 精英敌机速度适中
                90, // elitePlusHp: 超级精英敌机血量适中
                8    // elitePlusBaseSpeedY: 超级精英敌机速度适中
        );
    }

    @Override
    protected int getHeroShootCycle() {
        return 190;  // 英雄机射击周期适中
    }

    @Override
    protected int getBossScoreThreshold() {
        return 500;  // Boss出现分数阈值适中
    }

    @Override
    protected int getBossHp() {
        return 2500;  // Boss血量适中
    }

    @Override
    protected void updateDifficulty() {
        // 普通难度随着时间增加而提升难度
        // 动态调整敌机产生频率
        if (time > 30000) {  // 30秒后开始增加难度
            this.cycleDuration = Math.max(400, 600 - time / 100);  // 敌机产生频率增加
        }
        
        // 动态调整敌机最大数量
        if (time > 60000) {  // 60秒后增加敌机数量
            this.enemyMaxNumber = Math.min(7, 5 + time / 30000);  // 最多7个敌机
        }
    }
}


