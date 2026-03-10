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

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final int score;
    private final int starsEarned;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont hudFont;
    private BitmapFont bodyFont;

    public GameOverScreen(MainGame game, int score, int extra) {
        this.game = game;
        this.score = score;
        this.starsEarned = extra;

        // Persist high score and leaderboard entry
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        if (score > prefs.getInteger(Constants.PREF_HIGH_SCORE, 0)) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }
        LeaderboardScreen.addScore(score);

        camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png", Texture.class);
        manager.load("sprites/button_blue.png", Texture.class);
        manager.load("sprites/button_blue_pressed.png", Texture.class);
        manager.load("sprites/button_grey.png", Texture.class);
        manager.load("sprites/button_grey_pressed.png", Texture.class);
        manager.finishLoading();

        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
            Gdx.files.internal("fonts/Orbitron-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = Constants.FONT_SIZE_TITLE;
        titleParam.color = Color.WHITE;
        titleFont = titleGen.generateFont(titleParam);

        FreeTypeFontGenerator.FreeTypeFontParameter hudParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        hudParam.size = Constants.FONT_SIZE_HUD;
        hudParam.color = Color.YELLOW;
        hudFont = titleGen.generateFont(hudParam);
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

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int personalBest = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);

        Label.LabelStyle titleStyle   = new Label.LabelStyle(titleFont, Color.WHITE);
        Label.LabelStyle scoreStyle   = new Label.LabelStyle(hudFont,   Color.YELLOW);
        Label.LabelStyle cyanStyle    = new Label.LabelStyle(bodyFont,  new Color(0f, 0.85f, 1f, 1f));
        Label.LabelStyle magentaStyle = new Label.LabelStyle(bodyFont,  new Color(1f, 0f, 0.43f, 1f));
        Label.LabelStyle grayStyle    = new Label.LabelStyle(bodyFont,  Color.GRAY);

        TextButton.TextButtonStyle retryStyle = new TextButton.TextButtonStyle();
        retryStyle.font = bodyFont;
        retryStyle.up   = new TextureRegionDrawable(manager.get("sprites/button_blue.png", Texture.class));
        retryStyle.down = new TextureRegionDrawable(manager.get("sprites/button_blue_pressed.png", Texture.class));
        retryStyle.fontColor = Color.WHITE;

        TextButton.TextButtonStyle menuStyle = new TextButton.TextButtonStyle();
        menuStyle.font = bodyFont;
        menuStyle.up   = new TextureRegionDrawable(manager.get("sprites/button_grey.png", Texture.class));
        menuStyle.down = new TextureRegionDrawable(manager.get("sprites/button_grey_pressed.png", Texture.class));
        menuStyle.fontColor = Color.WHITE;

        TextButton retryBtn = new TextButton("RETRY", retryStyle);
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SectorSelectScreen(game)); // fresh instance
            }
        });

        TextButton menuBtn = new TextButton("MAIN MENU", menuStyle);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(new Label("GAME OVER", titleStyle)).padBottom(30f).row();
        table.add(new Label("FINAL SCORE", cyanStyle)).padBottom(8f).row();
        table.add(new Label(String.valueOf(score), scoreStyle)).padBottom(20f).row();
        table.add(new Label("STARS EARNED: +" + starsEarned, magentaStyle)).padBottom(10f).row();
        table.add(new Label("BEST: " + personalBest, grayStyle)).padBottom(40f).row();
        table.add(retryBtn).size(Constants.BUTTON_WIDTH, Constants.BUTTON_HEIGHT).padBottom(20f).row();
        table.add(menuBtn).size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).row();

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
        hudFont.dispose();
        bodyFont.dispose();
    }
}
