package com.factory.starblasterdqbb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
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

public class MainMenuScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;

    public MainMenuScreen(MainGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png", Texture.class);
        manager.load("sprites/button_blue.png", Texture.class);
        manager.load("sprites/button_blue_pressed.png", Texture.class);
        manager.load("sprites/button_green.png", Texture.class);
        manager.load("sprites/button_green_pressed.png", Texture.class);
        manager.load("sprites/button_yellow.png", Texture.class);
        manager.load("sprites/button_yellow_pressed.png", Texture.class);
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
                    return true; // consume — this IS the main menu
                }
                return false;
            }
        }));
    }

    private TextButton.TextButtonStyle makeButtonStyle(String upPath, String downPath) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = bodyFont;
        style.up = new TextureRegionDrawable(manager.get(upPath, Texture.class));
        style.down = new TextureRegionDrawable(manager.get(downPath, Texture.class));
        style.fontColor = Color.WHITE;
        return style;
    }

    private void buildUI() {
        Image bg = new Image(manager.get("backgrounds/bg_main.png", Texture.class));
        bg.setSize(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage.addActor(bg);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.CYAN);
        Label titleLabel = new Label("STAR BLASTER", titleStyle);
        titleLabel.setPosition(
            (Constants.WORLD_WIDTH - titleLabel.getPrefWidth()) / 2f,
            Constants.WORLD_HEIGHT - 160f);
        stage.addActor(titleLabel);

        TextButton playBtn = new TextButton("PLAY",
            makeButtonStyle("sprites/button_blue.png", "sprites/button_blue_pressed.png"));
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SectorSelectScreen(game));
            }
        });

        TextButton shopBtn = new TextButton("SHOP",
            makeButtonStyle("sprites/button_green.png", "sprites/button_green_pressed.png"));
        shopBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new ShopScreen(game));
            }
        });

        TextButton leaderboardBtn = new TextButton("LEADERBOARD",
            makeButtonStyle("sprites/button_yellow.png", "sprites/button_yellow_pressed.png"));
        leaderboardBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new LeaderboardScreen(game));
            }
        });

        TextButton settingsBtn = new TextButton("SETTINGS",
            makeButtonStyle("sprites/button_grey.png", "sprites/button_grey_pressed.png"));
        settingsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.bottom().padBottom(160f);
        table.add(playBtn).size(Constants.BUTTON_WIDTH, Constants.BUTTON_HEIGHT).padBottom(20f).row();
        table.add(shopBtn).size(Constants.BUTTON_WIDTH, Constants.BUTTON_HEIGHT).padBottom(20f).row();
        table.add(leaderboardBtn).size(Constants.BUTTON_WIDTH, Constants.BUTTON_HEIGHT).padBottom(20f).row();
        table.add(settingsBtn).size(Constants.BUTTON_WIDTH, Constants.BUTTON_HEIGHT).row();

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
