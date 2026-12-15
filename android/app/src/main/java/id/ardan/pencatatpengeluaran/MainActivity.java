package id.ardan.pencatatpengeluaran;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    Ui ui; LinearLayout content; JSONArray data = new JSONArray();
    final NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id","ID"));
    protected void onCreate(Bundle b){ super.onCreate(b); ui=new Ui(this,Color.rgb(22,122,91));
        getWindow().setStatusBarColor(ui.bg); getWindow().setNavigationBarColor(ui.bg); load(); render(); }
    void load(){ try{ data=new JSONArray(getSharedPreferences("data",MODE_PRIVATE).getString("items","[]")); }catch(Exception e){data=new JSONArray();} }
    void save(){ getSharedPreferences("data",MODE_PRIVATE).edit().putString("items",data.toString()).apply(); }
    void render(){ content=ui.column(); ui.header(content,"Rp","Pengeluaran","Catatan harian, tersimpan di HP");
        long total=0; for(int i=0;i<data.length();i++) total+=data.optJSONObject(i).optLong("amount");
        ui.summary(content,"Total tercatat",rp.format(total),data.length()+" transaksi");
        ui.section(content,"Transaksi",data.length()>0?"Hapus semua":null,v->confirmClear());
        if(data.length()==0) ui.add(content,ui.empty("Belum ada pengeluaran","Tekan Tambah untuk mencatat pengeluaran pertama."));
        for(int i=data.length()-1;i>=0;i--){ JSONObject o=data.optJSONObject(i); String cat=o.optString("category","Lainnya");
            LinearLayout row=ui.listRow(cat.substring(0,1).toUpperCase(),o.optString("name"),cat+" · "+o.optString("date"),"-"+rp.format(o.optLong("amount")),ui.ink);
            final int idx=i; row.setOnLongClickListener(v->{confirmDelete(idx);return true;}); ui.add(content,row,8); }
        if(data.length()>0){ TextView hint=ui.text("Tekan lama transaksi untuk menghapus.",12,ui.muted,false); ui.add(content,hint,12); }
        Button fab=ui.fab("Tambah"); fab.setOnClickListener(v->addDialog()); setContentView(ui.screen(content,fab)); }
    void addDialog(){ LinearLayout f=ui.column(); f.setPadding(ui.dp(20),ui.dp(8),ui.dp(20),0);
        EditText name=ui.input("Nama pengeluaran",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        EditText cat=ui.input("Kategori, mis. Makan",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText amount=ui.input("Nominal, mis. 25000",InputType.TYPE_CLASS_NUMBER);
        f.addView(name); ui.space(f,10); f.addView(cat); ui.space(f,10); f.addView(amount);
        new AlertDialog.Builder(this).setTitle("Tambah pengeluaran").setView(f)
          .setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{ long a=Long.parseLong(amount.getText().toString().replaceAll("[^0-9]",""));
              if(name.getText().toString().trim().isEmpty()||a<=0) throw new Exception();
              JSONObject o=new JSONObject(); o.put("name",name.getText().toString().trim());
              o.put("category",cat.getText().toString().trim().isEmpty()?"Lainnya":cat.getText().toString().trim());
              o.put("amount",a); o.put("date",new SimpleDateFormat("d MMM yyyy",new Locale("id","ID")).format(new Date()));
              data.put(o); save(); render(); ui.toast("Pengeluaran tersimpan");
            }catch(Exception e){ ui.toast("Isi nama dan nominal yang benar"); }
          }).show(); }
    void confirmDelete(int i){ new AlertDialog.Builder(this).setTitle("Hapus transaksi?")
      .setMessage(data.optJSONObject(i).optString("name")).setNegativeButton("Batal",null)
      .setPositiveButton("Hapus",(d,w)->{data.remove(i);save();render();}).show(); }
    void confirmClear(){ new AlertDialog.Builder(this).setTitle("Hapus semua transaksi?")
      .setMessage("Catatan yang sudah dihapus tidak bisa dikembalikan.").setNegativeButton("Batal",null)
      .setPositiveButton("Hapus",(d,w)->{data=new JSONArray();save();render();}).show(); }
}
