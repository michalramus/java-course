package ovh.ramus.lab05_threads.figures;

import lombok.Getter;
import ovh.ramus.lab05_threads.board.Board;

import java.util.concurrent.TimeUnit;

public abstract class Figure extends Thread {
    protected final Board board;
    @Getter
    protected volatile int x;
    @Getter
    protected volatile int y;
    protected volatile int dirIndex = 0; // 0..7 for 8 directions
    protected volatile boolean alive = true;
    protected final String id;
    protected long moveDelay; // milliseconds between moves

    // 8 directions (dx, dy)
    protected static final int[] DX = {0, 1, 1, 1, 0, -1, -1, -1};
    protected static final int[] DY = {-1, -1, 0, 1, 1, 1, 0, -1};

    protected Figure(Board board, int x, int y, String id, long moveDelay) {
        this.board = board;
        this.x = x;
        this.y = y;
        this.id = id;
        this.moveDelay = moveDelay;
        setName(id);
    }

    public void rotate45() {
        dirIndex = (dirIndex + 1) % 8;
    }

    protected boolean tryMoveForward() {
        int nx = x + DX[dirIndex];
        int ny = y + DY[dirIndex];
        // wrap around (toroidal board)
        nx = ((nx % board.getWidth()) + board.getWidth()) % board.getWidth();
        ny = ((ny % board.getHeight()) + board.getHeight()) % board.getHeight();

        var src = board.getCell(x, y);
        var dst = board.getCell(nx, ny);

        // don't move onto fields where creator operates
        if (dst.creatorOperating) return false;

        // Acquire locks in consistent order to avoid deadlock
        var first = src;
        var second = dst;
        if (System.identityHashCode(first) > System.identityHashCode(second)) {
            first = dst;
            second = src;
        }
        try {
            if (!first.lock.tryLock(200, TimeUnit.MILLISECONDS)) return false;
            if (!second.lock.tryLock(200, TimeUnit.MILLISECONDS)) {
                first.lock.unlock();
                return false;
            }
        } catch (InterruptedException e) {
            return false;
        }

        try {
            if (dst.occupant != null) return false;
            // move
            src.occupant = null;
            dst.occupant = this;
            this.x = nx;
            this.y = ny;
            return true;
        } finally {
            second.lock.unlock();
            first.lock.unlock();
        }
    }

    public void kill() {
        alive = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (alive) {
            try {
                step();
                Thread.sleep(moveDelay);
            } catch (InterruptedException e) {
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // cleanup on death
        board.removeFigure(this);
    }

    protected abstract void step() throws Exception;
}
