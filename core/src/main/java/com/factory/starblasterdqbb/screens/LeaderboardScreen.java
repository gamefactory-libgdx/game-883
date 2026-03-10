package com.factory.starblasterdqbb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.factory.starblasterdqbb.Constants;
import com.factory.starblasterdqbb.MainGame;

public class LeaderboardScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;

    // ── Static helper ─────────────────────────────────────────────────────────

    /** Inserts score into persistent top-10, sorted descending. */
    public static void addScore(int score) {
        if (score <= 0) return;
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[Constants.LEADERBOARD_MAX_ENTRIES];
        for (int i = 0; i < Constants.LEADERBOARD_MAX_ENTRIES; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LEADERBOARD_PREFIX + i, 0);
        }
        // Insert in first position where new score beats existing (descending order)
        for (int i = 0; i < Constants.LEADERBOARD_MAX_ENTRIES; i++) {
            if (score > scores[i]) {
                for (int j = Constants.LEADERBOARD_MAX_ENTRIES - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = score;
                break;
            }
        }
        for (int i = 0; i < Constants.LEADERBOARD_MAX_ENTRIES; i++) {
            prefs.putInteger(Constants.PREF_LEADERBOARD_PREFIX + i, scores[i]);
        }
        prefs.flush();
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    public LeaderboardScreen(MainGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png", Texture.class);
        manager.load("sprites/button_grey.png", Texture.class);
        manager.load("sprites/button_grey_pressed.png", Texture.class);
        manager.finishLoading();

        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
            Gdx.files.internal("fonts/Orbitron-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = Constants.FONT_SIZE_TITLE;
        titleParam.color = Color.CYAN;
        titleFont = titleGen.generateFont(titleParam);
        titleGen.dispose();

        FreeTypeFontGenerator bodyGen = new FreeTypeFontGenerator(
            Gdx.files.internal("fonts/Roboto-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter bodyParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        bodyParam.size = Constants.FONT_SIZE_BODY;
        bodyParam.color = Color.WHITE;
        bodyFont = bodyGen.generateFont(bodyParam);
        bodyGen.dispose();

        buildUI();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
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

    private void buildUI() {
        Image bg = new Image(manager.get("backgrounds/bg_main.png", Texture.class));
        bg.setSize(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage.addActor(bg);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.CYAN);
        Label.LabelStyle rankStyle  = new Label.LabelStyle(bodyFont,  Color.WHITE);
        Label.LabelStyle scoreStyle = new Label.LabelStyle(bodyFont,  Color.YELLOW);

        TextButton.TextButtonStyle backStyle = new TextButton.TextButtonStyle();
        backStyle.font = bodyFont;
        backStyle.up   = new TextureRegionDrawable(manager.get("sprites/button_grey.png", Texture.class));
        backStyle.down = new TextureRegionDrawable(manager.get("sprites/button_grey_pressed.png", Texture.class));
        backStyle.fontColor = Color.WHITE;
        TextButton menuBtn = new TextButton("MAIN MENU", backStyle);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        Table table = new Table();
        table.setFillParent(true);
        table.top().padTop(60f);

        table.add(new Label("TOP SCORES", titleStyle)).colspan(2).padBottom(30f).row();

        for (int i = 0; i < Constants.LEADERBOARD_MAX_ENTRIES; i++) {
            int s = prefs.getInteger(Constants.PREF_LEADERBOARD_PREFIX + i, 0);
            Label rankLabel  = new Label((i + 1) + ".", rankStyle);
            Label scoreLabel = new Label(s > 0 ? String.valueOf(s) : "---", scoreStyle);
            table.add(rankLabel).left().padLeft(60f).padBottom(12f).width(60f);
            table.add(scoreLabel).right().padRight(60f).padBottom(12f).expandX().row();
        }

        table.add(menuBtn)
            .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT)
            .colspan(2).center().padTop(24f).row();

        stage.addActor(table);
    }

    @Override public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override public void dispose() {
        stage.dispose();
        manager.dispose();
        titleFont.dispose();
        bodyFont.dispose();
    }
}
