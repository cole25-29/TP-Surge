package com.example.tpsurge;
import java.lang.reflect.*;
import java.util.Map;
public final class LegacyRegen {
 private static final String ID="namekian_regeneration";
 private static final String BASE="com.dragonminez.common.stats.";
 private static final String REV="com.dmzrevamp.revamp.strike.";
 private static boolean warned;
 private static Class<?> cls(String s) throws Exception {return Class.forName(s);}
 private static Object invoke(Object o,String n) throws Exception{return o.getClass().getMethod(n).invoke(o);}
 private static Map<?,?> registry() throws Exception{return (Map<?,?>)cls(BASE+"techniques.PredefinedTechniques").getField("STRIKE_REGISTRY").get(null);}
 private static void warn(Exception e){if(!warned){warned=true;System.err.println("[TP Surge] Legacy regeneration: "+e);}}
 public static boolean enabled(){try {Class<?> m=cls("net.minecraftforge.fml.ModList");Object list=m.getMethod("get").invoke(null);return Boolean.TRUE.equals(m.getMethod("isLoaded",String.class).invoke(list,"dmzrevamp")) && registry().containsKey(ID);}catch(Exception e){return false;}}
 public static void register(){try {if(registry().containsKey(ID))return; Method m=cls(REV+"StrikeAttackTemplates").getDeclaredMethod("register",String.class,String.class,String.class,float.class,String.class,int.class);m.setAccessible(true);Object t=m.invoke(null,ID,"technique.dmzrevamp.namekian_regeneration","System",1f,"regeneration",40);t.getClass().getMethod("setCooldown",int.class).invoke(t,1200);}catch(Exception e){warn(e);}}
 public static boolean reconcile(Object s){try {if(!Boolean.TRUE.equals(invoke(invoke(s,"getStatus"),"isHasCreatedCharacter")))return false;register();if(!enabled())return false;Object t=invoke(s,"getTechniques");boolean has=((Map<?,?>)invoke(t,"getUnlockedTechniques")).containsKey(ID);boolean eligible="namekian".equalsIgnoreCase((String)invoke(invoke(s,"getCharacter"),"getRaceName"));if(eligible&&!has){Method m=cls(REV+"RaceExclusiveStrikeEvents").getDeclaredMethod("grant",cls(BASE+"StatsData"),String.class);m.setAccessible(true);return Boolean.TRUE.equals(m.invoke(null,s,ID));}if(!eligible&&has){t.getClass().getMethod("removeTechnique",String.class).invoke(t,ID);return true;}return false;}catch(Exception e){warn(e);return false;}}
 public static boolean eligible(Object s){try{return "namekian".equalsIgnoreCase((String)invoke(invoke(s,"getCharacter"),"getRaceName"));}catch(Exception e){return false;}}
}
