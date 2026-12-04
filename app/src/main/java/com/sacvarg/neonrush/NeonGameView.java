package com.sacvarg.neonrush;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.MotionEvent;
import android.view.View;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class NeonGameView extends View {
    private static final int HOME=0, PLAY=1, PAUSE=2, OVER=3, HELP=4;
    private static final float W=360f, H=780f;
    private final Paint p = new Paint(3);
    private final Random random = new Random();
    private final ArrayList<Thing> hazards = new ArrayList<>(), orbs = new ArrayList<>(), sparks = new ArrayList<>(), stars = new ArrayList<>();
    private final SharedPreferences prefs;
    private final ToneGenerator tones;
    private int screen=HOME, score=0, best, combo=0, lives=3, collected=0;
    private int challengeTarget=12;
    private float playerX=180, targetX=180, elapsed=0, spawnClock=0, orbClock=0, shake=0, flash=0;
    private long lastFrame=0;
    private boolean muted, newBest=false, lifecyclePaused=false;
    private String challenge;
    private float sx=1, sy=1, ox=0, oy=0;

    private static class Thing {
        float x,y,r,speed,rotation;
        Thing(float x,float y,float r,float speed){this.x=x;this.y=y;this.r=r;this.speed=speed;}
    }

    public NeonGameView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        prefs=context.getSharedPreferences("neon_rush",Context.MODE_PRIVATE);
        best=prefs.getInt("best",0);
        muted=prefs.getBoolean("muted",false);
        tones=new ToneGenerator(AudioManager.STREAM_MUSIC,65);
        for(int i=0;i<48;i++) stars.add(new Thing(random.nextFloat()*W,random.nextFloat()*H,random.nextFloat()*1.5f+0.3f,random.nextFloat()*18+8));
        challengeTarget=10+random.nextInt(8); challenge="COLLECT "+challengeTarget+" ORBS";
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);sx=sy=Math.min(w/W,h/H);ox=(w-W*sx)/2f;oy=(h-H*sy)/2f;}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas); canvas.save(); canvas.translate(ox,oy); canvas.scale(sx,sy); drawBackground(canvas);
        if(screen==HOME)drawHome(canvas); else if(screen==HELP)drawHelp(canvas); else {
            if(screen==PLAY)updateGame(); drawGame(canvas);
            if(screen==PAUSE)drawPause(canvas); if(screen==OVER)drawGameOver(canvas);
        }
        canvas.restore(); if(screen==PLAY)postInvalidateOnAnimation();
    }
    private void drawBackground(Canvas c){
        p.setShader(new LinearGradient(0,0,0,H,0xff090d20,0xff111b35,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
        p.setColor(0x182b70a8);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);
        for(int x=0;x<=W;x+=30)c.drawLine(x,0,x,H,p);for(int y=0;y<=H;y+=30)c.drawLine(0,y,W,y,p);p.setStyle(Paint.Style.FILL);
        for(Thing s:stars){s.y+=s.speed*.016f;if(s.y>H)s.y=0;p.setColor(0x6687b8dc);c.drawCircle(s.x,s.y,s.r,p);}
        glow(c,300,110,90,0x142c8cff);glow(c,45,570,100,0x1420e6c5);
    }
    private void drawHome(Canvas c){
        text(c,"NEON",180,150,20,0xff48f3e2,true,Paint.Align.CENTER);text(c,"RUSH",180,220,68,0xffffffff,true,Paint.Align.CENTER);
        text(c,"DODGE THE CHAOS. CHASE THE GLOW.",180,254,10,0xff91a9c9,true,Paint.Align.CENTER);
        glow(c,180,370,115,0x2827d9d0);drawShip(c,180,370,1.5f);
        panel(c,34,475,326,574,0xff172541,0xff29436a);text(c,"BEST RUN",180,496,10,0xff8da7c9,true,Paint.Align.CENTER);
        text(c,String.valueOf(best),180,548,34,0xffffffff,true,Paint.Align.CENTER);
        button(c,42,604,318,670,"PLAY NOW",0xff16d9c5,0xff071b2b);
        button(c,42,684,190,738,"HOW TO PLAY",0xff233957,0xffe7f5ff);
        button(c,204,684,318,738,muted?"SOUND OFF":"SOUND ON",0xff233957,0xffe7f5ff);
        text(c,"A tiny universe. Infinite close calls.",180,765,9,0xff7188a9,false,Paint.Align.CENTER);
    }
    private void drawHelp(Canvas c){
        text(c,"HOW TO PLAY",180,115,27,0xffffffff,true,Paint.Align.CENTER);panel(c,25,165,335,570,0xff172541,0xff29436a);
        text(c,"01",55,220,20,0xff43edda,true,Paint.Align.LEFT);text(c,"MOVE",95,218,14,0xffffffff,true,Paint.Align.LEFT);
        text(c,"Drag your finger left or right to steer.",95,245,11,0xffa9bdd8,false,Paint.Align.LEFT);
        text(c,"02",55,305,20,0xff43edda,true,Paint.Align.LEFT);text(c,"DODGE",95,303,14,0xffffffff,true,Paint.Align.LEFT);
        text(c,"Avoid the glowing red danger zones.",95,330,11,0xffa9bdd8,false,Paint.Align.LEFT);
        text(c,"03",55,390,20,0xff43edda,true,Paint.Align.LEFT);text(c,"COLLECT",95,388,14,0xffffffff,true,Paint.Align.LEFT);
        text(c,"Grab cyan orbs to boost your score.",95,415,11,0xffa9bdd8,false,Paint.Align.LEFT);
        text(c,"04",55,475,20,0xff43edda,true,Paint.Align.LEFT);text(c,"LEVEL UP",95,473,14,0xffffffff,true,Paint.Align.LEFT);
        text(c,"Survive longer: hazards get faster!",95,500,11,0xffa9bdd8,false,Paint.Align.LEFT);
        text(c,"You have 3 hearts. Make every move count.",180,545,10,0xffffc46b,true,Paint.Align.CENTER);
        button(c,42,635,318,700,"GOT IT",0xff16d9c5,0xff071b2b);
    }
    private void startGame(){
        hazards.clear();orbs.clear();sparks.clear();score=0;combo=0;lives=3;collected=0;elapsed=0;spawnClock=.4f;orbClock=1;
        playerX=targetX=180;shake=flash=0;newBest=false;challengeTarget=10+random.nextInt(8);challenge="COLLECT "+challengeTarget+" ORBS";
        screen=PLAY;lastFrame=SystemClock.elapsedRealtime();sound(ToneGenerator.TONE_PROP_ACK,90);invalidate();
    }
    private void updateGame(){
        long now=SystemClock.elapsedRealtime();float dt=lastFrame==0?.016f:Math.min(.034f,(now-lastFrame)/1000f);lastFrame=now;elapsed+=dt;
        playerX+=(targetX-playerX)*Math.min(1,dt*13);float difficulty=GameRules.difficulty(elapsed);spawnClock-=dt;
        if(spawnClock<=0){float x=22+random.nextFloat()*316;hazards.add(new Thing(x,-24,13+random.nextFloat()*7,(190+Math.min(230,elapsed*2.5f))*difficulty*.55f));spawnClock=Math.max(.28f,.92f-elapsed*.006f)+random.nextFloat()*.32f;}
        orbClock-=dt;if(orbClock<=0){orbs.add(new Thing(22+random.nextFloat()*316,-20,9,150+elapsed*1.2f));orbClock=1.35f+random.nextFloat()*1.1f;}
        Iterator<Thing> it=hazards.iterator();
        while(it.hasNext()){Thing h=it.next();h.y+=h.speed*dt;float dx=h.x-playerX,dy=h.y-675;
            if(GameRules.overlaps(h.x,h.y,h.r,playerX,675,13)){it.remove();lives--;combo=0;shake=.24f;flash=.22f;burst(playerX,675,0xffff5579);sound(ToneGenerator.TONE_PROP_NACK,130);if(lives<=0){finishGame();return;}}
            else if(h.y>H+30)it.remove();else if(h.y>650&&h.y<665&&Math.abs(dx)<h.r+22)score+=1;
        }
        it=orbs.iterator();while(it.hasNext()){Thing o=it.next();o.y+=(155+elapsed*1.4f)*dt;float dx=o.x-playerX,dy=o.y-675;
            if(GameRules.overlaps(o.x,o.y,o.r,playerX,675,18)){it.remove();collected++;combo++;score+=GameRules.orbPoints(combo);burst(o.x,o.y,0xff48f5df);sound(ToneGenerator.TONE_PROP_BEEP,75);
                if(GameRules.missionComplete(collected,challengeTarget)){score+=100;challengeTarget+=10;challenge="BONUS +100";flash=.18f;}}
            else if(o.y>H+20)it.remove();
        }
        Iterator<Thing> sparkIt=sparks.iterator();while(sparkIt.hasNext()){Thing spark=sparkIt.next();spark.x+=spark.speed*dt;spark.y+=spark.rotation*dt;spark.r-=dt*15;if(spark.r<=0)sparkIt.remove();}
        if(shake>0)shake-=dt;if(flash>0)flash-=dt;score+=(int)(dt*(1+elapsed/22f));
    }
    private void finishGame(){screen=OVER;newBest=score>best;if(newBest){best=score;prefs.edit().putInt("best",best).apply();}sound(ToneGenerator.TONE_PROP_NACK,220);invalidate();}
    private void drawGame(Canvas c){
        if(shake>0)c.translate((random.nextFloat()-.5f)*shake*28,(random.nextFloat()-.5f)*shake*22);
        text(c,"SCORE",24,38,9,0xff8ba7ca,true,Paint.Align.LEFT);text(c,String.format("%06d",score),24,69,27,0xffffffff,true,Paint.Align.LEFT);
        text(c,"BEST "+best,336,42,10,0xff91a9c9,true,Paint.Align.RIGHT);
        for(int i=0;i<3;i++){p.setColor(i<lives?0xffff5f82:0xff33445f);c.drawCircle(276+i*20,68,6,p);}
        panel(c,16,92,344,126,0x99203350,0xff2c496d);text(c,"MISSION",29,111,8,0xff49e9da,true,Paint.Align.LEFT);
        text(c,challenge,29,139,13,0xffffffff,true,Paint.Align.LEFT);text(c,"LEVEL "+(1+(int)(elapsed/22)),331,139,10,0xffffc66e,true,Paint.Align.RIGHT);
        for(Thing h:hazards){glow(c,h.x,h.y,h.r*2.6f,0x33ff3e72);p.setColor(0xffff5579);c.save();c.rotate((h.y*2)%360,h.x,h.y);c.drawRoundRect(h.x-h.r,h.y-h.r,h.x+h.r,h.y+h.r,5,5,p);p.setColor(0xffffb0c2);c.drawRect(h.x-2,h.y-h.r+4,h.x+2,h.y+h.r-4,p);c.restore();}
        for(Thing o:orbs){glow(c,o.x,o.y,24,0x5544f6e0);p.setColor(0xff45f4dd);c.drawCircle(o.x,o.y,o.r,p);p.setColor(0xffeaffff);c.drawCircle(o.x-2,o.y-2,3,p);}
        for(Thing s:sparks){p.setColor(0x99ffffff);c.drawCircle(s.x,s.y,Math.max(0,s.r),p);}drawShip(c,playerX,675,1);
        text(c,"DRAG TO MOVE",180,750,9,0xff6684a8,true,Paint.Align.CENTER);button(c,302,12,348,48,"Ⅱ",0x99243b5b,0xffffffff);
        if(flash>0){p.setColor(0x22ffffff);c.drawRect(0,0,W,H,p);}
    }
    private void drawPause(Canvas c){
        p.setColor(0xbb070d1d);c.drawRect(0,0,W,H,p);panel(c,32,275,328,510,0xff172541,0xff3b6489);
        text(c,"TAKE A BREATHER",180,330,22,0xffffffff,true,Paint.Align.CENTER);text(c,"Your run is safely paused.",180,362,11,0xff9db3d0,false,Paint.Align.CENTER);
        button(c,55,395,305,455,"RESUME",0xff16d9c5,0xff071b2b);button(c,55,470,305,520,"RESTART",0xff294365,0xffffffff);
    }
    private void drawGameOver(Canvas c){
        p.setColor(0xb9070d1d);c.drawRect(0,0,W,H,p);panel(c,28,220,332,570,0xff172541,0xff365a80);
        text(c,newBest?"NEW PERSONAL BEST!":"RUN COMPLETE",180,278,20,newBest?0xffffd36d:0xffffffff,true,Paint.Align.CENTER);
        text(c,String.valueOf(score),180,365,58,0xff48f3e2,true,Paint.Align.CENTER);text(c,"FINAL SCORE",180,397,10,0xff91a9c9,true,Paint.Align.CENTER);
        text(c,"BEST  "+best+"     •     ORBS  "+collected,180,445,11,0xffd0def1,true,Paint.Align.CENTER);
        text(c,"You made it to level "+(1+(int)(elapsed/22))+".",180,483,11,0xff9db3d0,false,Paint.Align.CENTER);
        button(c,48,525,312,590,"PLAY AGAIN",0xff16d9c5,0xff071b2b);button(c,48,610,312,665,"HOME",0xff294365,0xffffffff);
        text(c,"ONE MORE RUN?",180,720,10,0xffffc66e,true,Paint.Align.CENTER);
    }
    private void drawShip(Canvas c,float x,float y,float scale){
        glow(c,x,y,38*scale,0x4440eede);p.setColor(0xff49f4df);android.graphics.Path path=new android.graphics.Path();
        path.moveTo(x,y-22*scale);path.lineTo(x+17*scale,y+17*scale);path.lineTo(x,y+10*scale);path.lineTo(x-17*scale,y+17*scale);path.close();c.drawPath(path,p);
        p.setColor(0xffefffff);c.drawCircle(x,y-3*scale,4*scale,p);p.setColor(0xffffc66e);c.drawOval(x-4*scale,y+16*scale,x+4*scale,y+26*scale,p);
    }
    private void burst(float x,float y,int color){for(int i=0;i<12;i++){Thing s=new Thing(x,y,random.nextFloat()*4+2,(random.nextFloat()-.5f)*240);s.rotation=(random.nextFloat()-.5f)*240;sparks.add(s);}}
    private void glow(Canvas c,float x,float y,float radius,int color){p.setColor(color);c.drawCircle(x,y,radius,p);}
    private void panel(Canvas c,float l,float t,float r,float b,int fill,int stroke){
        p.setColor(fill);c.drawRoundRect(l,t,r,b,18,18,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(stroke);c.drawRoundRect(l,t,r,b,18,18,p);p.setStyle(Paint.Style.FILL);
    }
    private void button(Canvas c,float l,float t,float r,float b,String label,int fill,int ink){
        p.setColor(fill);c.drawRoundRect(l,t,r,b,14,14,p);p.setColor(ink);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextSize(label.length()>12?12:15);p.setTextAlign(Paint.Align.CENTER);c.drawText(label,(l+r)/2,(t+b)/2+5,p);
    }
    private void text(Canvas c,String value,float x,float y,float size,int color,boolean bold,Paint.Align align){
        p.setShader(null);p.setColor(color);p.setTextSize(size);p.setTextAlign(align);p.setTypeface(Typeface.create("sans-serif-condensed",bold?Typeface.BOLD:Typeface.NORMAL));c.drawText(value,x,y,p);
    }
    private void sound(int tone,int duration){if(!muted)try{tones.startTone(tone,duration);}catch(Exception ignored){}}
    @Override public boolean onTouchEvent(MotionEvent e){
        float x=(e.getX()-ox)/sx,y=(e.getY()-oy)/sy;
        if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){
            if(screen==PLAY){targetX=Math.max(18,Math.min(342,x));invalidate();return true;}if(e.getAction()==MotionEvent.ACTION_MOVE)return true;
        }
        if(e.getAction()==MotionEvent.ACTION_UP){
            if(screen==HOME){if(hit(x,y,42,604,318,670))startGame();else if(hit(x,y,42,684,190,738)){screen=HELP;invalidate();}
                else if(hit(x,y,204,684,318,738)){muted=!muted;prefs.edit().putBoolean("muted",muted).apply();sound(ToneGenerator.TONE_PROP_BEEP,70);invalidate();}}
            else if(screen==HELP){if(hit(x,y,42,635,318,700)){screen=HOME;invalidate();}}
            else if(screen==PLAY){if(hit(x,y,295,5,360,60)){screen=PAUSE;lastFrame=0;invalidate();}}
            else if(screen==PAUSE){if(hit(x,y,55,395,305,455)){screen=PLAY;lastFrame=SystemClock.elapsedRealtime();invalidate();}else if(hit(x,y,55,470,305,520))startGame();}
            else if(screen==OVER){if(hit(x,y,48,525,312,590))startGame();else if(hit(x,y,48,610,312,665)){screen=HOME;invalidate();}}
            return true;
        }return true;
    }
    private boolean hit(float x,float y,float l,float t,float r,float b){return x>=l&&x<=r&&y>=t&&y<=b;}
    public void pauseForLifecycle(){if(screen==PLAY){screen=PAUSE;lifecyclePaused=true;}}
    public void resumeFromLifecycle(){if(lifecyclePaused){lifecyclePaused=false;invalidate();}}
    public boolean handleBack(){if(screen==PLAY){screen=PAUSE;invalidate();return true;}if(screen==PAUSE||screen==HELP||screen==OVER){screen=HOME;invalidate();return true;}return false;}
}