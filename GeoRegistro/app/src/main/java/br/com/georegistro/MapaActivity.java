package br.com.georegistro;

import android.app.Activity;
import android.os.Bundle;
import android.database.Cursor;
import android.widget.FrameLayout;
import android.widget.TextView;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.CopyrightOverlay;
import java.io.File;

public class MapaActivity extends Activity {
    private MapView mapa;
    private DatabaseHelper db;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        org.osmdroid.config.IConfigurationProvider config = Configuration.getInstance();
        config.load(this, getSharedPreferences("mapa", MODE_PRIVATE));
        config.setUserAgentValue(getPackageName()+"/1.0");
        config.setOsmdroidBasePath(new File(getCacheDir(), "osmdroid"));
        config.setOsmdroidTileCache(new File(getCacheDir(), "osmdroid/tiles"));
        setContentView(R.layout.activity_mapa);
        db = new DatabaseHelper(this);
        findViewById(R.id.retornar).setOnClickListener(v -> finish());
        mapa = new MapView(this);
        ((FrameLayout)findViewById(R.id.map_container)).addView(mapa,
            new FrameLayout.LayoutParams(-1,-1));
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(13.0);
        GeoPoint primeiro = null;
        int total = 0;
        try (Cursor c = db.listar()) {
            while (c.moveToNext()) {
                int lat = c.getColumnIndexOrThrow("latitude"), lon = c.getColumnIndexOrThrow("longitude");
                if (c.isNull(lat) || c.isNull(lon)) continue;
                GeoPoint ponto = new GeoPoint(c.getDouble(lat), c.getDouble(lon));
                Marker marcador = new Marker(mapa);
                marcador.setPosition(ponto);
                marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marcador.setTitle(c.getString(c.getColumnIndexOrThrow("titulo")));
                mapa.getOverlays().add(marcador);
                if (primeiro == null) primeiro = ponto;
                total++;
            }
        }
        mapa.getOverlays().add(new CopyrightOverlay(this));
        mapa.getController().setCenter(primeiro == null ? new GeoPoint(-12.9714,-38.5014) : primeiro);
        ((TextView)findViewById(R.id.info)).setText(total+" registro(s) com localização • © OpenStreetMap contributors");
        mapa.invalidate();
    }
    @Override protected void onResume(){super.onResume();if(mapa!=null)mapa.onResume();}
    @Override protected void onPause(){if(mapa!=null)mapa.onPause();super.onPause();}
    @Override protected void onDestroy(){if(mapa!=null)mapa.onDetach();if(db!=null)db.close();super.onDestroy();}
}
