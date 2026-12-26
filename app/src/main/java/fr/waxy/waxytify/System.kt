package fr.waxy.waxytify

import android.app.*
import android.appwidget.*
import android.content.*
import android.os.Build
import android.service.notification.*
import android.service.quicksettings.*
import android.widget.RemoteViews
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import java.time.LocalDateTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

private val Context.data by preferencesDataStore("waxytify")
val gson=Gson()
fun decode(s:String):Config{
    val raw=com.google.gson.JsonParser.parseString(s).asJsonObject
    require(raw.keySet().containsAll(listOf("enabled","profiles","index","allow")))
    raw["profiles"].asJsonArray.forEach{p->
        p.asJsonObject["groups"].asJsonArray.forEach{g->
            require(g.asJsonObject.keySet().containsAll(listOf("apps","mode","days","start","end","scheduled")))
        }
    }
    return gson.fromJson(raw,Config::class.java).also{require(it.valid())}
}
val Context.app get()=applicationContext as Waxy
fun Context.access()=runCatching { getSystemService(NotificationManager::class.java)
    .isNotificationListenerAccessGranted(ComponentName(this,Filter::class.java)) }.getOrDefault(false)

class Waxy:Application(){
 val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
 val state=MutableStateFlow<Config?>(null)
 val online=MutableStateFlow(false)
 val failed=MutableStateFlow(false)
 private val key=stringPreferencesKey("config")
 private fun fail(){state.value=null; failed.value=true}
 override fun onCreate(){
    super.onCreate()
    scope.launch {
        runCatching {
            val raw=data.data.first()[key]
            publish(raw?.let(::decode)?:Config())
        }.onFailure{fail()}
    }
 }
 private fun publish(c:Config){
    state.value=c
    runCatching { widget(this,c) }
 }
 private val lock=kotlinx.coroutines.sync.Mutex()
 fun change(f:(Config)->Config){
    scope.launch {
        lock.lock()
        try {
            val c=state.value?:return@launch
            val n=f(c)
            require(n.valid())
            data.edit{it[key]=gson.toJson(n)}
            publish(n)
        }catch(e:Exception){fail()}finally{lock.unlock()}
    }
 }
}
fun essential(category:String?,flags:Int,system:Boolean)=system ||
 category in setOf("call","missed_call","alarm","emergency","sys","service","transport","navigation","reminder","safety","stopwatch") ||
 flags and (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_NO_CLEAR or Notification.FLAG_FOREGROUND_SERVICE or Notification.FLAG_INSISTENT)!=0

class Filter:NotificationListenerService(){
 override fun onListenerConnected(){app.online.value=true}
 override fun onListenerDisconnected(){app.online.value=false}
 override fun onDestroy(){app.online.value=false;super.onDestroy()}
 override fun onNotificationPosted(s:StatusBarNotification){
    val c=app.state.value?:return
    if(!c.enabled || !app.online.value || !access())return
    runCatching {
        val pkg=s.packageName
        if(pkg==packageName || pkg==getSystemService(android.telecom.TelecomManager::class.java).defaultDialerPackage)return
        val n=s.notification
        if(n.extras?.getString(Notification.EXTRA_TEMPLATE)?.endsWith("CallStyle")==true)return
        if(!s.isClearable || !c.blocks(pkg,LocalDateTime.now(),true,essential(n.category,n.flags,false)))return
        val info=packageManager.getApplicationInfo(pkg,0)
        if(info.uid!=s.uid || info.flags and (android.content.pm.ApplicationInfo.FLAG_SYSTEM or android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)!=0 || n.fullScreenIntent!=null)return
        cancelNotification(s.key)
        app.change{it.copy(count=it.count+1)}
    }.onFailure { if(it !is android.content.pm.PackageManager.NameNotFoundException) app.online.value=false }
 }
}
fun Context.panel()=PendingIntent.getActivity(this,7,Intent(this,Panel::class.java)
 .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE)
class Quick:TileService(){
 private var job:Job?=null
 override fun onStartListening(){
    super.onStartListening()
    job?.cancel()
    job=app.scope.launch {
        combine(app.state,app.online){c,on->c to on}.collect{(c,on)->
            val ok=c?.enabled==true && on && access()
            qsTile?.apply{
                state=if(ok)Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                val name=c?.current?.name?:"…"
                label=if(Build.VERSION.SDK_INT>=29)"WaxyTify" else name
                if(Build.VERSION.SDK_INT>=29)subtitle=name+if(c?.enabled==true&&!ok)" · hors ligne" else ""
                contentDescription="WaxyTify · $name"
                updateTile()
            }
        }
    }
 }
 override fun onStopListening(){job?.cancel();super.onStopListening()}
 override fun onDestroy(){job?.cancel();super.onDestroy()}
 override fun onClick(){
    val open=Runnable{
        if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(panel())
        else startActivityAndCollapse(Intent(this,Panel::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    if(isLocked)unlockAndRun(open) else open.run()
 }
}
fun widget(ctx:Context,c:Config){
 val views=RemoteViews(ctx.packageName,R.layout.widget)
 views.setTextViewText(R.id.open,"WaxyTify  ·  "+if(c.enabled)c.current.name else "En pause")
 views.setOnClickPendingIntent(R.id.open,ctx.panel())
 AppWidgetManager.getInstance(ctx).updateAppWidget(ComponentName(ctx,Widget::class.java),views)
}
class Widget:AppWidgetProvider(){
 override fun onUpdate(context:Context,manager:AppWidgetManager,ids:IntArray){
    context.app.state.value?.let{widget(context,it)}
 }
}
