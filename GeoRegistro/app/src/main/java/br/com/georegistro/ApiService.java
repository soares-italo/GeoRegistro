package br.com.georegistro;
import java.net.*; import java.io.*; import org.json.JSONObject;
public class ApiService {
 public static String consultar(String cep) throws Exception {
  if(!cep.matches("[0-9]{8}"))throw new IllegalArgumentException("Informe 8 dígitos no CEP.");
  HttpURLConnection c=(HttpURLConnection)new URL("https://viacep.com.br/ws/"+cep+"/json/").openConnection();
  try {c.setRequestMethod("GET");c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setRequestProperty("Accept","application/json");int status=c.getResponseCode();if(status!=200)throw new IOException("HTTP "+status);
   StringBuilder s=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){String line;while((line=r.readLine())!=null)s.append(line);}
   JSONObject j=new JSONObject(s.toString());if(j.optBoolean("erro")||"true".equals(j.optString("erro")))throw new IOException("CEP não encontrado.");return j.optString("logradouro")+", "+j.optString("bairro")+", "+j.optString("localidade")+" - "+j.optString("uf");
  }finally{c.disconnect();}
 }
}
