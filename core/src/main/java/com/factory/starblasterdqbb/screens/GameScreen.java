package com.factory.starblasterdqbb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.factory.starblasterdqbb.Constants;
import com.factory.starblasterdqbb.MainGame;

public class GameScreen implements Screen {

    // ── Inner data types ──────────────────────────────────────────────────────

    private static class EnemyShip {
        float baseX, baseY;
        int   type;           // 0-3 → enemy_ship1-4.png
        float fireTimer;
        Rectangle rect;
        boolean alive;

        EnemyShip(float bx, float by, int type, float initialDelay) {
            baseX = bx; baseY = by; this.type = type;
            fireTimer = initialDelay;
            rect  = new Rectangle(bx, by, Constants.ENEMY_SHIP_WIDTH, Constants.ENEMY_SHIP_HEIGHT);
            alive = true;
        }

        void updateRect(float offX, float offY) {
            rect.setPosition(baseX + offX, baseY - offY);
        }

        float getX(float offX) { return baseX + offX; }
        float getY(float offY) { return baseY - offY; }
    }

    private static class AsteroidData {
        float x, y, speedY;
        int   size;   // 0=big, 1=med, 2=small
        float sz;
        Rectangle rect;

        AsteroidData(float x, float y, float speedY, int size) {
            this.x = x; this.y = y; this.speedY = speedY; this.size = size;
            sz = (size == 0) ? Constants.ASTEROID_BIG_SIZE
               : (size == 1) ? Constants.ASTEROID_MED_SIZE
               :                Constants.ASTEROID_SMALL_SIZE;
            rect = new Rectangle(x, y, sz, sz);
        }

        void update(float delta) {
            y -= speedY * delta;
            rect.setPosition(x, y);
        }
    }

    private static class Explosion {
        float x, y, stateTime;
        Explosion(float x, float y) { this.x = x; this.y = y; stateTime = 0f; }
    }

    // ── Fields ────────────────────────────────────────────────────────────────

    private final MainGame game;
    final int sectorIndex;

    private OrthographicCamera camera;
    private StretchViewport     viewport;
    private Stage               hudStage;
    private AssetManager        manager;
    private BitmapFont          hudFont;
    private BitmapFont          bodyFont;

    // Textures (refs into manager — manager owns disposal)
    private Texture   bgTex;
    private Texture   playerTex;
    private Texture[] enemyTextures; // [4]
    private Texture   laserPlayerTex;
    private Texture   laserEnemyTex;
    private Texture[] asteroidTextures; // [3]
    private Animation<TextureRegion> explosionAnim;

    // Player
    private float     playerX, playerY;
    private Rectangle playerRect;
    private int       lives;
    private boolean   playerInvincible;
    private float     invincibleTimer;
    private float     blinkTimer;
    private boolean   blinkVisible;
    private float     shootTimer;

    // Scoring / currency
    private int   score;
    private int   starsThisRun;
    private int   totalStars;
    private boolean scoreMultActive;

    // Power-ups
    private boolean shieldActive;
    private float   shieldTimer;
    private boolean magnetActive;
    private float   magnetTimer;

    // Enemy formation
    private Array<EnemyShip> enemies;
    private float formationOffsetX;
    private float formationOffsetY;
    private float formationDirX;
    private float enemySpeed;
    private float enemyFireRate;

    // Lasers
    private Array<Rectangle> playerLasers;
    private Array<Rectangle> enemyLasers;

    // Asteroids (sector 0 only)
    private Array<AsteroidData> asteroids;
    private float asteroidSpawnTimer;

    // Explosions
    private Array<Explosion> explosions;

    // Game flow
    private boolean gameEnded;
    private boolean waveCleared;
    private float   waveTransitionTimer;

    // HUD references (updated each frame)
    private Label  scoreLabel;
    private Label  starsLabel;
    private Image[] heartImages;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameScreen(MainGame game, int sectorIndex) {
        this.game        = game;
        this.sectorIndex = sectorIndex;

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        prefs.putInteger(Constants.PREF_LAST_SECTOR, sectorIndex);
        prefs.flush();

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        hudStage = new Stage(
            new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT), game.batch);

