import java.util.*;

/** Inventory reservations with an atomic balance update and explicit state transitions. */
public final class StockGuard {
    public enum Status { HELD, RELEASED, FULFILLED }
    public record Reservation(String id, String sku, int qty, Status status) {}
    private final Map<String,Integer> available = new HashMap<>();
    private final Map<String,Reservation> ledger = new LinkedHashMap<>();
    public StockGuard(Map<String,Integer> initial) {
        Objects.requireNonNull(initial);
        initial.forEach((sku,qty)->{if(sku==null||sku.isBlank()||qty==null||qty<0)throw new IllegalArgumentException("Invalid stock");available.put(sku,qty);});
    }
    public synchronized int available(String sku) {
        Integer qty=available.get(sku);if(qty==null)throw new IllegalArgumentException("Unknown SKU");return qty;
    }
    public synchronized Reservation reserve(String id,String sku,int qty) {
        if(id==null||id.isBlank()||qty<=0)throw new IllegalArgumentException("Invalid request");
        int remaining=available(sku);var old=ledger.get(id);
        if(old!=null){if(!old.sku().equals(sku)||old.qty()!=qty)throw new IllegalArgumentException("Request ID conflict");return old;}
        if(qty>remaining)throw new IllegalStateException("Insufficient inventory");
        var r=new Reservation(id,sku,qty,Status.HELD);available.put(sku,remaining-qty);ledger.put(id,r);return r;
    }
    public synchronized Reservation transition(String id,Status target) {
        var old=ledger.get(id);
        if(old==null||target==null||target==Status.HELD)throw new IllegalArgumentException("Invalid transition");
        if(old.status()==target)return old;
        if(old.status()!=Status.HELD)throw new IllegalStateException("Reservation is already closed");
        if(target==Status.RELEASED)available.put(old.sku(),Math.addExact(available(old.sku()),old.qty()));
        var r=new Reservation(id,old.sku(),old.qty(),target);ledger.put(id,r);return r;
    }
    public synchronized List<Reservation> history(){return List.copyOf(ledger.values());}
}
