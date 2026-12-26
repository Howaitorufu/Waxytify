package fr.waxy.waxytify
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class RulesTest{
 val night=Group("Nuit",setOf("app"),Mode.AUTO,1320,420,setOf(1),scheduled=true)
 val work=night.copy(key=id(),start=1200,end=1380)
 val t=LocalDateTime.parse("2026-12-21T22:30")
 val c=Config(enabled=true).groups(listOf(night,work))
 fun Config.hit(time:LocalDateTime=t)=blocks("app",time,true,false)
 @Test fun overlapping(){
    assertTrue(c.hit())
    assertTrue(c.groups(listOf(night.copy(mode=Mode.OFF),work)).hit())
    assertFalse(c.groups(listOf(night,work).map{it.copy(mode=Mode.OFF)}).hit())
    assertTrue(c.groups(listOf(work.copy(mode=Mode.ON))).hit(t.plusDays(2)))
 }
 @Test fun midnight(){
    assertTrue(night.active(t.minusMinutes(30)))
    assertTrue(night.active(t.plusMinutes(509)))
    assertFalse(night.active(t.plusMinutes(510)))
    assertFalse(night.active(t.minusDays(1)))
    assertEquals(7,night.next(t.atZone(ZoneId.of("Europe/Paris")))!!.hour)
 }
 @Test fun disabled(){assertFalse(c.copy(enabled=false).hit());assertFalse(Config().enabled)}
 @Test fun profile(){assertFalse(c.copy(index=1).hit())}
 @Test fun exception(){assertFalse(c.copy(allow=setOf("app")).hit());assertFalse(c.blocks("other",t,true,false))}
 @Test fun permission(){assertFalse(c.blocks("app",t,false,false))}
 @Test fun protected(){
    for(cat in listOf("alarm","call","emergency","sys"))assertFalse(c.blocks("app",t,true,essential(cat,0,false)))
    assertTrue(essential(null,0,true))
    assertTrue(essential(null,32,false))
 }
 @Test fun invalid(){assertFalse(c.copy(index=9).hit());assertFalse(c.groups(listOf(night.copy(days=emptySet()))).hit())}
 @Test fun persistence(){assertEquals(c,decode(gson.toJson(c)))}
 @Test fun timeZone(){
    val instant=t.atZone(ZoneId.of("Europe/Paris")).toInstant()
    assertFalse(c.hit(LocalDateTime.ofInstant(instant,ZoneId.of("America/New_York"))))
 }
 @Test fun updateSource(){
    val r=Release("0.1.1",2,"https://github.com/Howaitorufu/Waxytify/releases/download/v0.1.1/WaxyTify.v0.1.1.apk",500,"0".repeat(64),"Notes",false)
    r.validate()
    assertTrue(runCatching{r.copy(url="http://example.org").validate()}.isFailure)
 }
}
