package com.minhaj.app;

import java.util.*;

/** Offline, information-safe double-six domino engine for 2, 3 or 4 seats. */
public final class DominoTableEngine {
    public static final int MODE_DUEL = 2, MODE_TRIO = 3, MODE_TEAMS = 4;
    public static final int EASY = 0, MEDIUM = 1, HARD = 2, ROYAL = 3;
    public enum Phase { PLAYING, ROUND_OVER }
    public static final class Tile {
        public final int a,b;
        public Tile(int a,int b){ if(a<0||a>6||b<0||b>6) throw new IllegalArgumentException("Invalid double-six tile"); this.a=a;this.b=b; }
        public int pips(){return a+b;} public boolean has(int n){return a==n||b==n;} public int other(int n){return a==n?b:(b==n?a:-1);} 
        @Override public String toString(){return a+"|"+b;}
    }
    public static final class Move { public final int seat,index; public final boolean left; Move(int s,int i,boolean l){seat=s;index=i;left=l;} }
    public static final class SeatView {
        public final int seat,handSize,team; public final List<Tile> ownHand; public final int leftEnd,rightEnd,boneyardCount,currentSeat;
        SeatView(int s,int size,int team,List<Tile> own,int l,int r,int stock,int current){seat=s;handSize=size;this.team=team;ownHand=Collections.unmodifiableList(own);leftEnd=l;rightEnd=r;boneyardCount=stock;currentSeat=current;}
    }
    private final Random rng; private final int mode; private final int seats; private final int[] difficulty;
    private final List<Tile>[] hands; private final List<Tile> stock=new ArrayList<>(); private final List<Tile> chain=new ArrayList<>();
    private final List<Integer> playedBy=new ArrayList<>(); private final Set<Tile> publiclyPlayed=new HashSet<>();
    private int currentSeat=0,left=-1,right=-1,passes=0; private Tile openingTile=null; private Phase phase=Phase.PLAYING; private int winningTeam=-1,winningSeat=-1;

