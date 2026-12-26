package qa;
import android.app.*;
import android.os.Bundle;
public class Notify extends Activity {
 public void onCreate(Bundle b){
  super.onCreate(b);
  NotificationManager m=getSystemService(NotificationManager.class);
  m.createNotificationChannel(new NotificationChannel("test","Essai",3));
  String category=getIntent().getStringExtra("cat");
  m.notify(getIntent().getIntExtra("id",1),new Notification.Builder(this,"test")
     .setOngoing(getIntent().getBooleanExtra("ongoing",false)).setCategory(category).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Test WaxyTify").build());
  finish();
 }
}