        loadAssets(prefs);
        initState(prefs);
        buildHUD();
        setupInput();
    }

    // ── Asset loading ─────────────────────────────────────────────────────────

    private void loadAssets(Preferences prefs) {
        manager = new AssetManager();

        String[] bgs = {
            "backgrounds/bg_asteroid_belt.png",
            "backgrounds/bg_nebula.png",
            "backgrounds/bg_homeworld.png"
        };
        manager.load(bgs[sectorIndex],                   Texture.class);
        manager.load("sprites/player_ship.png",          Texture.class);
        manager.load("sprites/player_ship_alt.png",      Texture.class);
        manager.load("sprites/enemy_ship1.png",          Texture.class);
        manager.load("sprites/enemy_ship2.png",          Texture.class);
        manager.load("sprites/enemy_ship3.png",          Texture.class);
        manager.load("sprites/enemy_ship4.png",          Texture.class);
        manager.load("sprites/laser_player.png",         Texture.class);
        manager.load("sprites/laser_enemy.png",          Texture.class);
        manager.load("sprites/asteroid_big.png",         Texture.class);
        manager.load("sprites/asteroid_med.png",         Texture.class);
        manager.load("sprites/asteroid_small.png",       Texture.class);
        manager.load("sprites/effect_fire1.png",         Texture.class);
        manager.load("sprites/effect_fire2.png",         Texture.class);
        manager.load("sprites/icon_heart.png",           Texture.class);
        manager.load("sprites/icon_heart_empty.png",     Texture.class);
        manager.load("sprites/icon_star.png",            Texture.class);
        manager.load("sprites/button_round_blue.png",         Texture.class);
        manager.load("sprites/button_round_blue_pressed.png", Texture.class);
        manager.finishLoading();

        bgTex = manager.get(bgs[sectorIndex], Texture.class);

        int skin = prefs.getInteger(Constants.PREF_SKIN, 0);
        playerTex = manager.get(
            skin == 1 ? "sprites/player_ship_alt.png" : "sprites/player_ship.png", Texture.class);

        enemyTextures = new Texture[]{
            manager.get("sprites/enemy_ship1.png", Texture.class),
            manager.get("sprites/enemy_ship2.png", Texture.class),
            manager.get("sprites/enemy_ship3.png", Texture.class),
            manager.get("sprites/enemy_ship4.png", Texture.class)
        };

        laserPlayerTex = manager.get("sprites/laser_player.png", Texture.class);
        laserEnemyTex  = manager.get("sprites/laser_enemy.png",  Texture.class);

        asteroidTextures = new Texture[]{
            manager.get("sprites/asteroid_big.png",   Texture.class),
            manager.get("sprites/asteroid_med.png",   Texture.class),
            manager.get("sprites/asteroid_small.png", Texture.class)
        };

        explosionAnim = new Animation<>(Constants.EXPLOSION_FRAME_DURATION,
            new TextureRegion(manager.get("sprites/effect_fire1.png", Texture.class)),
            new TextureRegion(manager.get("sprites/effect_fire2.png", Texture.class)));

        FreeTypeFontGenerator hg = new FreeTypeFontGenerator(
            Gdx.files.internal("fonts/Orbitron-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter hp =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        hp.size  = Constants.FONT_SIZE_HUD;
        hp.color = Color.WHITE;
        hudFont  = hg.generateFont(hp);
        hg.dispose();

        FreeTypeFontGenerator bg2 = new FreeTypeFontGenerator(
            Gdx.files.internal("fonts/Roboto-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter bp =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        bp.size  = Constants.FONT_SIZE_BODY;
        bp.color = Color.WHITE;
        bodyFont = bg2.generateFont(bp);
        bg2.dispose();
    }

    // ── State initialisation ──────────────────────────────────────────────────

    private void initState(Preferences prefs) {
        playerX           = Constants.PLAYER_START_X;
        playerY           = Constants.PLAYER_START_Y;
        playerRect        = new Rectangle(playerX, playerY,
                                Constants.PLAYER_SHIP_WIDTH, Constants.PLAYER_SHIP_HEIGHT);
        lives             = Constants.PLAYER_MAX_LIVES;
        playerInvincible  = false;
        invincibleTimer   = 0f;
        blinkTimer        = 0f;
        blinkVisible      = true;
        shootTimer        = 0f;
        score             = 0;
        starsThisRun      = 0;
        totalStars        = prefs.getInteger(Constants.PREF_STARS, 0);
        gameEnded         = false;
        waveCleared       = false;
        waveTransitionTimer = 0f;

        // Consume power-up flags that were queued for this run
        shieldActive = prefs.getBoolean(Constants.PREF_SHIELD_ACTIVE, false);
        if (shieldActive) {
            shieldTimer      = Constants.SHIELD_DURATION;
            playerInvincible = true;
            invincibleTimer  = Constants.SHIELD_DURATION;
            prefs.putBoolean(Constants.PREF_SHIELD_ACTIVE, false);
        }
        magnetActive = prefs.getBoolean(Constants.PREF_MAGNET_ACTIVE, false);
        if (magnetActive) {
            magnetTimer = Constants.MAGNET_DURATION;
            prefs.putBoolean(Constants.PREF_MAGNET_ACTIVE, false);
        }
        scoreMultActive = prefs.getBoolean(Constants.PREF_SCORE_MULT_ACTIVE, false);
        if (scoreMultActive) {
            prefs.putBoolean(Constants.PREF_SCORE_MULT_ACTIVE, false);
        }
        prefs.flush();

        int diffIdx = prefs.getInteger(Constants.PREF_DIFFICULTY, Constants.DIFFICULTY_NORMAL);
        float speedMult = Constants.DIFFICULTY_SPEED_MULT[diffIdx];
        float fireMult  = Constants.DIFFICULTY_FIRE_MULT[diffIdx];

        float[] speedBySector    = {Constants.ENEMY_SPEED_S1,     Constants.ENEMY_SPEED_S2,     Constants.ENEMY_SPEED_S3};
        float[] fireRateBySector = {Constants.ENEMY_FIRE_RATE_S1, Constants.ENEMY_FIRE_RATE_S2, Constants.ENEMY_FIRE_RATE_S3};
        int[]   rowsBySector     = {Constants.ENEMY_ROWS_S1,      Constants.ENEMY_ROWS_S2,      Constants.ENEMY_ROWS_S3};
        int[]   colsBySector     = {Constants.ENEMY_COLS_S1,      Constants.ENEMY_COLS_S2,      Constants.ENEMY_COLS_S3};

        enemySpeed    = speedBySector[sectorIndex]    * speedMult;
        enemyFireRate = fireRateBySector[sectorIndex] * fireMult;

        int rows = rowsBySector[sectorIndex];
        int cols = colsBySector[sectorIndex];

        float totalW = cols * Constants.ENEMY_SHIP_WIDTH  + (cols - 1) * Constants.ENEMY_H_PADDING;
        float startX = (Constants.WORLD_WIDTH - totalW) / 2f;
        float startY = Constants.ENEMY_START_Y;

        enemies = new Array<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                float bx    = startX + c * (Constants.ENEMY_SHIP_WIDTH  + Constants.ENEMY_H_PADDING);
                float by    = startY - r * (Constants.ENEMY_SHIP_HEIGHT + Constants.ENEMY_V_PADDING);
                int   type  = r % 4;
                float delay = enemyFireRate * MathUtils.random(0.3f, 1.2f);
                enemies.add(new EnemyShip(bx, by, type, delay));
            }
        }
        formationOffsetX = 0f;
        formationOffsetY = 0f;
        formationDirX    = 1f;

        playerLasers = new Array<>();
        enemyLasers  = new Array<>();
        asteroids    = new Array<>();
        explosions   = new Array<>();

        asteroidSpawnTimer = Constants.ASTEROID_SPAWN_RATE;
    }

    // ── HUD ───────────────────────────────────────────────────────────────────

    private void buildHUD() {
        Label.LabelStyle whiteHud  = new Label.LabelStyle(hudFont,  Color.WHITE);
        Label.LabelStyle cyanHud   = new Label.LabelStyle(hudFont,  Color.CYAN);
        Label.LabelStyle yellowHud = new Label.LabelStyle(hudFont,  Color.YELLOW);

        scoreLabel = new Label("0", whiteHud);
        starsLabel = new Label(String.valueOf(totalStars), yellowHud);

        String[] sectorNames = {"ASTEROID BELT", "NEBULA", "HOMEWORLD"};
        Label sectorLabel = new Label(sectorNames[sectorIndex], cyanHud);

        Texture heartFull  = manager.get("sprites/icon_heart.png",       Texture.class);
        Texture heartEmpty = manager.get("sprites/icon_heart_empty.png", Texture.class);
        heartImages = new Image[Constants.PLAYER_MAX_LIVES];

        Table heartsTable = new Table();
        for (int i = 0; i < Constants.PLAYER_MAX_LIVES; i++) {
            heartImages[i] = new Image(heartFull);
            heartsTable.add(heartImages[i])
                .size(Constants.HUD_ICON_SIZE, Constants.HUD_ICON_SIZE).padRight(4f);
        }

        TextButton.TextButtonStyle pauseStyle = new TextButton.TextButtonStyle();
        pauseStyle.font = bodyFont;
        pauseStyle.up   = new TextureRegionDrawable(
            manager.get("sprites/button_round_blue.png",         Texture.class));
        pauseStyle.down = new TextureRegionDrawable(
            manager.get("sprites/button_round_blue_pressed.png", Texture.class));
        pauseStyle.fontColor = Color.WHITE;
        TextButton pauseBtn = new TextButton("II", pauseStyle);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new PauseScreen(game, GameScreen.this, sectorIndex));
            }
        });

        // Top bar: Score | Sector name | Hearts | Pause
        Table topBar = new Table();
        topBar.setFillParent(true);
        topBar.top().pad(Constants.HUD_PADDING);

        Table scoreGroup = new Table();
        scoreGroup.add(new Label("SCR:", new Label.LabelStyle(hudFont, Color.GRAY))).padRight(4f);
        scoreGroup.add(scoreLabel);

        topBar.add(scoreGroup).expandX().left();
        topBar.add(sectorLabel).center();
        topBar.add(heartsTable).right().padRight(8f);
        topBar.add(pauseBtn).size(Constants.BUTTON_ROUND_SIZE, Constants.BUTTON_ROUND_SIZE).right();

        // Stars row beneath top bar
        Table starsBar = new Table();
        starsBar.setFillParent(true);
        starsBar.top().left().padTop(Constants.HUD_HEIGHT).padLeft(Constants.HUD_PADDING);
        starsBar.add(new Image(manager.get("sprites/icon_star.png", Texture.class)))
            .size(22f, 22f).padRight(4f);
        starsBar.add(starsLabel);

        hudStage.addActor(topBar);
        hudStage.addActor(starsBar);
    }

    private void updateHUDLives() {
        Texture heartFull  = manager.get("sprites/icon_heart.png",       Texture.class);
        Texture heartEmpty = manager.get("sprites/icon_heart_empty.png", Texture.class);
        for (int i = 0; i < Constants.PLAYER_MAX_LIVES; i++) {
            heartImages[i].setDrawable(
                new TextureRegionDrawable(i < lives ? heartFull : heartEmpty));
        }
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(hudStage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    // ── Game update ───────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameEnded) return;

        updatePlayer(delta);
        updatePlayerShoot(delta);
        updatePlayerLasers(delta);
        updateEnemyFormation(delta);
        updateEnemyFire(delta);
        updateEnemyLasers(delta);
        if (sectorIndex == 0) updateAsteroids(delta);
        updateExplosions(delta);
        updateInvincibility(delta);
        updatePowerUpTimers(delta);
        checkCollisions();
        checkGameState(delta);
    }

    private void updatePlayer(float delta) {
        if (Gdx.input.isTouched()) {
            float touchX  = Gdx.input.getX() * (Constants.WORLD_WIDTH / Gdx.graphics.getWidth());
            float targetX = touchX - Constants.PLAYER_SHIP_WIDTH / 2f;
            targetX = MathUtils.clamp(targetX, 0, Constants.WORLD_WIDTH - Constants.PLAYER_SHIP_WIDTH);
            float diff     = targetX - playerX;
            float maxMove  = Constants.PLAYER_SPEED * delta;
            playerX += (Math.abs(diff) <= maxMove) ? diff : Math.signum(diff) * maxMove;
        }
        playerRect.setPosition(playerX, playerY);
    }

    private void updatePlayerShoot(float delta) {
        shootTimer -= delta;
        if (shootTimer <= 0f) {
            float lx = playerX + Constants.PLAYER_SHIP_WIDTH  / 2f - Constants.LASER_WIDTH  / 2f;
            float ly = playerY + Constants.PLAYER_SHIP_HEIGHT;
            playerLasers.add(new Rectangle(lx, ly, Constants.LASER_WIDTH, Constants.LASER_HEIGHT));
            shootTimer = Constants.LASER_FIRE_RATE;
        }
    }

    private void updatePlayerLasers(float delta) {
        for (int i = playerLasers.size - 1; i >= 0; i--) {
            Rectangle r = playerLasers.get(i);
            r.y += Constants.LASER_SPEED * delta;
            if (r.y > Constants.WORLD_HEIGHT) playerLasers.removeIndex(i);
        }
    }

    private void updateEnemyFormation(float delta) {
        formationOffsetX += formationDirX * enemySpeed * delta;
        formationOffsetY += Constants.ENEMY_DESCENT_SPEED * delta;

        float leftmost  =  Float.MAX_VALUE;
        float rightmost = -Float.MAX_VALUE;
        for (EnemyShip e : enemies) {
            if (!e.alive) continue;
            float ex = e.getX(formationOffsetX);
            if (ex < leftmost)                                   leftmost  = ex;
            if (ex + Constants.ENEMY_SHIP_WIDTH > rightmost)    rightmost = ex + Constants.ENEMY_SHIP_WIDTH;
        }

        if (leftmost <= 0f || rightmost >= Constants.WORLD_WIDTH) {
            formationDirX = -formationDirX;
            if (leftmost < 0f)
                formationOffsetX -= leftmost;
            if (rightmost > Constants.WORLD_WIDTH)
                formationOffsetX -= (rightmost - Constants.WORLD_WIDTH);
        }

        for (EnemyShip e : enemies) {
            if (e.alive) e.updateRect(formationOffsetX, formationOffsetY);
        }
    }

    private void updateEnemyFire(float delta) {
        for (EnemyShip e : enemies) {
            if (!e.alive) continue;
            e.fireTimer -= delta;
            if (e.fireTimer <= 0f) {
                float lx = e.getX(formationOffsetX)
                         + Constants.ENEMY_SHIP_WIDTH  / 2f
                         - Constants.ENEMY_LASER_WIDTH / 2f;
                float ly = e.getY(formationOffsetY);
                enemyLasers.add(new Rectangle(lx, ly,
                    Constants.ENEMY_LASER_WIDTH, Constants.ENEMY_LASER_HEIGHT));
                e.fireTimer = enemyFireRate * MathUtils.random(0.7f, 1.3f);
            }
        }
    }

    private void updateEnemyLasers(float delta) {
        for (int i = enemyLasers.size - 1; i >= 0; i--) {
            Rectangle r = enemyLasers.get(i);
            r.y -= Constants.ENEMY_LASER_SPEED * delta;
            if (r.y + Constants.ENEMY_LASER_HEIGHT < 0f) enemyLasers.removeIndex(i);
        }
    }

    private void updateAsteroids(float delta) {
        asteroidSpawnTimer -= delta;
        if (asteroidSpawnTimer <= 0f) {
            int   size  = MathUtils.random(0, 2);
            float sz    = (size == 0) ? Constants.ASTEROID_BIG_SIZE
                        : (size == 1) ? Constants.ASTEROID_MED_SIZE
                        :               Constants.ASTEROID_SMALL_SIZE;
            float ax    = MathUtils.random(0f, Constants.WORLD_WIDTH - sz);
            float speed = MathUtils.random(Constants.ASTEROID_SPEED_MIN, Constants.ASTEROID_SPEED_MAX);
            asteroids.add(new AsteroidData(ax, Constants.WORLD_HEIGHT, speed, size));
            asteroidSpawnTimer = Constants.ASTEROID_SPAWN_RATE * MathUtils.random(0.7f, 1.3f);
        }
        for (int i = asteroids.size - 1; i >= 0; i--) {
            AsteroidData a = asteroids.get(i);
            a.update(delta);
            if (a.y + a.sz < 0f) asteroids.removeIndex(i);
        }
    }

    private void updateExplosions(float delta) {
        float maxTime = Constants.EXPLOSION_FRAME_DURATION * Constants.EXPLOSION_FRAMES;
        for (int i = explosions.size - 1; i >= 0; i--) {
            explosions.get(i).stateTime += delta;
            if (explosions.get(i).stateTime >= maxTime) explosions.removeIndex(i);
        }
    }

    private void updateInvincibility(float delta) {
        if (!playerInvincible) return;
        invincibleTimer -= delta;
        blinkTimer      -= delta;
        if (blinkTimer <= 0f) {
            blinkVisible = !blinkVisible;
            blinkTimer   = 0.08f;
        }
        if (invincibleTimer <= 0f) {
            playerInvincible = false;
            blinkVisible     = true;
        }
    }

    private void updatePowerUpTimers(float delta) {
        if (shieldActive) {
            shieldTimer -= delta;
            if (shieldTimer <= 0f) shieldActive = false;
        }
        if (magnetActive) {
            magnetTimer -= delta;
            if (magnetTimer <= 0f) magnetActive = false;
        }
    }

    // ── Collision ─────────────────────────────────────────────────────────────

    private void checkCollisions() {
        // Player lasers vs enemies
        for (int li = playerLasers.size - 1; li >= 0; li--) {
            Rectangle laser = playerLasers.get(li);
            boolean hit = false;
            for (EnemyShip e : enemies) {
                if (e.alive && laser.overlaps(e.rect)) {
                    e.alive = false;
                    explosions.add(new Explosion(e.getX(formationOffsetX), e.getY(formationOffsetY)));
                    addScore(Constants.SCORE_ENEMY_KILL);
                    addStars(Constants.STARS_PER_ENEMY);
                    hit = true;
                    break;
                }
            }
            if (hit) playerLasers.removeIndex(li);
        }

        // Player lasers vs asteroids (sector 0)
        if (sectorIndex == 0) {
            for (int li = playerLasers.size - 1; li >= 0; li--) {
                Rectangle laser = playerLasers.get(li);
                boolean hit = false;
                for (int ai = asteroids.size - 1; ai >= 0; ai--) {
                    AsteroidData a = asteroids.get(ai);
                    if (laser.overlaps(a.rect)) {
                        explosions.add(new Explosion(a.x, a.y));
                        int pts = (a.size == 0) ? Constants.SCORE_ASTEROID_BIG
                                : (a.size == 1) ? Constants.SCORE_ASTEROID_MED
                                :                  Constants.SCORE_ASTEROID_SMALL;
                        addScore(pts);
                        asteroids.removeIndex(ai);
                        hit = true;
                        break;
                    }
                }
                if (hit) playerLasers.removeIndex(li);
            }
        }

        // Enemy lasers vs player
        if (!playerInvincible) {
            for (int li = enemyLasers.size - 1; li >= 0; li--) {
                if (enemyLasers.get(li).overlaps(playerRect)) {
                    enemyLasers.removeIndex(li);
                    onPlayerHit();
                    break;
                }
            }
        }

        // Enemy ships vs player (crash)
        if (!playerInvincible) {
            for (EnemyShip e : enemies) {
                if (e.alive && e.rect.overlaps(playerRect)) {
                    onPlayerHit();
                    break;
                }
            }
        }

        // Asteroids vs player
        if (sectorIndex == 0 && !playerInvincible) {
            for (AsteroidData a : asteroids) {
                if (a.rect.overlaps(playerRect)) {
                    onPlayerHit();
                    break;
                }
            }
        }
    }

    private void onPlayerHit() {
        lives--;
        updateHUDLives();
        playerInvincible = true;
        invincibleTimer  = Constants.PLAYER_INVINCIBLE_DURATION;
        blinkTimer       = 0.08f;
    }

    // ── Game state checks ─────────────────────────────────────────────────────

    private void checkGameState(float delta) {
        if (lives <= 0 && !gameEnded) {
            gameEnded = true;
            game.setScreen(new GameOverScreen(game, score, starsThisRun));
            return;
        }

        // Enemies reached bottom
        if (!gameEnded) {
            for (EnemyShip e : enemies) {
                if (e.alive && e.getY(formationOffsetY) <= Constants.PLAYER_START_Y) {
                    gameEnded = true;
                    game.setScreen(new GameOverScreen(game, score, starsThisRun));
                    return;
                }
            }
        }

        // Check wave cleared
        if (!waveCleared) {
            boolean allDead = true;
            for (EnemyShip e : enemies) {
                if (e.alive) { allDead = false; break; }
            }
            if (allDead) {
                waveCleared = true;
                waveTransitionTimer = 1.5f;
                addScore(Constants.SCORE_SECTOR_COMPLETE);
            }
        }

        if (waveCleared && !gameEnded) {
            waveTransitionTimer -= delta;
            if (waveTransitionTimer <= 0f) {
                gameEnded = true;
                game.setScreen(new BossScreen(game, sectorIndex, score, starsThisRun, lives));
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void addScore(int amount) {
        score += scoreMultActive ? (int)(amount * Constants.SCORE_MULTIPLIER) : amount;
    }

    private void addStars(int amount) {
        int earned = (magnetActive && magnetTimer > 0f) ? amount * 2 : amount;
        starsThisRun += earned;
        totalStars   += earned;
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        prefs.putInteger(Constants.PREF_STARS, totalStars);
        prefs.flush();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        update(delta);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        // Background
        game.batch.draw(bgTex, 0f, 0f, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Asteroids (decoration — drawn first, behind enemies)
        for (AsteroidData a : asteroids) {
            game.batch.draw(asteroidTextures[a.size], a.x, a.y, a.sz, a.sz);
        }

        // Explosions
        for (Explosion ex : explosions) {
            TextureRegion frame = explosionAnim.getKeyFrame(ex.stateTime, false);
            game.batch.draw(frame, ex.x, ex.y,
                Constants.ENEMY_SHIP_WIDTH, Constants.ENEMY_SHIP_HEIGHT);
        }

        // Enemies
        for (EnemyShip e : enemies) {
            if (!e.alive) continue;
            game.batch.draw(enemyTextures[e.type],
                e.getX(formationOffsetX), e.getY(formationOffsetY),
                Constants.ENEMY_SHIP_WIDTH, Constants.ENEMY_SHIP_HEIGHT);
        }

        // Enemy lasers
        for (Rectangle r : enemyLasers) {
            game.batch.draw(laserEnemyTex, r.x, r.y, r.width, r.height);
        }

        // Player lasers
        for (Rectangle r : playerLasers) {
            game.batch.draw(laserPlayerTex, r.x, r.y, r.width, r.height);
        }

        // Player (blink when invincible)
        if (!playerInvincible || blinkVisible) {
            game.batch.draw(playerTex, playerX, playerY,
                Constants.PLAYER_SHIP_WIDTH, Constants.PLAYER_SHIP_HEIGHT);
        }

        game.batch.end();

        // Update HUD text
        scoreLabel.setText(String.valueOf(score));
        starsLabel.setText(String.valueOf(totalStars));

        // Draw HUD
        hudStage.act(delta);
        hudStage.draw();
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
        hudStage.getViewport().update(width, height, true);
    }

    @Override public void show()   { setupInput(); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override public void dispose() {
        hudStage.dispose();
        manager.dispose();
        hudFont.dispose();
        bodyFont.dispose();
    }
}
