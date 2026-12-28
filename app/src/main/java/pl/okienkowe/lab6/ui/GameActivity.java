package pl.okienkowe.lab6.ui;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import pl.okienkowe.lab6.R;
import pl.okienkowe.lab6.data.AssetLevelRepository;
import pl.okienkowe.lab6.data.PrefsKeyValueStore;
import pl.okienkowe.lab6.game.GameEvent;
import pl.okienkowe.lab6.game.GameListener;
import pl.okienkowe.lab6.game.GameRules;
import pl.okienkowe.lab6.game.GameState;
import pl.okienkowe.lab6.game.GameWorld;
import pl.okienkowe.lab6.game.ScoreBook;
import pl.okienkowe.lab6.game.TiltFilter;

public class GameActivity extends Activity implements SensorEventListener, GameListener {
    public static final String EXTRA_LEVEL = "level";
    private static final String KEY_WORLD = "world";
    private static final String KEY_LEVEL = "levelIndex";
    private static final float KEY_TILT = 5f;

    private AssetLevelRepository levels;
    private ScoreBook scoreBook;
    private SensorManager sensorManager;
    private Sensor sensor;
    private final TiltFilter tilt = new TiltFilter(0.2f, 0.3f);

    private GameView gameView;
    private View overlay;
    private TextView overlayTitle;
    private TextView overlayText;
    private Button primaryButton;

    private GameWorld world;
    private int levelIndex;
    private boolean paused;
    private ScoreBook.Result result;
    private float keyX;
    private float keyY;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        gameView = findViewById(R.id.game_view);
        overlay = findViewById(R.id.overlay);
        overlayTitle = findViewById(R.id.overlay_title);
        overlayText = findViewById(R.id.overlay_text);
        primaryButton = findViewById(R.id.button_primary);
        findViewById(R.id.button_menu).setOnClickListener(v -> finish());
        findViewById(R.id.button_calibrate).setOnClickListener(v -> {
            tilt.calibrate();
            Toast.makeText(this, R.string.calibrated, Toast.LENGTH_SHORT).show();
        });

        levels = new AssetLevelRepository(getAssets());
        scoreBook = new ScoreBook(new PrefsKeyValueStore(this));
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (sensor == null) {
            sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (sensor == null) {
            Toast.makeText(this, R.string.no_sensor, Toast.LENGTH_LONG).show();
        }

        if (savedInstanceState != null && savedInstanceState.getSerializable(KEY_WORLD) != null) {
            levelIndex = savedInstanceState.getInt(KEY_LEVEL);
            world = (GameWorld) savedInstanceState.getSerializable(KEY_WORLD);
            world.setListener(this);
            gameView.setWorld(world);
            paused = true;
        } else {
            startLevel(getIntent().getIntExtra(EXTRA_LEVEL, 0));
        }
    }

    private void startLevel(int index) {
        levelIndex = index;
        world = new GameWorld(levels.load(index), System.nanoTime());
        world.setListener(this);
        gameView.setWorld(world);
        setTitle(world.getLevel().getName());
        paused = false;
        result = null;
        overlay.setVisibility(View.GONE);
        gameView.resume();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensor != null) {
            tilt.reset();
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME);
        }
        if (world.getState() == GameState.RUNNING && paused) {
            showPause();
        } else if (world.getState() == GameState.RUNNING) {
            gameView.resume();
        } else {
            showEnd();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        gameView.pause();
        if (world.getState() == GameState.RUNNING) {
            paused = true;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_LEVEL, levelIndex);
        outState.putSerializable(KEY_WORLD, world);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        tilt.update(event.values[0], event.values[1], displayRotation());
        gameView.setTilt(tilt.getX() + keyX, tilt.getY() + keyY);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @SuppressWarnings("deprecation")
    private int displayRotation() {
        return getWindowManager().getDefaultDisplay().getRotation();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (applyKey(keyCode, KEY_TILT)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (applyKey(keyCode, 0f)) {
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    private boolean applyKey(int keyCode, float value) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                keyX = -value;
                break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                keyX = value;
                break;
            case KeyEvent.KEYCODE_DPAD_UP:
                keyY = -value;
                break;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                keyY = value;
                break;
            default:
                return false;
        }
        gameView.setTilt(tilt.getX() + keyX, tilt.getY() + keyY);
        return true;
    }

    @Override
    public void onGameEvent(GameEvent event) {
        switch (event) {
            case SHORT_CIRCUIT:
            case VIRUS_HIT:
                gameView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                toast(event == GameEvent.SHORT_CIRCUIT ? R.string.event_short : R.string.event_virus);
                break;
            case WALL_HIT:
                gameView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                break;
            case NEW_VIRUS:
                toast(R.string.event_new_virus);
                break;
            case HEATSINK_COLLECTED:
                toast(R.string.event_heatsink);
                break;
            case PASTE_COLLECTED:
                toast(R.string.event_paste);
                break;
            case LEVEL_COMPLETE:
            case TIME_UP:
            case GAME_OVER:
                gameView.pause();
                gameView.post(this::showEnd);
                break;
            default:
                break;
        }
    }

    private void toast(int text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private void showPause() {
        gameView.pause();
        overlayTitle.setText(R.string.paused);
        overlayText.setText(R.string.paused_hint);
        primaryButton.setText(R.string.resume);
        primaryButton.setOnClickListener(v -> {
            paused = false;
            overlay.setVisibility(View.GONE);
            tilt.reset();
            gameView.resume();
        });
        overlay.setVisibility(View.VISIBLE);
    }

    private void showEnd() {
        String levelId = world.getLevel().getId();
        if (world.getState() == GameState.WON) {
            if (result == null) {
                result = scoreBook.submit(levelId, world.getElapsedMillis(), world.getScore());
            }
            overlayTitle.setText(R.string.level_complete);
            StringBuilder sb = new StringBuilder();
            sb.append(getString(R.string.result_time, ScoreBook.formatTime(world.getElapsedMillis())));
            if (result.newBestTime) {
                sb.append("  ★ ").append(getString(R.string.new_record));
            }
            sb.append('\n').append(getString(R.string.result_score, world.getScore()));
            if (result.newBestScore) {
                sb.append("  ★ ").append(getString(R.string.new_record));
            }
            sb.append('\n').append(getString(R.string.best_time,
                    ScoreBook.formatTime(scoreBook.getBestTimeMillis(levelId))));
            overlayText.setText(sb);
            boolean hasNext = levelIndex + 1 < levels.count();
            primaryButton.setText(hasNext ? R.string.next_level : R.string.play_again);
            primaryButton.setOnClickListener(v -> startLevel(hasNext ? levelIndex + 1 : levelIndex));
        } else {
            overlayTitle.setText(world.getLives() <= 0 ? R.string.game_over : R.string.time_up);
            overlayText.setText(getString(R.string.result_score, world.getScore()) + "\n"
                    + getString(R.string.lives_left, world.getLives(), GameRules.START_LIVES));
            primaryButton.setText(R.string.play_again);
            primaryButton.setOnClickListener(v -> startLevel(levelIndex));
        }
        overlay.setVisibility(View.VISIBLE);
    }
}
