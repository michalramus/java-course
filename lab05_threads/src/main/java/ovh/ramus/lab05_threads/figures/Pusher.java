package ovh.ramus.lab05_threads.figures;

import ovh.ramus.lab05_threads.board.Board;

import java.util.concurrent.TimeUnit;

public class Pusher extends Figure {
    public Pusher(Board board, int x, int y, String id, long moveDelay) {
        super(board, x, y, id, moveDelay);
    }

    @Override
    protected void step() throws Exception {
        // randomly rotate sometimes
        if (Math.random() < 0.3) rotate45();
        // attempt to move forward, if occupied try to push
        int nx = x + DX[dirIndex];
        int ny = y + DY[dirIndex];
        // wrap around (toroidal board)
        nx = ((nx % board.getWidth()) + board.getWidth()) % board.getWidth();
        ny = ((ny % board.getHeight()) + board.getHeight()) % board.getHeight();

        var dst = board.getCell(nx, ny);
        // don't move onto creator-operated cell
        if (dst.creatorOperating) return;

        // try to lock destination
        if (!dst.lock.tryLock(200, TimeUnit.MILLISECONDS)) return;
        try {
            if (dst.occupant == null) {
                // move into it
                var src = board.getCell(x, y);
                if (!src.lock.tryLock(200, TimeUnit.MILLISECONDS)) return;
                try {
                    src.occupant = null;
                    dst.occupant = this;
                    x = nx;
                    y = ny;
                } finally {
                    src.lock.unlock();
                }
            } else {
                // attempt to push occupant one step further
                int nnx = nx + DX[dirIndex];
                int nny = ny + DY[dirIndex];
                // wrap around
                nnx = ((nnx % board.getWidth()) + board.getWidth()) % board.getWidth();
                nny = ((nny % board.getHeight()) + board.getHeight()) % board.getHeight();

                var after = board.getCell(nnx, nny);
                if (after.creatorOperating) return;
                if (!after.lock.tryLock(200, TimeUnit.MILLISECONDS)) return;
                try {
                    if (after.occupant == null) {
                        // move occupant forward
                        Figure other = (Figure) dst.occupant;
                        dst.occupant = this;
                        after.occupant = other;
                        other.x = nnx;
                        other.y = nny;
                        // vacate source
                        var src = board.getCell(x, y);
                        try {
                            if (src.lock.tryLock(200, TimeUnit.MILLISECONDS)) {
                                try {
                                    src.occupant = null;
                                    x = nx;
                                    y = ny;
                                } finally {
                                    src.lock.unlock();
                                }
                            }
                        } catch (InterruptedException ignored) {
                        }
                    }
                } finally {
                    after.lock.unlock();
                }
            }
        } finally {
            dst.lock.unlock();
        }
    }
}
