package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.prop.AbstractProp;
import edu.hitsz.factory.enemy.UnifiedEnemyFactory;
import edu.hitsz.dao.FileScoreDaoImpl;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreRecord;
import edu.hitsz.prop.BombProp;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

/**
 * 游戏模板抽象类，定义游戏的基本框架
 * 使用模板模式，子类可以重写特定方法来定制不同难度
 *
 * @author hitsz
 */
public abstract class GameTemplate extends JPanel {

    protected int backGroundTop = 0;
    protected final BufferedImage backgroundImage;

    /** Scheduled 线程池，用于任务调度 */
    protected final ScheduledExecutorService executorService;

    /** 时间间隔(ms)，控制刷新频率 */
    protected int timeInterval = 40;

    protected final HeroAircraft heroAircraft;
    protected final List<AbstractAircraft> enemyAircraft;
    protected final List<BaseBullet> heroBullets;
    protected final List<BaseBullet> enemyBullets;
    protected final List<AbstractProp> props;

    /** 屏幕中出现的敌机最大数量 */
    protected int enemyMaxNumber;

    /** 当前得分 */
    protected int score = 0;

    /** 当前时刻 */
    protected int time = 0;

    /** 周期（ms)，指示子弹的发射、敌机的产生频率 */
    protected int cycleDuration;
    protected int cycleTime = 0;

    protected double eliteProbability;
    protected double elitePlusProbability;
    protected boolean bossExists = false;
    protected int bossScoreThreshold;

    // 统一敌机工厂（内聚随机生成能力）
    protected final UnifiedEnemyFactory enemyFactory;

    /** 得分数据访问对象 */
    protected final ScoreDao scoreDao;

    /** 游戏结束标志 */
    protected boolean gameOverFlag = false;

    protected final String difficulty;
    protected final boolean soundEnabled;

    protected MusicThread bgmThread;
    protected MusicThread bossBgmThread;

    public GameTemplate(String difficulty, boolean soundEnabled) {
        this.difficulty = difficulty;
        this.soundEnabled = soundEnabled;

        // 设置背景图片
        this.backgroundImage = getBackgroundImage();

        // 初始化游戏参数
        initializeGameParameters();

        heroAircraft = HeroAircraft.getInstance();
        // 设置英雄机射击周期
        heroAircraft.setShootCycle(getHeroShootCycle());

        enemyAircraft = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        props = new LinkedList<>();

        // 初始化 DAO
        scoreDao = new FileScoreDaoImpl("ranklist_db/scores.dat");

        // 初始化统一敌机工厂并启用随机模式
        EnemyConfig config = getEnemyConfig();
        enemyFactory = new UnifiedEnemyFactory()
                .configMob(config.mobHp, config.mobSpeedY)
                .configElite(config.eliteHp, config.eliteBaseSpeedY)
                .configElitePlus(config.elitePlusHp, config.elitePlusBaseSpeedY)
                .enableRandom(eliteProbability, elitePlusProbability);

        if (soundEnabled) {
            bgmThread = new MusicThread("bgm.wav");
            bgmThread.setLoop(true);
            bgmThread.start();
        }

        /* Scheduled 线程池，用于定时任务调度 */
        this.executorService = new ScheduledThreadPoolExecutor(1, r -> {
            Thread t = new Thread(r, "game-action-" + System.currentTimeMillis());
            t.setDaemon(true);
            return t;
        });

        // 启动英雄机鼠标监听
        new HeroController(this, heroAircraft);
    }

    /** 模板方法：初始化游戏参数（子类必须实现） */
    protected abstract void initializeGameParameters();

    /** 获取背景图片（子类可重写） */
    protected BufferedImage getBackgroundImage() {
        switch (difficulty) {
            case "Easy":
                return ImageManager.BACKGROUND_IMAGE_EASY;
            case "Hard":
                return ImageManager.BACKGROUND_IMAGE_HARD;
            case "Normal":
            default:
                return ImageManager.BACKGROUND_IMAGE_NORMAL;
        }
    }

    protected abstract int getEnemyMaxNumber();
    protected abstract EnemyConfig getEnemyConfig();
    protected abstract int getHeroShootCycle();
    protected abstract int getBossScoreThreshold();
    protected abstract int getBossHp();

    /** 更新游戏难度（可被子类重写） */
    protected void updateDifficulty() {
        // 默认不做变化
    }

