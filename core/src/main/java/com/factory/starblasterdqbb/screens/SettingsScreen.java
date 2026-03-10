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
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.factory.starblasterdqbb.Constants;
import com.factory.starblasterdqbb.MainGame;

public class SettingsScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;
    private boolean musicEnabled;
    private boolean sfxEnabled;

    public SettingsScreen(MainGame game) {
        this.game = game;

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC_ENABLED, true);
        sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX_ENABLED, true);

        camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png", Texture.class);
        manager.load("sprites/icon_music_on.png", Texture.class);
        manager.load("sprites/icon_music_off.png", Texture.class);
        manager.load("sprites/icon_sfx_on.png", Texture.class);
        manager.load("sprites/icon_sfx_off.png", Texture.class);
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
        Label titleLabel = new Label("SETTINGS", titleStyle);
        titleLabel.setPosition(
            (Constants.WORLD_WIDTH - titleLabel.getPrefWidth()) / 2f,
            Constants.WORLD_HEIGHT - 120f);
        stage.addActor(titleLabel);

        Label.LabelStyle bodyStyle = new Label.LabelStyle(bodyFont, Color.WHITE);

        // Music toggle — checked state = OFF icon shown
        final ImageButton musicBtn = new ImageButton(
            new TextureRegionDrawable(manager.get("sprites/icon_music_on.png",  Texture.class)),
            new TextureRegionDrawable(manager.get("sprites/icon_music_on.png",  Texture.class)),
            new TextureRegionDrawable(manager.get("sprites/icon_music_off.png", Texture.class)));
        musicBtn.setChecked(!musicEnabled);
        musicBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicEnabled = !musicBtn.isChecked();
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                prefs.putBoolean(Constants.PREF_MUSIC_ENABLED, musicEnabled);
                prefs.flush();
            }
        });

        // SFX toggle — checked state = OFF icon shown
        final ImageButton sfxBtn = new ImageButton(
            new TextureRegionDrawable(manager.get("sprites/icon_sfx_on.png",  Texture.class)),
            new TextureRegionDrawable(manager.get("sprites/icon_sfx_on.png",  Texture.class)),
            new TextureRegionDrawable(manager.get("sprites/icon_sfx_off.png", Texture.class)));
        sfxBtn.setChecked(!sfxEnabled);
        sfxBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                sfxEnabled = !sfxBtn.isChecked();
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                prefs.putBoolean(Constants.PREF_SFX_ENABLED, sfxEnabled);
                prefs.flush();
            }
        });

        TextButton.TextButtonStyle menuStyle = new TextButton.TextButtonStyle();
        menuStyle.font = bodyFont;
        menuStyle.up   = new TextureRegionDrawable(manager.get("sprites/button_grey.png", Texture.class));
        menuStyle.down = new TextureRegionDrawable(manager.get("sprites/button_grey_pressed.png", Texture.class));
        menuStyle.fontColor = Color.WHITE;
        TextButton menuBtn = new TextButton("MAIN MENU", menuStyle);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();

        table.add(new Label("MUSIC", bodyStyle)).left().padRight(60f);
        table.add(musicBtn).size(Constants.BUTTON_ROUND_SIZE, Constants.BUTTON_ROUND_SIZE)
            .padBottom(40f).row();

        table.add(new Label("SOUND EFFECTS", bodyStyle)).left().padRight(60f);
        table.add(sfxBtn).size(Constants.BUTTON_ROUND_SIZE, Constants.BUTTON_ROUND_SIZE)
            .padBottom(60f).row();

        table.add(menuBtn)
            .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT)
            .colspan(2).center().row();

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
