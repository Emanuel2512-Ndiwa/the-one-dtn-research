package routing;

import core.Settings;
import core.Message;

/**
 * Router Hemat Memori. Mengawasi batas Buffer dengan sangat ketat.
 * Berhenti menerima pesan jika buffer sudah lebih dari 40% penuh.
 */
public class LazyRouter extends EpidemicRouter {

    public LazyRouter(Settings s) {
        super(s);
    }

    protected LazyRouter(LazyRouter r) {
        super(r);
    }

    @Override
    public MessageRouter createNewRouter() {
        return new LazyRouter(this);
    }

    @Override
    protected int checkReceiving(Message m) {
        // EDGE CASE KENDALI MEMORI:
        // Cek jika kegemukan memori saat ini (occupancy) melebihi 40 Persen (40.0)
        if (this.getBufferOccupancy() > 40.0) {
            return MessageRouter.DENIED_NO_SPACE;
        }
        
        return super.checkReceiving(m);
    }
}
