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

public class ShopScreen implements Screen {

    private static final String PREF_GREEN_SKIN_OWNED = "greenSkinOwned";

    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage stage;
    private AssetManager manager;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;
    private BitmapFont smallFont;
    private Texture rowTexture;

    public ShopScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        manager = new AssetManager();
        manager.load("backgrounds/bg_main.png",             Texture.class);
        manager.load("sprites/button_green.png",            Texture.class);
        manager.load("sprites/button_green_pressed.png",    Texture.class);
        manager.load("sprites/button_yellow.png",           Texture.class);
        manager.load("sprites/button_yellow_pressed.png",   Texture.class);
        manager.load("sprites/button_grey.png",             Texture.class);
        manager.load("sprites/button_grey_pressed.png",     Texture.class);
        manager.load("sprites/button_blue.png",             Texture.class);
        manager.load("sprites/button_blue_pressed.png",     Texture.class);
        manager.load("sprites/player_ship.png",             Texture.class);
        manager.load("sprites/player_ship_alt.png",         Texture.class);
        manager.load("sprites/icon_star.png",               Texture.class);
        manager.finishLoading();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.04f, 0.055f, 0.15f, 0.80f));
        pixmap.fill();
        rowTexture = new Texture(pixmap);
        pixmap.dispose();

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

        buildUI();
        setupInput();
    }

    private void setupInput() {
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

    private void refreshUI() {
        stage.clear();
        buildUI();
    }

    private TextButton.TextButtonStyle makeButtonStyle(String up, String down) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = bodyFont;
        s.up   = new TextureRegionDrawable(manager.get(up,   Texture.class));
        s.down = new TextureRegionDrawable(manager.get(down, Texture.class));
        s.fontColor = Color.WHITE;
        return s;
    }

    private void buildUI() {
        Image bg = new Image(manager.get("backgrounds/bg_main.png", Texture.class));
        bg.setSize(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage.addActor(bg);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int stars = prefs.getInteger(Constants.PREF_STARS, 0);

        Label.LabelStyle titleStyle  = new Label.LabelStyle(titleFont, Color.CYAN);
        Label.LabelStyle bodyStyle   = new Label.LabelStyle(bodyFont,  Color.WHITE);
        Label.LabelStyle smallStyle  = new Label.LabelStyle(smallFont, Color.GRAY);
        Label.LabelStyle yellowStyle = new Label.LabelStyle(bodyFont,  Color.YELLOW);
        Label.LabelStyle greenStyle  = new Label.LabelStyle(smallFont, new Color(0.2f, 1f, 0.2f, 1f));
        Label.LabelStyle sectionStyle= new Label.LabelStyle(bodyFont,  Color.CYAN);

        TextureRegionDrawable rowBg = new TextureRegionDrawable(rowTexture);

        Table root = new Table();
        root.setFillParent(true);
        root.top().padTop(40f).padLeft(20f).padRight(20f);

        // ── Header row ────────────────────────────────────────────────────────
        Table headerRow = new Table();
        headerRow.add(new Label("SHOP", titleStyle)).expandX().left();
        Table walletRow = new Table();
        walletRow.add(new Image(manager.get("sprites/icon_star.png", Texture.class)))
            .size(28f, 28f).padRight(6f);
        walletRow.add(new Label(String.valueOf(stars), yellowStyle));
        headerRow.add(walletRow).right();
        root.add(headerRow).fillX().padBottom(24f).row();

        // ── Power-ups section ─────────────────────────────────────────────────
        root.add(new Label("POWER-UPS", sectionStyle)).left().padBottom(10f).row();

        // Shield
        boolean shieldActive = prefs.getBoolean(Constants.PREF_SHIELD_ACTIVE, false);
        addPowerUpRow(root, prefs, stars, rowBg, bodyStyle, smallStyle, greenStyle,
            "Shield",
            "5 sec invincibility on next run",
            Constants.PRICE_SHIELD,
            Constants.PREF_SHIELD_ACTIVE,
            shieldActive);

        // Magnet
        boolean magnetActive = prefs.getBoolean(Constants.PREF_MAGNET_ACTIVE, false);
        addPowerUpRow(root, prefs, stars, rowBg, bodyStyle, smallStyle, greenStyle,
            "Coin Magnet",
            "2x stars for 10 sec next run",
            Constants.PRICE_MAGNET,
            Constants.PREF_MAGNET_ACTIVE,
            magnetActive);

        // 2x Score
        boolean scoreMultActive = prefs.getBoolean(Constants.PREF_SCORE_MULT_ACTIVE, false);
        addPowerUpRow(root, prefs, stars, rowBg, bodyStyle, smallStyle, greenStyle,
            "2x Score",
            "Double all points for next run",
            Constants.PRICE_SCORE_MULT,
            Constants.PREF_SCORE_MULT_ACTIVE,
            scoreMultActive);

        // ── Ship skins section ────────────────────────────────────────────────
        root.add(new Label("SHIP SKINS", sectionStyle)).left().padTop(18f).padBottom(10f).row();

        int currentSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        boolean greenOwned = prefs.getBoolean(PREF_GREEN_SKIN_OWNED, false);

        // Default ship
        {
            Table row = new Table();
            row.background(rowBg);
            row.pad(12f);
            row.add(new Image(manager.get("sprites/player_ship.png", Texture.class)))
                .size(50f, 50f).padRight(16f);
            Table info = new Table();
            info.add(new Label("Blue Ship (default)", bodyStyle)).left().row();
            info.add(new Label("Free", new Label.LabelStyle(smallFont, Color.YELLOW))).left().row();
            row.add(info).expandX().left();

            if (currentSkin == 0) {
                row.add(new Label("EQUIPPED", greenStyle)).right();
            } else {
                TextButton equipBtn = new TextButton("EQUIP",
                    makeButtonStyle("sprites/button_blue.png", "sprites/button_blue_pressed.png"));
                equipBtn.addListener(new ChangeListener() {
                    @Override public void changed(ChangeEvent event, Actor actor) {
                        Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                        p.putInteger(Constants.PREF_SKIN, 0);
                        p.flush();
                        refreshUI();
                    }
                });
                row.add(equipBtn)
                    .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).right();
            }
            root.add(row).fillX().padBottom(12f).row();
        }

        // Green ship
        {
            Table row = new Table();
            row.background(rowBg);
            row.pad(12f);
            row.add(new Image(manager.get("sprites/player_ship_alt.png", Texture.class)))
                .size(50f, 50f).padRight(16f);
            Table info = new Table();
            info.add(new Label("Green Ship", bodyStyle)).left().row();
            info.add(new Label(Constants.PRICE_SKIN_GREEN + " STARS", yellowStyle)).left().row();
            row.add(info).expandX().left();

            if (currentSkin == 1) {
                row.add(new Label("EQUIPPED", greenStyle)).right();
            } else if (greenOwned) {
                TextButton equipBtn = new TextButton("EQUIP",
                    makeButtonStyle("sprites/button_blue.png", "sprites/button_blue_pressed.png"));
                equipBtn.addListener(new ChangeListener() {
                    @Override public void changed(ChangeEvent event, Actor actor) {
                        Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                        p.putInteger(Constants.PREF_SKIN, 1);
                        p.flush();
                        refreshUI();
                    }
                });
                row.add(equipBtn)
                    .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).right();
            } else {
                // Not owned — show BUY if enough stars
                boolean canAfford = stars >= Constants.PRICE_SKIN_GREEN;
                String btnLabel = canAfford ? "BUY" : "BUY";
                TextButton buyBtn = new TextButton(btnLabel,
                    canAfford
                        ? makeButtonStyle("sprites/button_green.png", "sprites/button_green_pressed.png")
                        : makeButtonStyle("sprites/button_grey.png",  "sprites/button_grey_pressed.png"));
                buyBtn.setDisabled(!canAfford);
                buyBtn.addListener(new ChangeListener() {
                    @Override public void changed(ChangeEvent event, Actor actor) {
                        Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                        int bal = p.getInteger(Constants.PREF_STARS, 0);
                        if (bal < Constants.PRICE_SKIN_GREEN) return;
                        p.putInteger(Constants.PREF_STARS, bal - Constants.PRICE_SKIN_GREEN);
                        p.putBoolean(PREF_GREEN_SKIN_OWNED, true);
                        p.putInteger(Constants.PREF_SKIN, 1);
                        p.flush();
                        refreshUI();
                    }
                });
                row.add(buyBtn)
                    .size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).right();
            }
            root.add(row).fillX().padBottom(12f).row();
        }

        // ── Back button ───────────────────────────────────────────────────────
        TextButton backBtn = new TextButton("MAIN MENU",
            makeButtonStyle("sprites/button_grey.png", "sprites/button_grey_pressed.png"));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
        root.add(backBtn).size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT)
            .padTop(20f).row();

        stage.addActor(root);
    }

    /** Adds one power-up row. Handles buy / active state display and purchase logic. */
    private void addPowerUpRow(Table root, Preferences prefs, int stars,
                               TextureRegionDrawable rowBg,
                               Label.LabelStyle bodyStyle,
                               Label.LabelStyle smallStyle,
                               Label.LabelStyle greenStyle,
                               String name, String desc,
                               int price, String activePrefKey, boolean isActive) {
        Table row = new Table();
        row.background(rowBg);
        row.pad(12f);

        Table info = new Table();
        info.add(new Label(name, bodyStyle)).left().row();
        info.add(new Label(desc, smallStyle)).left().row();
        info.add(new Label(price + " STARS", new Label.LabelStyle(smallFont, Color.YELLOW))).left().row();
        row.add(info).expandX().left();

        if (isActive) {
            row.add(new Label("ACTIVE", greenStyle)).right();
        } else {
            boolean canAfford = stars >= price;
            TextButton buyBtn = new TextButton("BUY",
                canAfford
                    ? makeButtonStyle("sprites/button_green.png", "sprites/button_green_pressed.png")
                    : makeButtonStyle("sprites/button_grey.png",  "sprites/button_grey_pressed.png"));
            buyBtn.setDisabled(!canAfford);
            final String prefKey = activePrefKey;
            final int p2 = price;
            buyBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                    int bal = p.getInteger(Constants.PREF_STARS, 0);
                    if (bal < p2) return;
                    p.putInteger(Constants.PREF_STARS, bal - p2);
                    p.putBoolean(prefKey, true);
                    p.flush();
                    refreshUI();
                }
            });
            row.add(buyBtn).size(Constants.BUTTON_SECONDARY_WIDTH, Constants.BUTTON_SECONDARY_HEIGHT).right();
        }
        root.add(row).fillX().padBottom(10f).row();
    }

    @Override public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show()   { setupInput(); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override public void dispose() {
        stage.dispose();
        manager.dispose();
        titleFont.dispose();
        bodyFont.dispose();
        smallFont.dispose();
        rowTexture.dispose();
    }
}
