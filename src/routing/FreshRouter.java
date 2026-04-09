package routing;

import core.Settings;
import core.Message;
import core.SimClock;

/**
 * Agresif menyebarkan pesan layaknya Epidemic, 
 * TETAPI sangat selektif: Menolak pesan tua (kadaluarsa dini).
 */
public class FreshRouter extends EpidemicRouter {
    
    public FreshRouter(Settings s) {
        super(s);
    }
    
    protected FreshRouter(FreshRouter r) {
        super(r);
    }
    
    @Override
    public MessageRouter createNewRouter() {
        return new FreshRouter(this);
    }
    
    @Override
    protected int checkReceiving(Message m) {
        // Hitung umur pesan di jaringan sejak ia lahir!
        double age = SimClock.getTime() - m.getCreationTime();
        
        // EDGE CASE: Kebijakan Drop Policy (Reject jika lebih dari 2000 detik)
        if (age > 2000.0) {
            // Berpura-pura memori penuh untuk menolaknya (Memanipulasi sistem)
            return MessageRouter.DENIED_NO_SPACE; 
        }
        
        return super.checkReceiving(m);
    }
}
