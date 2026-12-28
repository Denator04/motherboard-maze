package pl.okienkowe.lab6.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.List;

import pl.okienkowe.lab6.R;
import pl.okienkowe.lab6.data.AssetLevelRepository;
import pl.okienkowe.lab6.data.PrefsKeyValueStore;
import pl.okienkowe.lab6.game.Level;
import pl.okienkowe.lab6.game.ScoreBook;

public class MainActivity extends Activity {
    private AssetLevelRepository levels;
    private ScoreBook scoreBook;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        levels = new AssetLevelRepository(getAssets());
        scoreBook = new ScoreBook(new PrefsKeyValueStore(this));
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        ListView list = findViewById(R.id.level_list);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_LEVEL, position);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<String> rows = new ArrayList<>();
        int number = 1;
        for (Level level : levels.loadAll()) {
            rows.add(getString(R.string.level_row, number++, level.getName(), (int) level.getTimeLimit(),
                    ScoreBook.formatTime(scoreBook.getBestTimeMillis(level.getId())),
                    scoreBook.getBestScore(level.getId())));
        }
        adapter.clear();
        adapter.addAll(rows);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_reset) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.reset_title)
                    .setMessage(R.string.reset_message)
                    .setPositiveButton(R.string.reset_yes, (d, w) -> {
                        scoreBook.clear();
                        refresh();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        }
        if (item.getItemId() == R.id.action_help) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.help_title)
                    .setMessage(R.string.help_text)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
