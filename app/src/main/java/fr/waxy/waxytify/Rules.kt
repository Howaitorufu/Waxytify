package fr.waxy.waxytify

import java.time.*
import java.util.UUID
fun id()=UUID.randomUUID().toString()
enum class Mode { OFF, ON, AUTO }
data class Group(val name:String="", val apps:Set<String> = emptySet(), val mode:Mode=Mode.OFF,
 val start:Int=1320,val end:Int=420,val days:Set<Int> = (1..7).toSet(), val key:String=id(),val scheduled:Boolean=false,val icon:String="◈") {
 fun active(t:LocalDateTime):Boolean {
    if(mode!=Mode.AUTO) return mode==Mode.ON
    val m=t.hour*60+t.minute
    val today=t.dayOfWeek.value in days
    return if(start<end) today && m in start until end
    else (today && m>=start) || (t.minusDays(1).dayOfWeek.value in days && m<end)
 }
 fun next(now:ZonedDateTime):ZonedDateTime? {
    if(mode!=Mode.AUTO) return null
    val initial=active(now.toLocalDateTime())
    var t=now.withSecond(0).withNano(0)
    repeat(8*1440) {
        t=t.plusMinutes(1)
        if(active(t.toLocalDateTime())!=initial) return t
    }
    return null
 }
 fun valid()=icon.isNotBlank() && key.isNotBlank() && name.isNotBlank() && apps.all{it.isNotBlank()} &&
    start in 0..1439 && end in 0..1439 && days.all{it in 1..7} &&
    (!scheduled || (days.isNotEmpty() && start!=end)) && mode in Mode.entries && (mode!=Mode.AUTO || scheduled)
}
data class Profile(val name:String="",val groups:List<Group> = emptyList(),val key:String=id())
data class Config(val enabled:Boolean=false,val profiles:List<Profile> = listOf("Maison","Travail","Sommeil","Gaming").map{Profile(it)},
 val index:Int=0,val allow:Set<String> = emptySet(),val count:Long=0,val ignored:Int=0,val theme:Int=0,val confirmed:Long=0) {
 val current get()=profiles[index]
 fun groups(list:List<Group>)=copy(profiles=profiles.mapIndexed{i,p->if(i==index)p.copy(groups=list) else p})
 fun valid()=index in profiles.indices && theme in 0..2 && allow.all{it.isNotBlank()} &&
    profiles.distinctBy{it.key}.size==profiles.size && profiles.all{p->p.key.isNotBlank() && p.name.isNotBlank() &&
    p.groups.distinctBy{it.key}.size==p.groups.size && p.groups.all{it.valid()}}
 fun blocks(pkg:String,t:LocalDateTime,connected:Boolean,protected:Boolean)=
    connected && !protected && enabled && valid() && pkg !in allow && current.groups.any{pkg in it.apps && it.active(t)}
}

// Listener callbacks are serialized on the main thread. Never persist notification keys.
internal class RemovalTracker {
 private data class Request(val post:Long,val at:Long)
 private val pending=mutableMapOf<String,Request>()
 fun requested(key:String,post:Long,now:Long){pending[key]=Request(post,now)}
 fun replaced(key:String){pending.remove(key)}
 fun clear(){pending.clear()}
 fun expire(now:Long){pending.entries.removeAll{now-it.value.at>=30000L}}
 fun removed(key:String,post:Long,listener:Boolean,now:Long):Boolean{
    val request=pending[key]?:return false
    if(request.post!=post)return false
    pending.remove(key)
    return listener && now-request.at in 0L until 30000L
 }
}