    /** 模板方法：游戏启动入口 */
    public final void action() {
        Runnable task = () -> {
            time += timeInterval;

            if (timeCountAndNewCycleJudge()) {
                System.out.println(time);

                updateDifficulty();

                // Boss 生成逻辑
                if (!bossExists && score >= bossScoreThreshold) {
                    enemyFactory.disableRandom();
                    enemyAircraft.add(
                            enemyFactory
                                    .setType(edu.hitsz.factory.enemy.EnemyType.BOSS)
                                    .configBoss(getBossHp(), 5)
                                    .createEnemy());
                    enemyFactory.enableRandom(eliteProbability, elitePlusProbability);
                    bossExists = true;

                    bossScoreThreshold += 1000;

                    if (soundEnabled) {
                        if (bgmThread != null) {
                            bgmThread.stopMusic();
                        }
                        bossBgmThread = new MusicThread("bgm_boss.wav");
                        bossBgmThread.setLoop(true);
                        bossBgmThread.start();
                    }
                    System.out.println("A boss is coming!");
                }
                // 普通敌机生成逻辑
                else if (enemyAircraft.size() < enemyMaxNumber && !bossExists) {
                    eliteProbability = Math.min(0.4, 0.2 + time / 60000.0);
                    elitePlusProbability = Math.min(0.2, 0.1 + time / 120000.0);
                    enemyFactory.setEliteProbability(eliteProbability);
                    enemyFactory.setElitePlusProbability(elitePlusProbability);
                    enemyAircraft.add(enemyFactory.createEnemy());
                }
            }

            shootAction();
            bulletsMoveAction();
            aircraftMoveAction();
            propsMoveAction();
            crashCheckAction();
            postProcessAction();

            repaint();

            // 英雄机死亡 → 游戏结束
            if (heroAircraft.getHp() <= 0) {
                executorService.shutdown();
                gameOverFlag = true;

                if (soundEnabled) {
                    if (bgmThread != null) bgmThread.stopMusic();
                    if (bossBgmThread != null) bossBgmThread.stopMusic();
                    new MusicThread("game_over.wav").start();
                }

                System.out.println("Game Over!");
                handleGameOver();
            }
        };

        executorService.scheduleWithFixedDelay(task, timeInterval, timeInterval, TimeUnit.MILLISECONDS);
    }

    private void handleGameOver() {
        String playerName = JOptionPane.showInputDialog(this, "游戏结束! 请输入你的名字:", "匿名玩家");
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "匿名玩家";
        }

