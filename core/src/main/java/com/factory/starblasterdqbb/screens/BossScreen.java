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
import com.badlogic.gdx.graphics.Pixmap;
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

public class BossScreen implements Screen {

    // ── Inner types ───────────────────────────────────────────────────────────

    private static class Explosion {
        float x, y, stateTime;
        Explosion(float x, float y) { this.x = x; this.y = y; stateTime = 0f; }
    }

    // ── Fields ────────────────────────────────────────────────────────────────

    private final MainGame game;
    private final int  sectorIndex;
    private       int  score;
    private       int  starsThisRun;
    private       int  totalStars;
    private       int  lives;

    private OrthographicCamera camera;
    private StretchViewport    viewport;
    private Stage              hudStage;
    private AssetManager       manager;
    private BitmapFont         hudFont;
    private BitmapFont         bodyFont;

    // Textures
    private Texture   bgTex;
    private Texture   playerTex;
    private Texture   bossTex;
    private Texture   laserPlayerTex;
    private Texture   laserEnemyTex;
    private Texture   barFillTex;     // 1x1 white pixel for health bar
    private Animation<TextureRegion> explosionAnim;

    // Player
    private float     playerX, playerY;
    private Rectangle playerRect;
    private boolean   playerInvincible;
    private float     invincibleTimer;
    private float     blinkTimer;
    private boolean   blinkVisible;
    private float     shootTimer;

    // Power-ups (carry-over from GameScreen — read prefs but already consumed)
    private boolean scoreMultActive;

    // Boss
    private float   bossX, bossY;
    private float   bossDirX;
    private int     bossHealth;
    private int     bossMaxHealth;
    private float   bossFireTimer;
    private Rectangle bossRect;

    // Lasers
    private Array<Rectangle> playerLasers;
    private Array<Rectangle> bossLasers;

    // Explosions
    private Array<Explosion> explosions;

    // Game flow
    private boolean gameEnded;

    // HUD
    private Label  scoreLabel;
    private Label  starsLabel;
    private Image[] heartImages;

    // Boss name per sector
    private static final String[] BOSS_NAMES = {
        "ASTEROID SENTINEL", "NEBULA LEVIATHAN", "WARLORD"
    };
    private static final Color[] BOSS_LABEL_COLORS = {
        Color.MAGENTA, Color.PURPLE, Color.ORANGE
    };

    // ── Constructor ───────────────────────────────────────────────────────────

    public BossScreen(MainGame game, int sectorIndex, int score, int starsThisRun, int lives) {
        this.game         = game;
        this.sectorIndex  = sectorIndex;
        this.score        = score;
        this.starsThisRun = starsThisRun;
        this.lives        = lives;

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        totalStars = prefs.getInteger(Constants.PREF_STARS, 0);
        // scoreMultActive was already consumed in GameScreen; read fresh state (should be false)
        scoreMultActive = false;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        hudStage = new Stage(
            new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT), game.batch);

        loadAssets(prefs);
        initState();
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
        manager.load(bgs[sectorIndex],                        Texture.class);
        manager.load("sprites/player_ship.png",               Texture.class);
        manager.load("sprites/player_ship_alt.png",           Texture.class);
        manager.load("sprites/enemy_ship4.png",               Texture.class);
        manager.load("sprites/laser_player.png",              Texture.class);
        manager.load("sprites/laser_enemy.png",               Texture.class);
        manager.load("sprites/effect_fire1.png",              Texture.class);
        manager.load("sprites/effect_fire2.png",              Texture.class);
        manager.load("sprites/icon_heart.png",                Texture.class);
        manager.load("sprites/icon_heart_empty.png",          Texture.class);
        manager.load("sprites/icon_star.png",                 Texture.class);
        manager.load("sprites/button_round_blue.png",         Texture.class);
        manager.load("sprites/button_round_blue_pressed.png", Texture.class);
        manager.finishLoading();

        bgTex = manager.get(bgs[sectorIndex], Texture.class);

        int skin = prefs.getInteger(Constants.PREF_SKIN, 0);
        playerTex = manager.get(
            skin == 1 ? "sprites/player_ship_alt.png" : "sprites/player_ship.png", Texture.class);

        bossTex        = manager.get("sprites/enemy_ship4.png",  Texture.class);
        laserPlayerTex = manager.get("sprites/laser_player.png", Texture.class);
        laserEnemyTex  = manager.get("sprites/laser_enemy.png",  Texture.class);

        explosionAnim = new Animation<>(Constants.EXPLOSION_FRAME_DURATION,
            new TextureRegion(manager.get("sprites/effect_fire1.png", Texture.class)),
            new TextureRegion(manager.get("sprites/effect_fire2.png", Texture.class)));

        // 1×1 white pixel for health bar rendering
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        barFillTex = new Texture(pm);
        pm.dispose();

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

