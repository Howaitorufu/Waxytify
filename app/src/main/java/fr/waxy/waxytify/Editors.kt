package fr.waxy.waxytify

import android.app.TimePickerDialog
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.*
import java.text.Collator
import java.util.Locale

@Composable fun Sheet(
 close:()->Unit, action:String, enabled:Boolean, submit:()->Unit,
 body:@Composable ColumnScope.()->Unit
){
 // The dialog has its own window. Only the body scrolls, even with a short IME viewport.
 Dialog(close,DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
    Surface(Modifier.fillMaxSize()){
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=16.dp)){
            Row(Modifier.fillMaxWidth().padding(vertical=4.dp),
                horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically){
                TextButton(onClick=close){Text("Annuler")}
                Button(onClick=submit,enabled=enabled){Text(action)}
            }
            body()
        }
    }
 }
}
@Composable fun Profiles(c:Config,app:Waxy,close:()->Unit){
 var deleting by remember{mutableStateOf(false)}
 var draft by remember{mutableStateOf<Profile?>(null)}
 c.profiles.forEachIndexed{i,p->
    Block{
        Line(p.name,if(c.index==i)"Profil actif" else "${p.groups.size} groupe(s)"){
            Action("Choisir"){app.change{it.copy(index=i)};close()}
        }
        Row{
            Action("Modifier"){draft=p}
            Action("Dupliquer"){app.change{it.copy(profiles=it.profiles+p.copy(key=id(),name=p.name+" (copie)"))}}
        }
    }
 }
 Button({draft=Profile()}){Text("＋ Créer un profil")}
 draft?.let{d->
    val index=c.profiles.indexOfFirst{it.key==d.key}
    if(deleting)AlertDialog({deleting=false},title={Text("Supprimer le profil et tous ses groupes ?")},confirmButton={
        Action("Supprimer"){
            app.change{cfg->cfg.copy(profiles=cfg.profiles.filterNot{it.key==d.key},index=when{index==cfg.index->0;index<cfg.index->cfg.index-1;else->cfg.index},enabled=cfg.enabled&&index!=cfg.index)}
            draft=null
            deleting=false
        }
    },dismissButton={Action("Annuler"){deleting=false}})
    else Sheet({draft=null},"Enregistrer",d.name.isNotBlank(),{
        app.change{cfg->cfg.copy(profiles=if(index<0)cfg.profiles+d else cfg.profiles.map{if(it.key==d.key)d else it})}
        draft=null
    }){
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
            Text("Profil",style=MaterialTheme.typography.titleLarge)
            OutlinedTextField(d.name,{draft=d.copy(name=it)},Modifier.fillMaxWidth(),singleLine=true,label={Text("Nom")})
            if(index>=0 && c.profiles.size>1)Action("Supprimer"){deleting=true}
        }
    }
 }
}
@Composable fun Editor(original:Group,exists:Boolean,close:()->Unit,save:(Group?)->Unit){
 var g by remember{mutableStateOf(original)}
 var select by remember{mutableStateOf(false)}
 var confirm by remember{mutableStateOf(false)}
 val ctx=LocalContext.current
 Sheet(close,"Enregistrer",g.valid(),{save(g)}){
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text(if(exists)"Modifier le groupe" else "Nouveau groupe",style=MaterialTheme.typography.titleLarge)
        OutlinedTextField(g.name,{g=g.copy(name=it)},Modifier.fillMaxWidth(),label={Text("Nom du groupe")},singleLine=true)
        Row(Modifier.horizontalScroll(rememberScrollState())){
            listOf("◈","🎮","💬","🛍","💼","🌙","🔕","🏠").forEach{symbol->
                FilterChip(g.icon==symbol,{g=g.copy(icon=symbol)},{Text(symbol)})
            }
        }
        FilledTonalButton({select=true}){Text("Applications · ${g.apps.size} sélectionnée(s)")}
        Line("Planning"){Switch(g.scheduled,{g=g.copy(scheduled=it,mode=if(it)Mode.AUTO else Mode.OFF)})}
        if(g.scheduled){
            Row(Modifier.horizontalScroll(rememberScrollState())){
                listOf("Lun","Mar","Mer","Jeu","Ven","Sam","Dim").forEachIndexed{i,s->
                    val d=i+1
                    FilterChip(d in g.days,{g=g.copy(days=if(d in g.days)g.days-d else g.days+d)},{Text(s)})
                }
            }
            Row{
                listOf(g.start,g.end).forEachIndexed{i,m->
                    Action((if(i==0)"Début " else "Fin ")+"%02d:%02d".format(m/60,m%60)){
                        TimePickerDialog(ctx,{_,h,v->g=if(i==0)g.copy(start=h*60+v)else g.copy(end=h*60+v)},m/60,m%60,true).show()
                    }
                }
            }
            Text(when{g.days.isEmpty()->"Choisissez un jour.";g.start==g.end->"Heures identiques interdites.";g.end<g.start->"Fin le lendemain du jour sélectionné.";else->"Jours de début sélectionnés."})
        }
        Mode.entries.filter{it!=Mode.AUTO||g.scheduled}.forEach{m->
            Line(listOf("Forcé désactivé","Forcé activé","Automatique")[m.ordinal],click={g=g.copy(mode=m)}){
                RadioButton(g.mode==m,{g=g.copy(mode=m)})
            }
        }
        if(exists)Action("Supprimer le groupe"){confirm=true}
    }
 }
 if(confirm)AlertDialog({confirm=false},title={Text("Supprimer ce groupe ?")},confirmButton={Action("Supprimer"){save(null)}},dismissButton={Action("Annuler"){confirm=false}})
 if(select)Picker(g.apps,{select=false}){g=g.copy(apps=it);select=false}
}
data class Entry(val pkg:String,val label:String,val info:ApplicationInfo?)
@Composable fun Picker(initial:Set<String>,close:()->Unit,save:(Set<String>)->Unit){
 val pm=LocalContext.current.packageManager
 var selected by remember{mutableStateOf(initial)}
 var query by remember{mutableStateOf("")}
 var filter by remember{mutableIntStateOf(0)}
 val entries by produceState<List<Entry>?>(null){
    value=withContext(Dispatchers.IO){
        val apps=pm.getInstalledApplications(0).associateBy{it.packageName}
        val sort=Collator.getInstance(Locale.FRENCH)
        (apps.keys+initial).map{pkg->Entry(pkg,apps[pkg]?.loadLabel(pm)?.toString()?:pkg,apps[pkg])}
            .sortedWith{a,b->sort.compare(a.label,b.label)}
    }
 }
 Sheet(close,"Valider (${selected.size})",true,{save(selected)}){
    LazyColumn(Modifier.weight(1f)){
        item {
            Text("Applications",style=MaterialTheme.typography.titleLarge)
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Rechercher par nom ou identifiant")},singleLine=true)
            Row(Modifier.horizontalScroll(rememberScrollState())){
                listOf("Toutes","Sélection","Utilisateur","Système").forEachIndexed{i,s->FilterChip(filter==i,{filter=i},{Text(s)})}
            }
            if(entries==null)LinearProgressIndicator()
        }
        items(entries.orEmpty().filter{
            val sys=(it.info?.flags?:0) and 129!=0
            (it.label.contains(query,true)||it.pkg.contains(query,true)) && when(filter){1->it.pkg in selected;2->!sys;3->sys;else->true}
        },key={it.pkg}){a->
            val checked=a.pkg in selected
            val toggle={selected=if(checked)selected-a.pkg else selected+a.pkg}
            Row(Modifier.clickable{toggle()},verticalAlignment=Alignment.CenterVertically){
                val icon by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null,a.pkg){
                    value=withContext(Dispatchers.IO){runCatching{a.info?.loadIcon(pm)?.toBitmap(96,96)?.asImageBitmap()}.getOrNull()}
                }
                icon?.let{Image(it,null,Modifier.size(42.dp).padding(end=8.dp))}
                Line(a.label,when{a.info==null->"Indisponible";a.info.flags and 129!=0->"Système protégé";else->a.pkg}){
                    Checkbox(checked,{toggle()})
                }
            }
        }
    }
 }
}
