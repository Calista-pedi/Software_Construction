package edu.hitsz.dao;

import java.io.Serializable;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 得分记录类，用于存储玩家得分信息
 * 实现 Serializable 接口以支持对象序列化
 */
public class ScoreRecord implements Serializable, Comparable<ScoreRecord> {
    private static final long serialVersionUID = 2L; // 序列化版本号（更新版本以支持difficulty字段）

    private final String playerName;
    private final int score;
    private final String difficulty; // 游戏难度（可能为null表示旧数据）
    private final Date recordTime;

    public ScoreRecord(String playerName, int score, String difficulty) {
        this.playerName = playerName;
        this.score = score;
        this.difficulty = difficulty;
        this.recordTime = new Date();
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getScore() {
        return score;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(recordTime);
    }

    /**
     * 用于排序，按分数降序排列
     */
    @Override
    public int compareTo(ScoreRecord other) {
        return Integer.compare(other.score, this.score);
    }

    @Override
    public String toString() {
        return "Player: " + playerName + ", Score: " + score + ", Difficulty: " + difficulty + ", Time: " + getFormattedTime();
    }
}
