package br.com.georegistro;
import android.app.*;import android.os.*;import android.content.*;import android.database.Cursor;import android.widget.*;import java.util.*;
public class MainActivity extends Activity {
 DatabaseHelper db; ArrayList<Long> ids=new ArrayList<>();ArrayList<String> itens=new ArrayList<>();
 public void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_main);db=new DatabaseHelper(this);findViewById(R.id.novo).setOnClickListener(v->abrir(0));findViewById(R.id.mapa).setOnClickListener(v->startActivity(new Intent(this,MapaActivity.class)));ListView l=findViewById(R.id.lista);l.setOnItemClickListener((a,v,p,i)->abrir(ids.get(p)));l.setOnItemLongClickListener((a,v,p,i)->{long id=ids.get(p);new AlertDialog.Builder(this).setTitle("Excluir ocorrência?").setMessage("Esta ação não pode ser desfeita.").setNegativeButton("Cancelar",null).setPositiveButton("Excluir",(d,w)->{db.excluir(id);atualizar();}).show();return true;});}
 void abrir(long id){startActivity(new Intent(this,CadastroActivity.class).putExtra("id",id));}
 protected void onResume(){super.onResume();atualizar();}
 void atualizar(){ids.clear();itens.clear();try(Cursor c=db.listar()){while(c.moveToNext()){ids.add(c.getLong(c.getColumnIndexOrThrow("id")));itens.add(c.getString(c.getColumnIndexOrThrow("titulo"))+"\n"+c.getString(c.getColumnIndexOrThrow("descricao")));}}((TextView)findViewById(R.id.resumo)).setText(ids.size()+" ocorrência(s) • segure um registro para excluir");((ListView)findViewById(R.id.lista)).setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,itens));}
 protected void onDestroy(){db.close();super.onDestroy();}
}
