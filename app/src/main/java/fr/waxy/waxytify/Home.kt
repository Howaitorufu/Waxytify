package fr.waxy.waxytify

import android.app.*
import android.content.*
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

class Panel:Main()
open class Main:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
    super.onCreate(savedInstanceState)
    val small=this is Panel
    if(!small)enableEdgeToEdge()
    setContent {
        val c by app.state.collectAsState()
        val failure by app.failed.collectAsState()
        val dark=when(c?.theme){1->false;2->true;else->isSystemInDarkTheme()}
        if(!small)SideEffect{androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).isAppearanceLightStatusBars=!dark}
        MaterialTheme(if(dark) darkColorScheme(primary=Color(0xFFCABEFF),background=Color(0xFF13121D),surface=Color(0xFF211F30))
        else lightColorScheme(primary=Color(0xFF5438BC),background=Color(0xFFF5F4FB),surface=Color.White)){
            Surface(if(small)Modifier.width(360.dp).heightIn(max=530.dp) else Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
                c?.let{Home(it,small)}?:Text(if(failure)"Stockage indisponible · filtrage suspendu" else "Chargement…",Modifier.padding(28.dp))
            }
        }
    }
 }
}
@Composable fun Block(content:@Composable ColumnScope.()->Unit){
 Surface(shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()){
    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)
 }
}
@Composable fun Line(name:String,note:String="",click:(()->Unit)?=null,end:@Composable ()->Unit={}){
 Row(verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f).then(if(click==null)Modifier else Modifier.clickable(onClick=click)).padding(vertical=6.dp)){
        Text(name,fontWeight=FontWeight.Bold)
        if(note.isNotBlank())Text(note,style=MaterialTheme.typography.bodySmall,color=LocalContentColor.current.copy(alpha=.78f))
    }
    end()
 }
}
@Composable fun Action(label:String,f:()->Unit){TextButton(onClick=f){Text(label)}}
fun Main.open(i:Intent){
 runCatching{startActivity(i)}.onFailure{Toast.makeText(this,"Option indisponible",Toast.LENGTH_SHORT).show()}
}
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun Main.HomeHeader(settings:()->Unit){
 // Keep each pair together if large accessibility fonts require a second line.
 BoxWithConstraints(Modifier.fillMaxWidth()){
    val narrow=maxWidth<324.dp
    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        Row(Modifier.heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically){
            Image(androidx.compose.ui.res.painterResource(R.drawable.logo),null,Modifier.size(if(narrow)32.dp else 38.dp))
            Text("WaxyTify",Modifier.padding(start=if(narrow)6.dp else 10.dp),
                style=if(narrow)MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                fontWeight=FontWeight.Bold)
        }
        Row(verticalAlignment=Alignment.CenterVertically){
            TextButton(onClick={
                open(Intent(Intent.ACTION_VIEW,Uri.parse("https://ko-fi.com/waxy360")).addCategory(Intent.CATEGORY_BROWSABLE))
            }){Text("☕ Don")}
            Action("Réglages",settings)
        }
    }
 }
}
@Composable fun Main.Home(c:Config,small:Boolean){
 var page by remember{mutableStateOf(if(intent.action==TileService.ACTION_QS_TILE_PREFERENCES)"Réglages" else "")}
 var edit by remember{mutableStateOf<Group?>(null)}
 var menu by remember{mutableStateOf(false)}
 var now by remember{mutableStateOf(ZonedDateTime.now())}
 val online by app.online.collectAsState()
 LaunchedEffect(Unit){while(true){delay(1500);now=ZonedDateTime.now()}}
 val connected=online&&access()
 val restricted=getSystemService(ActivityManager::class.java).isBackgroundRestricted
 val status=when{
    !access()->"Accès aux notifications requis"
    !connected->"Service déconnecté"
    restricted->"Actif · batterie restreinte"
    else->"Service connecté"
 }
 val p=c.current
 if(page!="")BackHandler{page=""}
 Column(Modifier.then(if(small)Modifier else Modifier.safeDrawingPadding()).padding(horizontal=18.dp)){
  if(page=="" && !small)HomeHeader{page="Réglages"}
  else Row(verticalAlignment=Alignment.CenterVertically){
    if(page!="")Action("‹ Retour"){page=""} else Image(androidx.compose.ui.res.painterResource(R.drawable.logo),null,Modifier.size(38.dp))
    Text(page.ifEmpty{"WaxyTify"},Modifier.weight(1f).padding(10.dp),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
    if(page=="")Action("Fermer"){finish()}
  }
  Column(Modifier.weight(1f,fill=!small).verticalScroll(rememberScrollState()).padding(vertical=8.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    when(page){
      "Profils"->Profiles(c,app){page=""}
      "Réglages"->{
        Block {
            Line("Service de notifications",status)
            Action("Gérer l’accès"){open(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))}
            Action("Batterie et application"){open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:$packageName")))}
            Action("Ajouter la tuile WaxyTify"){
                if(Build.VERSION.SDK_INT>=33)getSystemService(StatusBarManager::class.java).requestAddTileService(
                    ComponentName(this@Home,Quick::class.java),"WaxyTify",Icon.createWithResource(this@Home,R.drawable.tile),mainExecutor){
                    Toast.makeText(this@Home,when(it){1->"Déjà ajoutée";2->"Tuile ajoutée";else->"Modifiez le panneau pour ajouter WaxyTify"},Toast.LENGTH_LONG).show()
                } else Toast.makeText(this@Home,"Panneau rapide → Modifier → WaxyTify",Toast.LENGTH_LONG).show()
            }
        }
        Block{
            Text("Apparence",fontWeight=FontWeight.Bold)
            Row{listOf("Système","Clair","Sombre").forEachIndexed{i,s->FilterChip(c.theme==i,{app.change{it.copy(theme=i)}},{Text(s)})}}
        }
        Block{
            Text("Confidentialité",fontWeight=FontWeight.Bold)
            val last by app.lastDecision.collectAsState()
            if(last.isNotEmpty())Text("Dernière décision pour un groupe actif · $last")
            Text("Seuls les compteurs de retrait sont conservés sur disque. La dernière décision reste en mémoire, sans contenu de message.")
            Text("Android peut afficher ou faire sonner une notification avant son retrait. Les appels signalés comme tels, y compris VoIP, les alarmes, les alertes plein écran, les applications système et les notifications persistantes sont protégés.")
            Text("Les notifications déjà présentes restent en place. Une confirmation correspond à un retrait signalé par Android après une demande. Les anciennes demandes ne sont pas vérifiables.")
            Text("Sur One UI, si le service se déconnecte, vérifiez les limites d’utilisation en arrière-plan et les applications en veille profonde.")
        }
        Block{UpdateSettings(c)}
      }
      else->{
        Surface(shape=RoundedCornerShape(26.dp),color=Color(if(c.enabled)0xFF4733AF else 0xFF292643),contentColor=Color.White){
            Column(Modifier.padding(18.dp)){
                Line(if(c.enabled)"Filtrage activé" else "En pause",status,{open(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))}){
                    Switch(c.enabled,{v->app.change{it.copy(enabled=v)}})
                }
                Box{
                    OutlinedButton({menu=true},colors=ButtonDefaults.outlinedButtonColors(contentColor=Color(0xFFBBFFE6))){
                        Text("Profil  ·  ${p.name}  ▾")
                    }
                    DropdownMenu(menu,{menu=false}){c.profiles.forEachIndexed{i,a->
                        DropdownMenuItem({Text(a.name)},{app.change{it.copy(index=i)};menu=false})
                    }}
                }
                if(!small)Text("Demandes de retrait · ${c.count}    Retraits confirmés · ${c.confirmed}",style=MaterialTheme.typography.labelMedium)
            }
        }
        if(!small)Row{Action("Profils"){page="Profils"};Action("Exceptions (${c.allow.size})"){page="Exceptions"}}
        if(p.groups.isEmpty())Text("Aucun groupe dans ce profil. Toutes les applications sont autorisées.")
        p.groups.forEach{g->
          Block {
            val active=g.active(now.toLocalDateTime())
            val next=remember(g,now.toEpochSecond()/60,now.zone){g.next(now)}
            Line(g.icon+"  "+g.name,"${g.apps.size} appli(s) · "+when(g.mode){Mode.AUTO->"Auto";Mode.ON->"Forcé actif";Mode.OFF->"Forcé inactif"},
                if(small)null else {{edit=g}}){
                Switch(active,{v->app.change{cfg->cfg.groups(cfg.current.groups.map{if(it.key==g.key)it.copy(mode=if(v)Mode.ON else Mode.OFF)else it})}})
            }
            if(next!=null)Text((if(active)"Fin " else "Début ")+next.format(DateTimeFormatter.ofPattern("EEE HH:mm",Locale.FRANCE)),color=MaterialTheme.colorScheme.primary)
            if(!small)Row(Modifier.horizontalScroll(rememberScrollState())){
                Action("Modifier"){edit=g}
                Action("Dupliquer"){app.change{it.groups(it.current.groups+g.copy(key=id(),name=g.name+" (copie)",mode=Mode.OFF))}}
                if(g.scheduled && g.mode!=Mode.AUTO)Action("Auto"){app.change{cfg->cfg.groups(cfg.current.groups.map{if(it.key==g.key)it.copy(mode=Mode.AUTO)else it})}}
            }
          }
        }
        if(!small)Button({edit=Group()},Modifier.fillMaxWidth()){Text("＋ Créer un groupe")}
        if(small)Button({app.change{it.copy(enabled=false)}},Modifier.fillMaxWidth()){Text("Tout désactiver")}
        if(!small)Text("Les interrupteurs des groupes forcent leur état, même en mode auto. La pause générale garde vos choix.",style=MaterialTheme.typography.bodySmall)
      }
    }
  }
 }
 if(page=="Exceptions")Picker(c.allow,{page=""}){a->app.change{it.copy(allow=a)};page=""}
 edit?.let{g->Editor(g,p.groups.any{it.key==g.key},{edit=null}){replacement->
    app.change{cfg->
        val list=cfg.current.groups
        cfg.groups(if(replacement==null) list.filterNot{it.key==g.key} else if(list.none{it.key==g.key}) list+replacement else list.map{if(it.key==g.key)replacement else it})
    }
    edit=null
 }}
 if(!small)Updates(c)
}