    // ── State init ────────────────────────────────────────────────────────────

    private void initState() {
        // Player
        playerX          = Constants.PLAYER_START_X;
        playerY          = Constants.PLAYER_START_Y;
        playerRect       = new Rectangle(playerX, playerY,
                               Constants.PLAYER_SHIP_WIDTH, Constants.PLAYER_SHIP_HEIGHT);
        playerInvincible = false;
        invincibleTimer  = 0f;
        blinkTimer       = 0f;
        blinkVisible     = true;
        shootTimer       = 0f;

        // Boss
        int[] healthBySector = {Constants.BOSS_HEALTH_S1, Constants.BOSS_HEALTH_S2, Constants.BOSS_HEALTH_S3};
        bossMaxHealth = healthBySector[sectorIndex];
        bossHealth    = bossMaxHealth;
        bossX         = (Constants.WORLD_WIDTH - Constants.BOSS_WIDTH) / 2f;
        bossY         = Constants.BOSS_START_Y;
        bossDirX      = 1f;
        bossFireTimer = Constants.BOSS_FIRE_RATE;
        bossRect      = new Rectangle(bossX, bossY, Constants.BOSS_WIDTH, Constants.BOSS_HEIGHT);

        playerLasers = new Array<>();
        bossLasers   = new Array<>();
        explosions   = new Array<>();
        gameEnded    = false;
    }

    // ── HUD ───────────────────────────────────────────────────────────────────

