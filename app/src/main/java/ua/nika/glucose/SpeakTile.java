package ua.nika.glucose;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Плитка «Сказати цукор» у швидких налаштуваннях. */
public class SpeakTile extends TileService {
    @Override
    public void onClick() {
        Core.speakNow(getApplicationContext(), null);
    }

    @Override
    public void onStartListening() {
        Tile t = getQsTile();
        if (t == null) return;
        Reading r = Core.last(this);
        t.setLabel(r == null ? getString(R.string.speak) : Fmt.value(this, r.mmol) + " " + Trend.arrow(r.trend));
        t.setState(Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
