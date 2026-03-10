package com.factory.starblasterdqbb;

public class Constants {

    // ── World ──────────────────────────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // ── Player ─────────────────────────────────────────────────────────────────
    public static final float PLAYER_SHIP_WIDTH  = 64f;
    public static final float PLAYER_SHIP_HEIGHT = 64f;
    public static final float PLAYER_SPEED       = 320f;  // horizontal px/sec
    public static final float PLAYER_START_X     = WORLD_WIDTH / 2f - PLAYER_SHIP_WIDTH / 2f;
    public static final float PLAYER_START_Y     = 80f;
    public static final int   PLAYER_MAX_LIVES   = 3;
    public static final float PLAYER_INVINCIBLE_DURATION = 1.5f; // seconds after hit

    // ── Player Laser ───────────────────────────────────────────────────────────
    public static final float LASER_WIDTH  = 8f;
    public static final float LASER_HEIGHT = 24f;
    public static final float LASER_SPEED  = 650f;
    public static final float LASER_FIRE_RATE = 0.25f; // seconds between shots

    // ── Enemy ──────────────────────────────────────────────────────────────────
    public static final float ENEMY_SHIP_WIDTH  = 48f;
    public static final float ENEMY_SHIP_HEIGHT = 48f;
    public static final float ENEMY_SPEED_S1    = 60f;   // Asteroid Belt
    public static final float ENEMY_SPEED_S2    = 90f;   // Nebula
    public static final float ENEMY_SPEED_S3    = 130f;  // Homeworld
    public static final float ENEMY_FIRE_RATE_S1 = 2.5f;
    public static final float ENEMY_FIRE_RATE_S2 = 1.8f;
    public static final float ENEMY_FIRE_RATE_S3 = 1.2f;
    public static final int   ENEMY_ROWS_S1      = 3;
    public static final int   ENEMY_COLS_S1      = 5;
    public static final int   ENEMY_ROWS_S2      = 4;
    public static final int   ENEMY_COLS_S2      = 5;
    public static final int   ENEMY_ROWS_S3      = 4;
    public static final int   ENEMY_COLS_S3      = 6;
    public static final float ENEMY_H_PADDING    = 12f;
    public static final float ENEMY_V_PADDING    = 12f;
    public static final float ENEMY_START_Y      = WORLD_HEIGHT - 120f;
    public static final float ENEMY_DESCENT_SPEED = 20f; // px/sec downward drift

    // ── Enemy Laser ────────────────────────────────────────────────────────────
    public static final float ENEMY_LASER_WIDTH  = 8f;
    public static final float ENEMY_LASER_HEIGHT = 16f;
    public static final float ENEMY_LASER_SPEED  = 320f;

    // ── Asteroid (Sector 1 hazard) ─────────────────────────────────────────────
    public static final float ASTEROID_BIG_SIZE   = 80f;
    public static final float ASTEROID_MED_SIZE   = 50f;
    public static final float ASTEROID_SMALL_SIZE = 30f;
    public static final float ASTEROID_SPEED_MIN  = 80f;
    public static final float ASTEROID_SPEED_MAX  = 160f;
    public static final float ASTEROID_SPAWN_RATE = 2.0f; // seconds

    // ── Boss ───────────────────────────────────────────────────────────────────
    public static final float BOSS_WIDTH    = 160f;
    public static final float BOSS_HEIGHT   = 100f;
    public static final int   BOSS_HEALTH_S1 = 20;
    public static final int   BOSS_HEALTH_S2 = 30;
    public static final int   BOSS_HEALTH_S3 = 40;
    public static final float BOSS_SPEED    = 100f;
    public static final float BOSS_START_Y  = WORLD_HEIGHT - 180f;
    public static final float BOSS_FIRE_RATE = 1.0f;
    public static final float BOSS_LASER_WIDTH  = 12f;
    public static final float BOSS_LASER_HEIGHT = 20f;
    public static final float BOSS_LASER_SPEED  = 260f;

