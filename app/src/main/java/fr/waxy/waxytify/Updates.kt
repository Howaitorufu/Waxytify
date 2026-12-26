package fr.waxy.waxytify

import android.content.*
import android.content.pm.*
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.core.content.FileProvider
import kotlinx.coroutines.*
import java.io.File
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

private const val feed="https://howaitorufu.github.io/Waxytify/latest.json"
data class Release(val versionName:String,val versionCode:Int,val url:String,val size:Long,val sha256:String,val changelog:String,val mandatory:Boolean){
 fun validate(){
    require(versionName.matches(Regex("[0-9]+[.][0-9]+[.][0-9]+")) && size in 1..250000000 &&
        sha256.matches(Regex("[a-fA-F0-9]{64}")) && changelog.isNotBlank() &&
        url=="https://github.com/Howaitorufu/Waxytify/releases/download/v$versionName/WaxyTify.v$versionName.apk")
 }
}
private fun <T> read(url:String,action:(java.io.InputStream)->T):T{
 val con=URL(url).openConnection() as HttpsURLConnection
 con.connectTimeout=8000
 con.readTimeout=20000
 try{
    check(con.responseCode==200 && con.url.protocol=="https")
    return con.inputStream.use(action)
 }finally{con.disconnect()}
}
private fun Context.verify(file:File,r:Release){
 require(file.length()==r.size && r.versionCode>BuildConfig.VERSION_CODE)
 val digest=MessageDigest.getInstance("SHA-256")
 file.inputStream().use{stream->
    val buf=ByteArray(65536)
    while(true){
        val n=stream.read(buf)
        if(n<0)break
        digest.update(buf,0,n)
    }
 }
 require(digest.digest().joinToString(""){"%02x".format(it)}.equals(r.sha256,true))
 val pm=packageManager
 val apk=requireNotNull(pm.getPackageArchiveInfo(file.path,PackageManager.GET_SIGNING_CERTIFICATES))
 val installed=pm.getPackageInfo(packageName,PackageManager.GET_SIGNING_CERTIFICATES)
 require(apk.packageName==packageName && apk.longVersionCode==r.versionCode.toLong() && apk.versionName==r.versionName)
 val signer=requireNotNull(installed.signingInfo?.apkContentsSigners?.singleOrNull())
 require(apk.signingInfo?.apkContentsSigners?.singleOrNull()==signer)
}
private var message by mutableStateOf("Canal Stable")
private var available by mutableStateOf<Release?>(null)
private var show by mutableStateOf(false)
private var busy by mutableStateOf(false)
private var progress by mutableFloatStateOf(0f)
private var checked=false
private fun Waxy.checkVersion(manual:Boolean){
 if(busy)return
 busy=true
 checked=true
 message="Vérification…"
 scope.launch{
    runCatching{
        withContext(Dispatchers.IO){
            read(feed){gson.fromJson(it.bufferedReader().readText(),Release::class.java).also{r->r.validate()}}
        }
    }.onSuccess{r->
        if(r.versionCode>BuildConfig.VERSION_CODE){
            available=r
            show=manual||r.mandatory||state.value?.ignored!=r.versionCode
            message="Version ${r.versionName} disponible"
        }else message="Version à jour"
    }.onFailure{message="Canal Stable indisponible"}
    busy=false
 }
}
@Composable fun Main.UpdateSettings(c:Config){
 Text("WaxyTify ${BuildConfig.VERSION_NAME} · $message")
 Action("Rechercher les mises à jour"){app.checkVersion(true)}
 Text("Vérification au lancement sur GitHub Pages. Aucun profil ni message transmis.")
}
@Composable fun Main.Updates(c:Config){
 LaunchedEffect(Unit){if(!checked)app.checkVersion(false)}
 val r=available?:return
 if(!show)return
 AlertDialog({if(!busy)show=false},title={Text("WaxyTify ${r.versionName}")},text={
    androidx.compose.foundation.layout.Column{
        Text("Installée · ${BuildConfig.VERSION_NAME}   /   %.1f Mo".format(r.size/1000000.0))
        Text(r.changelog)
        Text(message)
        if(busy)LinearProgressIndicator(progress)
        if(!r.mandatory&&!busy)Action("Ignorer cette version"){app.change{it.copy(ignored=r.versionCode)};show=false}
    }
 },dismissButton={if(!busy)Action("Plus tard"){show=false}},confirmButton={
    if(!busy)Action("Installer"){
        if(!packageManager.canRequestPackageInstalls()){
            message="Autorisez cette source, puis touchez Installer à nouveau."
            open(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:$packageName")))
        }else{
            busy=true
            progress=0f
            message="Téléchargement et vérification…"
            app.scope.launch{
                runCatching{
                    val file=File(cacheDir,"updates/${r.versionCode}.apk")
                    withContext(Dispatchers.IO){
                        file.parentFile?.mkdirs()
                        read(r.url){source->file.outputStream().use{dest->
                            val buf=ByteArray(65536)
                            var total=0L
                            while(true){
                                val n=source.read(buf)
                                if(n<0)break
                                total+=n
                                require(total<=r.size)
                                dest.write(buf,0,n)
                                progress=total.toFloat()/r.size
                            }
                        }}
                        verify(file,r)
                    }
                    val uri=FileProvider.getUriForFile(this@Updates,"$packageName.files",file)
                    startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                    show=false
                    message="APK vérifiée"
                }.onFailure{message="Téléchargement, vérification ou installation impossible."}
                busy=false
            }
        }
    }
 })
}