    private void buildHUD() {
        Label.LabelStyle whiteStyle  = new Label.LabelStyle(hudFont, Color.WHITE);
        Label.LabelStyle bossStyle   = new Label.LabelStyle(hudFont, BOSS_LABEL_COLORS[sectorIndex]);
        Label.LabelStyle yellowStyle = new Label.LabelStyle(hudFont, Color.YELLOW);

        scoreLabel = new Label("0", whiteStyle);
        starsLabel = new Label(String.valueOf(totalStars), yellowStyle);

        String bossTitle = "BOSS: " + BOSS_NAMES[sectorIndex];
        Label bossNameLabel = new Label(bossTitle, bossStyle);

        Texture heartFull  = manager.get("sprites/icon_heart.png",       Texture.class);
        heartImages = new Image[Constants.PLAYER_MAX_LIVES];
        Table heartsTable = new Table();
        for (int i = 0; i < Constants.PLAYER_MAX_LIVES; i++) {
            heartImages[i] = new Image(i < lives ? heartFull
                : manager.get("sprites/icon_heart_empty.png", Texture.class));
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
                game.setScreen(new PauseScreen(game, BossScreen.this, sectorIndex));
            }
        });

        // Top bar: Score | Boss Name | Hearts | Pause
        Table topBar = new Table();
        topBar.setFillParent(true);
        topBar.top().pad(Constants.HUD_PADDING);

        Table scoreGroup = new Table();
        scoreGroup.add(new Label("SCR:", new Label.LabelStyle(hudFont, Color.GRAY))).padRight(4f);
        scoreGroup.add(scoreLabel);

        topBar.add(scoreGroup).expandX().left();
        topBar.add(bossNameLabel).center();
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

    // ── Update ────────────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameEnded) return;

        updatePlayer(delta);
        updatePlayerShoot(delta);
        updatePlayerLasers(delta);
        updateBoss(delta);
        updateBossLasers(delta);
        updateExplosions(delta);
        updateInvincibility(delta);
        checkCollisions();
        checkGameState();
    }

    private void updatePlayer(float delta) {
        if (Gdx.input.isTouched()) {
            float touchX  = Gdx.input.getX() * (Constants.WORLD_WIDTH / Gdx.graphics.getWidth());
            float targetX = touchX - Constants.PLAYER_SHIP_WIDTH / 2f;
            targetX = MathUtils.clamp(targetX, 0f, Constants.WORLD_WIDTH - Constants.PLAYER_SHIP_WIDTH);
            float diff    = targetX - playerX;
            float maxMove = Constants.PLAYER_SPEED * delta;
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

    private void updateBoss(float delta) {
        // Move boss left-right
        bossX += bossDirX * Constants.BOSS_SPEED * delta;
        if (bossX <= 0f) {
            bossX    = 0f;
            bossDirX = 1f;
        } else if (bossX + Constants.BOSS_WIDTH >= Constants.WORLD_WIDTH) {
            bossX    = Constants.WORLD_WIDTH - Constants.BOSS_WIDTH;
            bossDirX = -1f;
        }
        bossRect.setPosition(bossX, bossY);

        // Boss fires at player
        bossFireTimer -= delta;
        if (bossFireTimer <= 0f) {
            // Fire 3 spread shots at harder sectors, 1 at sector 0
            int shots = sectorIndex + 1;
            for (int i = 0; i < shots; i++) {
                float spread = (shots == 1) ? 0f : (i - (shots - 1) / 2f) * 20f;
                float lx = bossX + Constants.BOSS_WIDTH  / 2f - Constants.BOSS_LASER_WIDTH / 2f + spread;
                float ly = bossY;
                bossLasers.add(new Rectangle(lx, ly, Constants.BOSS_LASER_WIDTH, Constants.BOSS_LASER_HEIGHT));
            }
            bossFireTimer = Constants.BOSS_FIRE_RATE;
        }
    }

    private void updateBossLasers(float delta) {
        for (int i = bossLasers.size - 1; i >= 0; i--) {
            Rectangle r = bossLasers.get(i);
            r.y -= Constants.BOSS_LASER_SPEED * delta;
            if (r.y + Constants.BOSS_LASER_HEIGHT < 0f) bossLasers.removeIndex(i);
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

    // ── Collision ─────────────────────────────────────────────────────────────

    private void checkCollisions() {
        // Player lasers vs boss
        for (int li = playerLasers.size - 1; li >= 0; li--) {
            if (playerLasers.get(li).overlaps(bossRect)) {
                playerLasers.removeIndex(li);
                bossHealth--;
                // Spawn small explosion on boss
                explosions.add(new Explosion(
                    bossX + MathUtils.random(0f, Constants.BOSS_WIDTH  - Constants.ENEMY_SHIP_WIDTH),
                    bossY + MathUtils.random(0f, Constants.BOSS_HEIGHT - Constants.ENEMY_SHIP_HEIGHT)));
            }
        }

        // Boss lasers vs player
        if (!playerInvincible) {
            for (int li = bossLasers.size - 1; li >= 0; li--) {
                if (bossLasers.get(li).overlaps(playerRect)) {
                    bossLasers.removeIndex(li);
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

    // ── Game state ────────────────────────────────────────────────────────────

    private void checkGameState() {
        if (gameEnded) return;

        if (lives <= 0) {
            gameEnded = true;
            game.setScreen(new GameOverScreen(game, score, starsThisRun));
            return;
        }

        if (bossHealth <= 0) {
            gameEnded = true;
            // Award boss rewards
            addScore(Constants.SCORE_BOSS_KILL + Constants.SCORE_SECTOR_COMPLETE);
            addStars(Constants.STARS_PER_BOSS + Constants.STARS_PER_SECTOR_CLEAR);
            game.setScreen(new GameOverScreen(game, score, starsThisRun));
        }
    }

    private void addScore(int amount) {
        score += scoreMultActive ? (int)(amount * Constants.SCORE_MULTIPLIER) : amount;
    }

    private void addStars(int amount) {
        starsThisRun += amount;
        totalStars   += amount;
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

        // Explosions
        for (Explosion ex : explosions) {
            TextureRegion frame = explosionAnim.getKeyFrame(ex.stateTime, false);
            game.batch.draw(frame, ex.x, ex.y,
                Constants.ENEMY_SHIP_WIDTH, Constants.ENEMY_SHIP_HEIGHT);
        }

        // Boss
        game.batch.draw(bossTex, bossX, bossY, Constants.BOSS_WIDTH, Constants.BOSS_HEIGHT);

        // Boss health bar (draw with coloured quads using barFillTex)
        float barMaxW = 360f;
        float barH    = 20f;
        float barX    = (Constants.WORLD_WIDTH - barMaxW) / 2f;
        float barY    = bossY - barH - 8f;
        float fillW   = barMaxW * MathUtils.clamp((float)bossHealth / bossMaxHealth, 0f, 1f);
        // Dark background
        game.batch.setColor(0.3f, 0f, 0f, 1f);
        game.batch.draw(barFillTex, barX, barY, barMaxW, barH);
        // Red fill
        game.batch.setColor(1f, 0.1f, 0.1f, 1f);
        game.batch.draw(barFillTex, barX, barY, fillW, barH);
        game.batch.setColor(Color.WHITE);

        // Boss lasers
        for (Rectangle r : bossLasers) {
            game.batch.draw(laserEnemyTex, r.x, r.y, r.width, r.height);
        }

        // Player lasers
        for (Rectangle r : playerLasers) {
            game.batch.draw(laserPlayerTex, r.x, r.y, r.width, r.height);
        }

        // Player
        if (!playerInvincible || blinkVisible) {
            game.batch.draw(playerTex, playerX, playerY,
                Constants.PLAYER_SHIP_WIDTH, Constants.PLAYER_SHIP_HEIGHT);
        }

        game.batch.end();

        // Update HUD
        scoreLabel.setText(String.valueOf(score));
        starsLabel.setText(String.valueOf(totalStars));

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
        barFillTex.dispose();
    }
}
