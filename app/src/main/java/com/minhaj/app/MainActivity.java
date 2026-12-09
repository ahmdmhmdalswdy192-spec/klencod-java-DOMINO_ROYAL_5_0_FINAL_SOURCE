package com.minhaj.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG=0xFF050B19, PANEL=0xFF101D35, PANEL2=0xFF162846, GOLD=0xFFE7B84B, WHITE=0xFFF4F7FC, MUTED=0xFF9FB0C9, GREEN=0xFF1F9D72;
    private static final String PREF="domino_royal_final", K_DIFF="difficulty", K_SOUND="sound", K_WINS="wins", K_LOSSES="losses", K_GAMES="games", K_STREAK="streak", K_BEST="best";
    private final Handler handler=new Handler();
    private DominoTableEngine game;
    private int mode=2,difficulty=DominoTableEngine.HARD,selected=-1,wins,losses,games,streak,best;
    private boolean sound=true,processing=false,finishedRecorded=false;
    private ToneGenerator tone;
    private LinearLayout root,handRow,playersRow,actionsRow;
    private TextView status,stockLabel,scoreLabel;
    private RoyalBoardView board;
    private Button drawButton,passButton;
    private final List<Button> handButtons=new ArrayList<>();
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().requestFeature(Window.FEATURE_NO_TITLE);getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);getWindow().setNavigationBarColor(BG);setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);prefs=getSharedPreferences(PREF,MODE_PRIVATE);try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,55);}catch(Exception ignored){}difficulty=prefs.getInt(K_DIFF,DominoTableEngine.HARD);sound=prefs.getBoolean(K_SOUND,true);wins=prefs.getInt(K_WINS,0);losses=prefs.getInt(K_LOSSES,0);games=prefs.getInt(K_GAMES,0);streak=prefs.getInt(K_STREAK,0);best=prefs.getInt(K_BEST,0);showHome();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(tone!=null)tone.release();super.onDestroy();}
    private void tick(){if(sound&&tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP,65);}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{color,color});d.setCornerRadius(dp(14));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private Button button(String s,int color){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(13);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(color,0xFF536783));b.setPadding(dp(12),0,dp(12),0);return b;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void base(){root=col();root.setBackgroundColor(BG);root.setPadding(dp(12),dp(8),dp(12),dp(8));setContentView(root);}
    private void showHome(){handler.removeCallbacksAndMessages(null);base();TextView crown=label("♛",42,GOLD,true);root.addView(crown,lp(-1,40));TextView title=label("DOMINO ROYAL",30,WHITE,true);title.setLetterSpacing(.12f);root.addView(title,lp(-1,36));TextView sub=label("THE ULTIMATE DOMINO EXPERIENCE",11,GOLD,true);root.addView(sub,lp(-1,20));TextView desc=label("تجربة دومينو ملكية • بدون إنترنت • من 2 إلى 4 لاعبين",14,MUTED,false);root.addView(desc,lp(-1,30));
        LinearLayout stats=row();stats.setGravity(Gravity.CENTER);stats.setPadding(0,dp(2),0,dp(2));stats.addView(statCard("المباريات",String.valueOf(games)));stats.addView(statCard("الانتصارات",String.valueOf(wins)));stats.addView(statCard("أفضل سلسلة",String.valueOf(best)));root.addView(stats,lp(-1,64));
        Button start=button("ابدأ اللعب  ▶",0xFF8A641E);root.addView(start,lp(-1,48));start.setOnClickListener(v->showMode());
        LinearLayout opts=row();opts.setGravity(Gravity.CENTER);Button settings=button("الإعدادات",PANEL2),about=button("عن اللعبة",PANEL2);LinearLayout.LayoutParams op=lp(0,38);op.weight=1;op.setMargins(dp(4),dp(4),dp(4),0);opts.addView(settings,op);opts.addView(about,op);root.addView(opts,lp(-1,44));settings.setOnClickListener(v->showSettings());about.setOnClickListener(v->royalDialog("DOMINO ROYAL","لعبة دومينو Double-Six (28 حجراً)، تعمل بالكامل دون اتصال. تتضمن لعباً فردياً وثلاثياً وفرقاً، مع أربعة مستويات للذكاء الاصطناعي وحفظ الإحصائيات محلياً.",new String[]{"حسناً"},i->{}));
        root.addView(label("الإصدار 5.0 • OFFLINE EDITION",10,MUTED,false),new LinearLayout.LayoutParams(-1,0,1));}
    private View statCard(String name,String value){LinearLayout c=col();c.setGravity(Gravity.CENTER);c.setBackground(shape(PANEL,0xFF304562));TextView n=label(value,22,GOLD,true),t=label(name,11,MUTED,false);c.addView(n);c.addView(t);LinearLayout.LayoutParams p=lp(130,60);p.setMargins(dp(5),0,dp(5),0);c.setLayoutParams(p);return c;}
    private void showMode(){base();root.addView(label("اختر نظام المباراة",24,WHITE,true),lp(-1,48));root.addView(label("كل لاعب يستلم 7 أحجار في بداية الجولة",12,MUTED,false),lp(-1,22));addModeCard("مواجهة ثنائية","أنت ضد روبوت واحد", "2 PLAYERS",2);addModeCard("ثلاثي الأبطال","أنت ضد روبوتين — كل لاعب لنفسه", "3 PLAYERS",3);addModeCard("تحدي الفرق","أنت وشريكك ضد فريق من روبوتين", "2 VS 2",4);Button back=button("رجوع",PANEL2);root.addView(back,lp(-1,36));back.setOnClickListener(v->showHome());}
    private void addModeCard(String title,String detail,String tag,int m){LinearLayout card=col();card.setPadding(dp(16),dp(2),dp(16),dp(2));card.setBackground(shape(PANEL,0xFF354B68));TextView t=label(title+"   •   "+tag,18,GOLD,true);t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);TextView d=label(detail,12,MUTED,false);d.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);card.addView(t,lp(-1,26));card.addView(d,lp(-1,22));LinearLayout.LayoutParams p=lp(-1,56);p.setMargins(0,dp(3),0,dp(3));root.addView(card,p);card.setOnClickListener(v->{mode=m;startGame();});}
    private void showSettings(){String[] levels={"سهل","متوسط","صعب","ملكي"};String[] actions=new String[6];for(int i=0;i<4;i++)actions[i]=(difficulty==i?"✓  ":"　 ")+levels[i];actions[4]=sound?"إيقاف المؤثرات الصوتية":"تشغيل المؤثرات الصوتية";actions[5]="إغلاق";royalDialog("إعدادات اللعبة","مستوى الذكاء الحالي: "+levels[difficulty]+"\nالصوت: "+(sound?"مفعّل":"متوقف"),actions,i->{if(i<4){difficulty=i;prefs.edit().putInt(K_DIFF,difficulty).apply();showSettings();}else if(i==4){sound=!sound;prefs.edit().putBoolean(K_SOUND,sound).apply();showSettings();}});}
    private interface RoyalAction { void onAction(int index); }
    private void royalDialog(String title,String message,String[] actions,RoyalAction callback){
        Dialog dialog=new Dialog(this);LinearLayout card=col();card.setPadding(dp(18),dp(16),dp(18),dp(16));card.setBackground(shape(PANEL,0xFFC49A48));
        TextView heading=label(title,20,GOLD,true);card.addView(heading,lp(-1,42));
        TextView body=label(message,13,MUTED,false);body.setGravity(Gravity.CENTER);body.setPadding(dp(6),dp(4),dp(6),dp(10));card.addView(body,lp(-1,-2));
        ScrollView choicesScroll=new ScrollView(this);choicesScroll.setFillViewport(false);LinearLayout choices=col();
        for(int i=0;i<actions.length;i++){final int index=i;Button b=button(actions[i],i==0?0xFF866222:PANEL2);LinearLayout.LayoutParams p=lp(-1,40);p.setMargins(0,dp(3),0,dp(3));choices.addView(b,p);b.setOnClickListener(v->{dialog.dismiss();if(callback!=null)callback.onAction(index);});}
        choicesScroll.addView(choices);card.addView(choicesScroll,new LinearLayout.LayoutParams(-1,Math.min(dp(190),dp(actions.length*46))));
        dialog.setContentView(card);dialog.setCancelable(true);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));WindowManager.LayoutParams a=w.getAttributes();a.width=Math.min(dp(520),getResources().getDisplayMetrics().widthPixels-dp(36));a.height=WindowManager.LayoutParams.WRAP_CONTENT;a.gravity=Gravity.CENTER;a.dimAmount=.78f;a.flags|=WindowManager.LayoutParams.FLAG_DIM_BEHIND;w.setAttributes(a);}}
    private void startGame(){handler.removeCallbacksAndMessages(null);game=new DominoTableEngine(mode,difficulty);selected=-1;processing=false;finishedRecorded=false;buildGameUi();refresh();runAiIfNeeded();}
    private void buildGameUi(){base();LinearLayout top=row();top.setBackground(shape(PANEL,0xFF354B68));top.setPadding(dp(12),dp(4),dp(12),dp(4));TextView brand=label("♛ DOMINO ROYAL",16,GOLD,true);top.addView(brand,new LinearLayout.LayoutParams(0,dp(34),1));scoreLabel=label("",12,WHITE,true);top.addView(scoreLabel,new LinearLayout.LayoutParams(0,dp(34),1));Button menu=button("⋮",PANEL2);top.addView(menu,lp(48,36));menu.setOnClickListener(v->showGameMenu());root.addView(top,lp(-1,42));
        playersRow=row();playersRow.setGravity(Gravity.CENTER);root.addView(playersRow,lp(-1,42));
        status=label("",13,GOLD,true);root.addView(status,lp(-1,26));board=new RoyalBoardView(this);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1f);bp.setMargins(0,dp(4),0,dp(5));root.addView(board,bp);
        LinearLayout handPanel=col();handPanel.setBackground(shape(PANEL,0xFF354B68));handPanel.setPadding(dp(8),dp(4),dp(8),dp(4));LinearLayout handHead=row();handHead.addView(label("أحجارك",12,GOLD,true),new LinearLayout.LayoutParams(0,dp(24),1));stockLabel=label("المخزون: 14",11,MUTED,false);handHead.addView(stockLabel);handPanel.addView(handHead,lp(-1,24));HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);handRow=row();handRow.setGravity(Gravity.CENTER_VERTICAL);hsv.addView(handRow);handPanel.addView(hsv,new LinearLayout.LayoutParams(-1,dp(62)));root.addView(handPanel,lp(-1,94));
        actionsRow=row();actionsRow.setGravity(Gravity.CENTER);drawButton=button("سحب حجر",0xFF8A641E);passButton=button("تمرير الدور",0xFF45546B);Button newRound=button("جولة جديدة",0xFF235C50);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,dp(40),1);ap.setMargins(dp(4),dp(5),dp(4),0);actionsRow.addView(drawButton,ap);actionsRow.addView(passButton,ap);actionsRow.addView(newRound,ap);root.addView(actionsRow,lp(-1,48));drawButton.setOnClickListener(v->humanDraw());passButton.setOnClickListener(v->humanPass());newRound.setOnClickListener(v->startGame());}
    private void showGameMenu(){String[] items={"العودة للقائمة الرئيسية","إعدادات الذكاء والصوت","إعادة الجولة","إغلاق"};royalDialog("قائمة اللعبة","اختر الإجراء المطلوب",items,i->{if(i==0)showHome();else if(i==1)showSettings();else if(i==2)startGame();});}
    private void refresh(){if(game==null)return;int seat=game.getCurrentSeat();String turn=seat==0?"دورك الآن":seatName(seat)+" يلعب";status.setText(game.getPhase()==DominoTableEngine.Phase.ROUND_OVER?"انتهت الجولة":"●  "+turn+(game.getStockCount()>0?"   •   اسحب إذا لم تجد حركة":""));scoreLabel.setText(mode==4?"فريقك: "+teamCount(0)+"  |  الخصم: "+teamCount(1):"المخزون  "+game.getStockCount());stockLabel.setText("المخزون: "+game.getStockCount()+"     •     أحجارك: "+game.getHandSize(0));
        playersRow.removeAllViews();for(int s=1;s<mode;s++){LinearLayout c=col();c.setGravity(Gravity.CENTER);String n=mode==4?(s==2?"شريكك":"خصم "+(s==1?1:2)):"روبوت "+s;TextView name=label(n,11,s==2&&mode==4?GREEN:MUTED,true),count=label("◆ "+game.getHandSize(s),12,WHITE,true);c.addView(name);c.addView(count);c.setBackground(shape(PANEL,0xFF293F5D));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(38),1);p.setMargins(dp(3),0,dp(3),0);playersRow.addView(c,p);}
        board.setState(game.getChain(),game.getLeftEnd(),game.getRightEnd(),game.getStockCount());
        handRow.removeAllViews();handButtons.clear();List<DominoTableEngine.Tile> hand=game.viewFor(0).ownHand;for(int i=0;i<hand.size();i++){final int index=i;DominoTableEngine.Tile t=hand.get(i);Button b=button(t.a+"  |  "+t.b,selected==i?0xFF8A641E:0xFFE9EDF4);b.setTextColor(selected==i?Color.WHITE:0xFF152238);b.setTextSize(15);b.setBackground(shape(selected==i?0xFF9A742B:0xFFF1F3F6,selected==i?GOLD:0xFFABB8C9));LinearLayout.LayoutParams p=lp(62,48);p.setMargins(dp(3),dp(4),dp(3),dp(4));handRow.addView(b,p);handButtons.add(b);b.setOnClickListener(v->{if(game.getCurrentSeat()!=0||game.getPhase()!=DominoTableEngine.Phase.PLAYING||processing)return;selected=index;attemptSelectedMove();});}
        boolean human=game.getCurrentSeat()==0&&game.getPhase()==DominoTableEngine.Phase.PLAYING&&!processing;drawButton.setEnabled(human&&game.getStockCount()>0&&!game.hasMove(0));passButton.setEnabled(human&&game.getStockCount()==0&&!game.hasMove(0));if(game.getPhase()==DominoTableEngine.Phase.ROUND_OVER)showResult();}
    private String seatName(int s){return mode==4?(s==2?"شريكك":"الخصم"):"الروبوت "+s;}
    private int teamCount(int team){int n=0;for(int s=0;s<mode;s++)if(game.teamOf(s)==team)n+=game.getHandSize(s);return n;}
    private void humanDraw(){if(game==null||game.getCurrentSeat()!=0||game.getStockCount()==0)return;DominoTableEngine.Tile t=game.draw(0);if(t!=null){tick();selected=-1;Toast.makeText(this,"تم سحب حجر "+t+" — اختره من يدك إذا كان مناسباً",Toast.LENGTH_SHORT).show();refresh();}}
    private void humanPass(){if(game!=null&&game.pass(0)){selected=-1;refresh();runAiIfNeeded();}}
    private void attemptSelectedMove(){
        if(selected<0||game==null)return;
        DominoTableEngine.Tile t=game.viewFor(0).ownHand.get(selected);
        if(game.getChain().isEmpty()){if(!game.isLegal(0,selected,true)){Toast.makeText(this,"ابدأ بأعلى حجر مزدوج في يدك",Toast.LENGTH_SHORT).show();refresh();return;}playSelected(true);return;}
        boolean canLeft=t.has(game.getLeftEnd()),canRight=t.has(game.getRightEnd());
        if(!canLeft&&!canRight){Toast.makeText(this,"الحجر لا يطابق أي طرف مفتوح",Toast.LENGTH_SHORT).show();refresh();return;}
        if(canLeft&&!canRight){playSelected(true);return;}
        if(canRight&&!canLeft){playSelected(false);return;}
        royalDialog("اختر جهة وضع الحجر","الحجر يطابق الطرفين المفتوحين",new String[]{"الطرف الأيسر  ◀","الطرف الأيمن  ▶","إلغاء"},i->{if(i==0)playSelected(true);else if(i==1)playSelected(false);else{selected=-1;refresh();}});
    }
    private void playSelected(boolean left){if(selected<0||game==null)return;if(!game.play(0,selected,left)){Toast.makeText(this,"تعذر تنفيذ الحركة",Toast.LENGTH_SHORT).show();return;}tick();selected=-1;refresh();runAiIfNeeded();}
    private void runAiIfNeeded(){if(game==null||game.getPhase()!=DominoTableEngine.Phase.PLAYING)return;if(game.getCurrentSeat()==0){refresh();return;}processing=true;refresh();handler.postDelayed(new Runnable(){@Override public void run(){if(game==null||game.getPhase()!=DominoTableEngine.Phase.PLAYING)return;game.playAiTurn();processing=false;refresh();if(game.getPhase()==DominoTableEngine.Phase.PLAYING)runAiIfNeeded();}},520);}
    private void showResult(){if(finishedRecorded)return;finishedRecorded=true;games++;int team=game.getWinningTeam();boolean won=team>=0&&team==game.teamOf(0);if(won){wins++;streak++;best=Math.max(best,streak);}else{losses++;streak=0;}prefs.edit().putInt(K_GAMES,games).putInt(K_WINS,wins).putInt(K_LOSSES,losses).putInt(K_STREAK,streak).putInt(K_BEST,best).apply();String result=team<0?"تعادل!":won?"انتصار ملكي!":"انتهت الجولة لصالح الخصم";String details=mode==4?"أحجار فريقك المتبقية: "+game.remainingTeamPips(0)+"\nأحجار الخصم المتبقية: "+game.remainingTeamPips(1):"أحجارك المتبقية: "+game.remainingPips(0);royalDialog(result,details+"\n\nالمباريات: "+games+"  •  الانتصارات: "+wins,new String[]{"جولة جديدة","القائمة الرئيسية"},i->{if(i==0)startGame();else showHome();});}
}