        ScoreRecord record = new ScoreRecord(playerName, this.score, this.difficulty);
        scoreDao.addScore(record);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            frame.getContentPane().removeAll();
            Score scorePanel = new Score(this.difficulty);
            frame.add(scorePanel);
            frame.revalidate();
            frame.repaint();
        });

        List<ScoreRecord> scores = scoreDao.getAllScores();
        Collections.sort(scores);
        System.out.println("***************** 得分排行榜 *****************");
        for (int i = 0; i < scores.size(); i++) {
            ScoreRecord r = scores.get(i);
            System.out.printf("第 %d 名: %s，%d，%s%n",
                    i + 1, r.getPlayerName(), r.getScore(), r.getFormattedTime());
        }
        System.out.println("*******************************************");

        if (soundEnabled) {
            if (bgmThread != null) bgmThread.stopMusic();
            if (bossBgmThread != null) bossBgmThread.stopMusic();
        }
    }

    private boolean timeCountAndNewCycleJudge() {
        cycleTime += timeInterval;
        if (cycleTime >= cycleDuration) {
            cycleTime %= cycleDuration;
            return true;
        }
        return false;
    }

    private void shootAction() {
        for (AbstractAircraft enemyAircraft : enemyAircraft) {
            if (enemyAircraft instanceof EliteEnemy ||
                    enemyAircraft instanceof ElitePlusEnemy ||
                    enemyAircraft instanceof BossEnemy) {
                if (enemyAircraft.updateShootTimer(timeInterval)) {
                    enemyBullets.addAll(enemyAircraft.shoot());
                }
            }
        }

        if (heroAircraft.updateShootTimer(timeInterval)) {
            heroBullets.addAll(heroAircraft.shoot());
        }
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) bullet.forward();
        for (BaseBullet bullet : enemyBullets) bullet.forward();
    }

    private void aircraftMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircraft) enemyAircraft.forward();
    }

    private void propsMoveAction() {
        for (AbstractProp prop : props) prop.forward();
    }

    private void crashCheckAction() {
        // 敌机子弹击中英雄机
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) continue;
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
            }
        }

        // 英雄子弹击中敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) continue;
            for (AbstractAircraft enemyAircraft : enemyAircraft) {
                if (enemyAircraft.notValid()) continue;

                if (enemyAircraft.crash(bullet)) {
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();

                    if (soundEnabled) new MusicThread("bullet_hit.wav").start();

                    if (enemyAircraft.notValid()) {
                        if (enemyAircraft instanceof AbstractEnemy) {
                            AbstractEnemy enemy = (AbstractEnemy) enemyAircraft;
                            score += enemy.getScore();
                            props.addAll(enemy.mayDrop());

                            if (enemy instanceof BossEnemy) {
                                bossExists = false;
                                bossScoreThreshold += 500;

                                if (soundEnabled) {
                                    if (bossBgmThread != null) bossBgmThread.stopMusic();
                                    bgmThread = new MusicThread("bgm.wav");
                                    bgmThread.setLoop(true);
                                    bgmThread.start();
                                }
                                System.out.println("Boss has been defeated!");
                            }
                        }
                    }
                }

                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    heroAircraft.decreaseHp(Integer.MAX_VALUE);
                }
            }
        }

        // 英雄机获得道具
        for (AbstractProp prop : props) {
            if (prop.notValid()) continue;

            if (heroAircraft.crash(prop)) {
                if (soundEnabled) {
                    if (prop instanceof BombProp) {
                        new MusicThread("bomb_explosion.wav").start();
                    } else {
                        new MusicThread("get_supply.wav").start();
                    }
                }

                if (prop instanceof BombProp) {
                    BombProp bomb = (BombProp) prop;
                    for (AbstractAircraft enemy : enemyAircraft) {
                        if (!(enemy instanceof BossEnemy)) bomb.addObserver(enemy);
                    }
                    for (BaseBullet bullet : enemyBullets) bomb.addObserver(bullet);
                    bomb.effect(heroAircraft);

                    int bombScore = 0;
                    for (AbstractAircraft enemy : enemyAircraft) {
                        if (enemy.notValid() && !(enemy instanceof BossEnemy)) {
                            bombScore += ((AbstractEnemy) enemy).getScore();
                        }
                    }
                    score += bombScore;
                } else {
                    prop.effect(heroAircraft);
                }
                prop.vanish();
            }
        }
    }

    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircraft.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.drawImage(backgroundImage, 0, this.backGroundTop - Main.WINDOW_HEIGHT, null);
        g.drawImage(backgroundImage, 0, this.backGroundTop, null);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        paintImageWithPositionRevised(g, enemyBullets);
        paintImageWithPositionRevised(g, heroBullets);
        paintImageWithPositionRevised(g, enemyAircraft);
        paintImageWithPositionRevised(g, props);

        g.drawImage(ImageManager.HERO_IMAGE,
                heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2, null);

        paintScoreAndLife(g);
    }

    private void paintImageWithPositionRevised(Graphics g, List<? extends AbstractFlyingObject> objects) {
        if (objects.isEmpty()) return;
        List<? extends AbstractFlyingObject> snapshot;
        synchronized (objects) {
            snapshot = new ArrayList<>(objects);
        }
        for (AbstractFlyingObject object : snapshot) {
            BufferedImage image = object.getImage();
            if (image == null) continue;
            g.drawImage(image, object.getLocationX() - image.getWidth() / 2,
                    object.getLocationY() - image.getHeight() / 2, null);
        }
    }

    private void paintScoreAndLife(Graphics g) {
        int x = 10;
        int y = 25;
        g.setColor(new Color(16711680));
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("SCORE:" + this.score, x, y);
        y += 20;
        g.drawString("LIFE:" + this.heroAircraft.getHp(), x, y);
    }

    /** 敌机配置类 */
    protected static class EnemyConfig {
        public final int mobHp;
        public final int mobSpeedY;
        public final int eliteHp;
        public final int eliteBaseSpeedY;
        public final int elitePlusHp;
        public final int elitePlusBaseSpeedY;

        public EnemyConfig(int mobHp, int mobSpeedY,
                           int eliteHp, int eliteBaseSpeedY,
                           int elitePlusHp, int elitePlusBaseSpeedY) {
            this.mobHp = mobHp;
            this.mobSpeedY = mobSpeedY;
            this.eliteHp = eliteHp;
            this.eliteBaseSpeedY = eliteBaseSpeedY;
            this.elitePlusHp = elitePlusHp;
            this.elitePlusBaseSpeedY = elitePlusBaseSpeedY;
        }
    }
}
