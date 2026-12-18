import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public class StockGuardTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException|IllegalStateException e){return;}throw new AssertionError("Expected rejection");}
    public static void main(String[] args)throws Exception{
        var g=new StockGuard(Map.of("RING",20));var r=g.reserve("a","RING",15);
        check(g.available("RING")==5);check(g.reserve("a","RING",15).equals(r));
        reject(()->g.reserve("a","RING",14));reject(()->g.reserve("b","RING",6));reject(()->g.reserve("b","RING",0));
        g.transition("a",StockGuard.Status.RELEASED);check(g.available("RING")==20);g.transition("a",StockGuard.Status.RELEASED);check(g.available("RING")==20);
        g.reserve("c","RING",20);g.transition("c",StockGuard.Status.FULFILLED);check(g.available("RING")==0);reject(()->g.transition("c",StockGuard.Status.RELEASED));
        var c=new StockGuard(Map.of("RING",20));var pool=Executors.newFixedThreadPool(8);var start=new CountDownLatch(1);var wins=new AtomicInteger();var fs=new ArrayList<Future<?>>();
        for(int i=0;i<50;i++){final int n=i;fs.add(pool.submit(()->{start.await();try{c.reserve("r"+n,"RING",1);wins.incrementAndGet();}catch(IllegalStateException expected){}return null;}));}
        start.countDown();for(var f:fs)f.get(5,TimeUnit.SECONDS);pool.shutdown();check(wins.get()==20);check(c.available("RING")==0);check(c.history().size()==20);
        System.out.println("StockGuard: balance, idempotency, state transitions and 50-request contention tests passed.");
    }
}
