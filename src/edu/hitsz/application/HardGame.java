package edu.hitsz.application;

/**
 * 困难难度游戏类
 * 特点：
 * - 敌机数量较多
 * - 敌机血量较高，速度较快
 * - 英雄机射击周期较长
 * - Boss出现分数阈值较高
 * - Boss血量较高
 * - 随着游戏时长增加而大幅提升难度
 */
public class HardGame extends GameTemplate {

    public HardGame(String difficulty, boolean soundEnabled) {
        super(difficulty, soundEnabled);
    }

    @Override
    protected void initializeGameParameters() {
        // 普通难度参数设置
        this.enemyMaxNumber = 10;  // 敌机最大数量适中
        this.cycleDuration = 400;  // 敌机产生周期适中
        this.eliteProbability = 0.5;  // 精英敌机概率适中
        this.elitePlusProbability = 0.3;  // 超级精英敌机概率适中
        this.bossScoreThreshold = 300;  // Boss出现分数阈值适中
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 7;  // 最多7个敌机
    }

    @Override
    protected EnemyConfig getEnemyConfig() {
        return new EnemyConfig(
                30,  // mobHp: 普通敌机血量较高
                12,  // mobSpeedY: 普通敌机速度较快
                60,  // eliteHp: 精英敌机血量较高
                12,  // eliteBaseSpeedY: 精英敌机速度较快
                100, // elitePlusHp: 超级精英敌机血量较高
                8   // elitePlusBaseSpeedY: 超级精英敌机速度较快
        );
    }

    @Override
    protected int getHeroShootCycle() {
        return 200;  // 英雄机射击周期较长，火力较弱
    }

    @Override
    protected int getBossScoreThreshold() {
        return 800;  // Boss出现分数阈值较高
    }

    @Override
    protected int getBossHp() {
        return 3500;  // Boss血量较高
    }

    @Override
    protected void updateDifficulty() {
        // 困难难度随着时间增加而大幅提升难度
        
        // 动态调整敌机产生频率
        if (time > 20000) {  // 20秒后开始增加难度
            this.cycleDuration = Math.max(200, 400 - time / 80);  // 敌机产生频率大幅增加
        }
        
        // 动态调整敌机最大数量
        if (time > 30000) {  // 30秒后增加敌机数量
            this.enemyMaxNumber = Math.min(10, 7 + time / 20000);  // 最多10个敌机
        }
        
        // 动态调整精英敌机概率
        if (time > 40000) {  // 40秒后增加精英敌机概率
            this.eliteProbability = Math.min(0.6, 0.4 + time / 200000.0);
            this.elitePlusProbability = Math.min(0.25, 0.15 + time / 400000.0);
        }
    }
}

