package com.minhaj.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public final class RoyalBoardView extends View {
    private final Paint p=new Paint(3); private List<DominoTableEngine.Tile> tiles=new ArrayList<>();private int left=-1,right=-1,stock;
    public RoyalBoardView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
    public void setState(List<DominoTableEngine.Tile> chain,int l,int r,int s){tiles=new ArrayList<>(chain);left=l;right=r;stock=s;invalidate();}
    private float d(float n){return n*getResources().getDisplayMetrics().density;}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;RectF area=new RectF(1,1,w-1,h-1);p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF123C38,0xFF0B2929,0xFF071D24},null,Shader.TileMode.CLAMP));c.drawRoundRect(area,d(18),d(18),p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(2));p.setColor(0xFFB78B3D);c.drawRoundRect(area,d(18),d(18),p);p.setStyle(Paint.Style.FILL);p.setColor(0x1877D6B0);for(int i=1;i<6;i++)c.drawLine(w*i/6f,d(10),w*i/6f,h-d(10),p);
        p.setTypeface(Typeface.create(Typeface.SERIF,Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(d(15));p.setColor(0x99E9C77B);c.drawText("DOMINO ROYAL",w/2,h/2-d(4),p);p.setTypeface(Typeface.DEFAULT);p.setTextSize(d(10));p.setColor(0xFF9DBDB4);c.drawText(tiles.isEmpty()?"ابدأ الجولة بوضع أول حجر":"المخزون المتبقي: "+stock,w/2,h/2+d(15),p);
        if(!tiles.isEmpty()){int max=Math.min(tiles.size(),Math.max(1,(int)(w/d(50))));int start=Math.max(0,tiles.size()-max);float tw=Math.min(d(42), (w-d(24))/max-d(3)),th=d(25),gap=d(3),total=max*(tw+gap)-gap,x=(w-total)/2,y=(h-th)/2;for(int i=start;i<tiles.size();i++){DominoTableEngine.Tile t=tiles.get(i);drawTile(c,x+(i-start)*(tw+gap),y,tw,th,t.a,t.b);}}
        p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(d(12));p.setColor(0xFFFFD36A);c.drawText("◀  "+(left<0?"—":left)+"                         "+(right<0?"—":right)+"  ▶",w/2,h-d(12),p);
    }
    private void drawTile(Canvas c,float x,float y,float w,float h,int a,int b){p.setColor(0x55000000);c.drawRoundRect(new RectF(x+d(1),y+d(2),x+w+d(1),y+h+d(2)),d(5),d(5),p);p.setShader(new LinearGradient(x,y,x,y+h,new int[]{0xFFFFFFFF,0xFFDCE4EE},null,Shader.TileMode.CLAMP));c.drawRoundRect(new RectF(x,y,x+w,y+h),d(5),d(5),p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));p.setColor(0xFF718096);c.drawRoundRect(new RectF(x,y,x+w,y+h),d(5),d(5),p);p.setStyle(Paint.Style.FILL);p.setColor(0xFF334155);c.drawLine(x+w/2,y+d(3),x+w/2,y+h-d(3),p);drawPips(c,x+w*.25f,y+h/2,a,Math.min(w,h)*.12f);drawPips(c,x+w*.75f,y+h/2,b,Math.min(w,h)*.12f);}
    private void drawPips(Canvas c,float cx,float cy,int n,float r){p.setColor(0xFF152238);float[][] pos={{},{0,0},{-1,-1,1,1},{-1,-1,0,0,1,1},{-1,-1,-1,1,1,-1,1,1},{-1,-1,-1,1,0,0,1,-1,1,1},{-1,-1,-1,0,-1,1,1,-1,1,0,1,1}};float[] q=pos[n];for(int i=0;i<q.length;i+=2)c.drawCircle(cx+q[i]*r,cy+q[i+1]*r,r*.48f,p);}
}