    @SuppressWarnings("unchecked") public DominoTableEngine(int mode,int difficulty,long seed){
        if(mode!=2&&mode!=3&&mode!=4) throw new IllegalArgumentException("Mode must be 2, 3 or 4");
        this.mode=mode;seats=mode; rng=new Random(seed); this.difficulty=new int[seats]; Arrays.fill(this.difficulty,Math.max(EASY,Math.min(ROYAL,difficulty)));
        hands=(List<Tile>[])new List[seats]; for(int i=0;i<seats;i++)hands[i]=new ArrayList<>(); startRound();
    }
    public DominoTableEngine(int mode,int difficulty){this(mode,difficulty,System.nanoTime());}
    public void startRound(){ stock.clear();chain.clear();playedBy.clear();publiclyPlayed.clear();for(List<Tile> h:hands)h.clear();left=right=-1;passes=0;phase=Phase.PLAYING;winningTeam=winningSeat=-1;
        for(int a=0;a<=6;a++)for(int b=a;b<=6;b++)stock.add(new Tile(a,b));Collections.shuffle(stock,rng);
        for(int n=0;n<7;n++)for(int s=0;s<seats;s++)hands[s].add(stock.remove(stock.size()-1));
        currentSeat=chooseStarter();
    }
    private int chooseStarter(){int bestSeat=0,best=-1;openingTile=null;for(int s=0;s<seats;s++)for(Tile t:hands[s])if(t.a==t.b&&t.a>best){best=t.a;bestSeat=s;openingTile=t;}return bestSeat;}
    public int getMode(){return mode;} public int getSeatCount(){return seats;} public int getCurrentSeat(){return currentSeat;} public int getLeftEnd(){return left;} public int getRightEnd(){return right;} public int getStockCount(){return stock.size();} public Phase getPhase(){return phase;} public int getWinningSeat(){return winningSeat;} public int getWinningTeam(){return winningTeam;}
    public List<Tile> getChain(){return Collections.unmodifiableList(chain);} public int getHandSize(int seat){return hands[seat].size();}
    public int teamOf(int seat){return mode==4?seat%2:seat;}
    /** A seat receives only its own tiles; all opponents are represented by counts, never hidden tile values. */
    public SeatView viewFor(int seat){if(seat<0||seat>=seats)throw new IllegalArgumentException();return new SeatView(seat,hands[seat].size(),teamOf(seat),new ArrayList<>(hands[seat]),left,right,stock.size(),currentSeat);}
    public boolean isLegal(int seat,int index,boolean onLeft){if(phase!=Phase.PLAYING||seat!=currentSeat||index<0||index>=hands[seat].size())return false;Tile t=hands[seat].get(index);if(chain.isEmpty())return openingTile==null||(t.a==openingTile.a&&t.b==openingTile.b);return onLeft?t.has(left):t.has(right);}
    public boolean play(int seat,int index,boolean onLeft){if(!isLegal(seat,index,onLeft))return false;Tile t=hands[seat].remove(index);if(chain.isEmpty()){chain.add(t);left=t.a;right=t.b;}else if(onLeft){int open=t.other(left);if(open<0)return false;chain.add(0,new Tile(open,left));left=open;}else{int open=t.other(right);if(open<0)return false;chain.add(new Tile(right,open));right=open;}playedBy.add(seat);publiclyPlayed.add(t);passes=0;finishIfWon(seat);if(phase==Phase.PLAYING)advance();return true;}
    /** Draw one tile. The caller may repeat until a playable tile is found or stock is empty. */
    public Tile draw(int seat){if(phase!=Phase.PLAYING||seat!=currentSeat||stock.isEmpty())return null;Tile t=stock.remove(stock.size()-1);hands[seat].add(t);return t;}
    public boolean pass(int seat){if(phase!=Phase.PLAYING||seat!=currentSeat||!stock.isEmpty()||hasMove(seat))return false;passes++;if(passes>=seats)finishBlocked();else advance();return true;}
    public boolean hasMove(int seat){for(Tile t:hands[seat])if(chain.isEmpty()?(openingTile==null||(t.a==openingTile.a&&t.b==openingTile.b)):(t.has(left)||t.has(right)))return true;return false;}
    public Move chooseAiMove(int seat){if(seat!=currentSeat||phase!=Phase.PLAYING)return null;List<Move> moves=new ArrayList<>();for(int i=0;i<hands[seat].size();i++){Tile t=hands[seat].get(i);if(chain.isEmpty()){if(openingTile==null||(t.a==openingTile.a&&t.b==openingTile.b))moves.add(new Move(seat,i,true));}else{if(t.has(left))moves.add(new Move(seat,i,true));if(t.has(right))moves.add(new Move(seat,i,false));}}if(moves.isEmpty())return null;
        Move best=moves.get(0);double bestScore=-1e9;
        for(Move m:moves){
            Tile t=hands[seat].get(m.index);int next=m.left?t.other(left):t.other(right);
            double score=t.pips()*0.24+(t.a==t.b?1.6:0)+(hands[seat].size()==1?1000:0);
            int support=0;for(int i=0;i<hands[seat].size();i++)if(i!=m.index&&hands[seat].get(i).has(next))support++;
            score+=support*(difficulty[seat]>=HARD?2.0:1.0);
            if(difficulty[seat]>=HARD){
                // Belief-state estimate: reconstruct only the unseen pool from our own hand and
                // public plays. Never inspect an opponent hand or the boneyard contents.
                int unseen=0,matching=0;
                for(int a=0;a<=6;a++)for(int b=a;b<=6;b++){
                    boolean known=containsValue(publiclyPlayed,a,b);
                    if(!known)for(int i=0;i<hands[seat].size();i++){Tile own=hands[seat].get(i);if(own.a==a&&own.b==b){known=true;break;}}
                    if(!known){unseen++;if(a==next||b==next)matching++;}
                }
                double exposure=unseen==0?0.0:(double)matching/unseen;
                // Prefer ends with fewer unseen matches (block likelihood), while retaining
                // numbers we can continue with. Royal weights this estimate more strongly.
                score-=exposure*(difficulty[seat]==ROYAL?8.0:4.2);
                score+=Math.min(4,publicCount(next))*0.38;
                if(mode==4){int nextSeat=(seat+1)%seats;if(teamOf(nextSeat)==teamOf(seat))score+=support*0.45;}
            }
            if(difficulty[seat]==EASY)score+=rng.nextDouble()*6.0;
            else if(difficulty[seat]==MEDIUM)score+=rng.nextDouble()*2.2;
            else if(difficulty[seat]==ROYAL)score+=support*0.55+rng.nextDouble()*0.12;
            if(score>bestScore){bestScore=score;best=m;}
        }
        return best;
    }
    private boolean containsValue(Set<Tile> set,int a,int b){for(Tile t:set)if((t.a==a&&t.b==b)||(t.a==b&&t.b==a))return true;return false;}
    private int publicCount(int value){int n=0;for(Tile t:publiclyPlayed)if(t.has(value))n++;return n;}
    public boolean playAiTurn(){int s=currentSeat;if(phase!=Phase.PLAYING)return false;while(!hasMove(s)&&!stock.isEmpty())draw(s);if(!hasMove(s))return pass(s);Move m=chooseAiMove(s);return m!=null&&play(s,m.index,m.left);}
    private void advance(){currentSeat=(currentSeat+1)%seats;}
    private void finishIfWon(int seat){if(!hands[seat].isEmpty())return;phase=Phase.ROUND_OVER;winningSeat=seat;winningTeam=teamOf(seat);}
    private void finishBlocked(){phase=Phase.ROUND_OVER;int[] sums=new int[mode==4?2:seats];for(int s=0;s<seats;s++)for(Tile t:hands[s])sums[teamOf(s)]+=t.pips();int min=Integer.MAX_VALUE;for(int v:sums)min=Math.min(min,v);int winner=-1;for(int i=0;i<sums.length;i++)if(sums[i]==min){if(winner!=-1){winningTeam=-1;winningSeat=-1;return;}winner=i;}winningTeam=winner;winningSeat=-1;}
    public int remainingPips(int seat){int sum=0;for(Tile t:hands[seat])sum+=t.pips();return sum;}
    public int remainingTeamPips(int team){int sum=0;for(int s=0;s<seats;s++)if(teamOf(s)==team)sum+=remainingPips(s);return sum;}
}
