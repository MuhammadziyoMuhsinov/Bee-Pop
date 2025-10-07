package com.butterfly.beepop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BeePopGame extends Game {
    public SpriteBatch batch;
    public Assets assets;
    public Music music;
    public Preferences prefs;

    @Override
    public void create() {
        batch = new SpriteBatch();
        assets = new Assets();
        assets.loadAll();
        assets.finishLoading();

        prefs = Gdx.app.getPreferences("beepop_prefs");
        boolean muted = prefs.getBoolean("muted", false);

        music = Gdx.audio.newMusic(Gdx.files.internal("game_song.wav"));
        music.setLooping(true);
        music.setVolume(muted ? 0f : 1f);
        music.play();

        setScreen(new MainMenuScreen(this));
    }

    public void toggleMute() {
        boolean willMute = music.getVolume() > 0.01f;
        music.setVolume(willMute ? 0f : 1f);
        prefs.putBoolean("muted", willMute);
        prefs.flush();
    }

    @Override
    public void dispose() {
        if (music != null) music.dispose();
        if (assets != null) assets.dispose();
        if (batch != null) batch.dispose();
        super.dispose();
    }
}