    // ── Score ──────────────────────────────────────────────────────────────────
    public static final int SCORE_ENEMY_KILL        = 100;
    public static final int SCORE_BOSS_KILL         = 1000;
    public static final int SCORE_ASTEROID_BIG      = 30;
    public static final int SCORE_ASTEROID_MED      = 20;
    public static final int SCORE_ASTEROID_SMALL    = 10;
    public static final int SCORE_SECTOR_COMPLETE   = 500;

    // ── Stars (in-game currency) ───────────────────────────────────────────────
    public static final int STARS_PER_ENEMY          = 5;
    public static final int STARS_PER_BOSS           = 50;
    public static final int STARS_PER_SECTOR_CLEAR   = 100;

    // ── Shop prices ────────────────────────────────────────────────────────────
    public static final int PRICE_SHIELD       = 20;
    public static final int PRICE_MAGNET       = 30;
    public static final int PRICE_SCORE_MULT   = 50;
    public static final int PRICE_SKIN_GREEN   = 100;   // player_ship_alt.png

    // ── Power-up durations ─────────────────────────────────────────────────────
    public static final float SHIELD_DURATION      = 5f;
    public static final float MAGNET_DURATION      = 10f;
    public static final float SCORE_MULT_DURATION  = 0f;  // lasts full next run
    public static final float SCORE_MULTIPLIER     = 2f;

    // ── UI sizes ───────────────────────────────────────────────────────────────
    public static final float BUTTON_WIDTH            = 240f;
    public static final float BUTTON_HEIGHT           = 70f;
    public static final float BUTTON_SECONDARY_WIDTH  = 200f;
    public static final float BUTTON_SECONDARY_HEIGHT = 60f;
    public static final float BUTTON_ROUND_SIZE       = 60f;
    public static final float SECTOR_CARD_WIDTH       = 380f;
    public static final float SECTOR_CARD_HEIGHT      = 120f;
    public static final float HUD_HEIGHT              = 60f;
    public static final float HUD_PADDING             = 12f;
    public static final float HUD_ICON_SIZE           = 36f;
    public static final float LEADERBOARD_ROW_HEIGHT  = 60f;
    public static final int   LEADERBOARD_MAX_ENTRIES = 10;

    // ── Font sizes (FreeType scale, pixels) ────────────────────────────────────
    public static final int FONT_SIZE_TITLE  = 48;
    public static final int FONT_SIZE_HUD    = 28;
    public static final int FONT_SIZE_BODY   = 22;
    public static final int FONT_SIZE_SMALL  = 16;

    // ── Animation ─────────────────────────────────────────────────────────────
    public static final float EXPLOSION_FRAME_DURATION = 0.1f;
    public static final float EXPLOSION_FRAMES         = 2f;

    // ── Difficulty modifier indices ────────────────────────────────────────────
    public static final int DIFFICULTY_EASY   = 0;
    public static final int DIFFICULTY_NORMAL = 1;
    public static final int DIFFICULTY_HARD   = 2;
    public static final float[] DIFFICULTY_SPEED_MULT  = { 0.7f, 1.0f, 1.4f };
    public static final float[] DIFFICULTY_FIRE_MULT   = { 1.5f, 1.0f, 0.65f };

    // ── SharedPreferences ──────────────────────────────────────────────────────
    public static final String PREFS_NAME             = "StarBlasterPrefs";
    public static final String PREF_HIGH_SCORE        = "highScore";
    public static final String PREF_STARS             = "stars";
    public static final String PREF_MUSIC_ENABLED     = "musicEnabled";
    public static final String PREF_SFX_ENABLED       = "sfxEnabled";
    public static final String PREF_DIFFICULTY        = "difficulty";
    public static final String PREF_SKIN              = "skin";
    public static final String PREF_SHIELD_OWNED      = "shieldOwned";
    public static final String PREF_MAGNET_OWNED      = "magnetOwned";
    public static final String PREF_SCORE_MULT_OWNED  = "scoreMultOwned";
    public static final String PREF_SHIELD_ACTIVE     = "shieldActive";
    public static final String PREF_MAGNET_ACTIVE     = "magnetActive";
    public static final String PREF_SCORE_MULT_ACTIVE = "scoreMultActive";
    public static final String PREF_LEADERBOARD_PREFIX= "lb_score_";
    public static final String PREF_LAST_SECTOR       = "lastSector";
}
