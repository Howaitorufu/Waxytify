package fr.waxy.waxytify

import org.junit.Assert.*
import org.junit.Test

class RemovalTest {
 @Test fun ordinaryAndCalls(){
    assertNull(protection("msg",0,true,false,false))
    for(cat in listOf("call","missed_call","alarm","emergency"))
        assertNotNull(protection(cat,0,true,false,false))
    assertNotNull(protection("msg",0,true,true,false))
    assertNotNull(protection("msg",0,true,false,true))
    assertNotNull(protection("msg",0,false,false,false))
    for(flag in listOf(2,4,32,64,0x200,0x700))assertNotNull(protection(null,flag,true,false,false))
 }
 @Test fun matchOnlyOnce(){
    val p=RemovalTracker()
    p.requested("a",1,100)
    assertFalse(p.removed("b",1,true,101))
    assertFalse(p.removed("a",2,true,102))
    assertTrue(p.removed("a",1,true,103))
    assertFalse(p.removed("a",1,true,104))
 }
 @Test fun noFalseConfirmation(){
    val p=RemovalTracker()
    p.requested("a",1,0)
    assertFalse(p.removed("a",1,false,10))
    assertFalse(p.removed("a",1,true,11))
    p.requested("a",1,0)
    assertFalse(p.removed("a",1,true,30000))
    p.requested("a",1,0)
    p.replaced("a")
    assertFalse(p.removed("a",1,true,10))
    p.requested("a",1,0)
    p.clear()
    assertFalse(p.removed("a",1,true,10))
 }
 @Test fun oldCounters(){
    val old=gson.toJsonTree(Config(count=7)).asJsonObject
    old.remove("confirmed")
    val restored=decode(old.toString())
    assertEquals(7L,restored.count)
    assertEquals(0L,restored.confirmed)
 }
}
