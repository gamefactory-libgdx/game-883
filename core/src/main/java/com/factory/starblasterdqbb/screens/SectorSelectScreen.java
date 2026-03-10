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
import com.badlogic.gdx.graphics.Pixmap;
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

public class SectorSelectScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;
    private BitmapFont smallFont;
    private Texture cardTexture;

    public SectorSelectScreen(MainGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png", Texture.class);
        manager.load("sprites/button_blue.png", Texture.class);
        manager.load("sprites/button_blue_pressed.png", Texture.class);
        manager.load("sprites/button_grey.png", Texture.class);
        manager.load("sprites/button_grey_pressed.png", Texture.class);
        manager.load("sprites/icon_star.png", Texture.class);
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

        FreeTypeFontGenerator.FreeTypeFontParameter smallParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = Constants.FONT_SIZE_SMALL;
        smallParam.color = Color.GRAY;
        smallFont = bodyGen.generateFont(smallParam);
        bodyGen.dispose();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.04f, 0.055f, 0.15f, 0.85f));
        pixmap.fill();
        cardTexture = new Texture(pixmap);
        pixmap.dispose();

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

    private TextButton.TextButtonStyle makeButtonStyle(String up, String down) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = bodyFont;
        s.up = new TextureRegionDrawable(manager.get(up, Texture.class));
        s.down = new TextureRegionDrawable(manager.get(down, Texture.class));
        s.fontColor = Color.WHITE;
        return s;
    }

    private void buildUI() {
        Image bg = new Image(manager.get("backgrounds/bg_main.png", Texture.class));
        bg.setSize(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage.addActor(bg);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.CYAN);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(bodyFont,  Color.WHITE);
        Label.LabelStyle smallStyle = new Label.LabelStyle(smallFont, Color.GRAY);
        Label.LabelStyle yellowStyle = new Label.LabelStyle(bodyFont, Color.YELLOW);

        String[] sectorNames = {"ASTEROID BELT", "NEBULA", "HOMEWORLD"};
        String[] sectorDescs = {
            "Sector 1  ·  Moderate difficulty",
            "Sector 2  ·  High difficulty",
            "Sector 3  ·  Maximum difficulty"
        };

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int lastSector = prefs.getInteger(Constants.PREF_LAST_SECTOR, -1);
        int totalStars = prefs.getInteger(Constants.PREF_STARS, 0);

        TextButton.TextButtonStyle playStyle = makeButtonStyle(
            "sprites/button_blue.png", "sprites/button_blue_pressed.png");
        TextButton.TextButtonStyle backStyle = makeButtonStyle(
            "sprites/button_grey.png", "sprites/button_grey_pressed.png");

        Table root = new Table();
        root.setFillParent(true);
        root.top().padTop(50f);

        // Stars balance
        Table starsRow = new Table();
        starsRow.add(new Image(manager.get("sprites/icon_star.png", Texture.class)))
            .size(28f, 28f).padRight(6f);
        starsRow.add(new Label(String.valueOf(totalStars), yellowStyle));

        Table titleRow = new Table();
        titleRow.add(new Label("SELECT SECTOR", titleStyle)).expandX().center();
        titleRow.add(starsRow).right().padRight(20f);

        root.add(titleRow).fillX().padBottom(30f).row();

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Table card = new Table();
            card.background(new TextureRegionDrawable(cardTexture));
            card.pad(16f);

            Label nameLabel = new Label(sectorNames[i], bodyStyle);
            Label descLabel = new Label(sectorDescs[i], smallStyle);

            TextButton playBtn = new TextButton("PLAY", playStyle);
            playBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    game.setScreen(new GameScreen(game, idx));
                }
            });

            Table nameRow = new Table();
            nameRow.add(nameLabel).left().expandX();
            if (lastSector == i) {
                nameRow.add(new Label("IN PROGRESS", new Label.LabelStyle(smallFont, Color.ORANGE)))
                    .right().padRight(8f);
            }
            nameRow.add(playBtn)
                .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).right();

            card.add(nameRow).fillX().row();
            card.add(descLabel).left().padTop(6f).row();

            root.add(card).width(Constants.SECTOR_CARD_WIDTH).padBottom(18f).row();
        }

        TextButton backBtn = new TextButton("BACK", backStyle);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
        root.add(backBtn).size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT)
            .padTop(14f).row();

        stage.addActor(root);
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
        smallFont.dispose();
        cardTexture.dispose();
    }
}
