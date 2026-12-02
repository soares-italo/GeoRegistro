package br.com.georegistro;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
public class DatabaseHelper extends SQLiteOpenHelper {
 public DatabaseHelper(Context c){super(c,"ocorrencias.db",null,1);}
 public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE ocorrencia (id INTEGER PRIMARY KEY AUTOINCREMENT, titulo TEXT NOT NULL, descricao TEXT, cep TEXT, endereco TEXT, latitude REAL, longitude REAL, foto TEXT, video TEXT)");}
 public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){throw new IllegalStateException("Migração não implementada");}
 public Cursor listar(){return getReadableDatabase().query("ocorrencia",null,null,null,null,null,"id DESC");}
 public Cursor buscar(long id){return getReadableDatabase().query("ocorrencia",null,"id=?",new String[]{String.valueOf(id)},null,null,null);}
 public long salvar(long id,ContentValues v){if(id==0)return getWritableDatabase().insertOrThrow("ocorrencia",null,v);return getWritableDatabase().update("ocorrencia",v,"id=?",new String[]{String.valueOf(id)})==1?id:-1;}
 public void excluir(long id){getWritableDatabase().delete("ocorrencia","id=?",new String[]{String.valueOf(id)});}
}
