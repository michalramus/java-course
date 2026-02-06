package ovh.ramus.lab05_threads.figures;

import ovh.ramus.lab05_threads.board.Board;

public class Searcher extends Figure {
    private int found = 0;

    public Searcher(Board board, int x, int y, String id, long moveDelay) {
        super(board, x, y, id, moveDelay);
    }

    @Override
    protected void step() throws Exception {
        // try to move forward
        boolean moved = tryMoveForward();
        if (moved) {
            // check for treasure
            var t = board.pickupTreasure(x, y);
            if (t != null) {
                found++;
                if (found >= 10) {
                    // become shooter - replace self directly
                    var cell = board.getCell(x, y);
                    try {
                        if (cell.lock.tryLock(200, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            try {
                                Shooter s = new Shooter(board, x, y, id + "-shooter", moveDelay);
                                cell.occupant = s;
                                board.addFigure(s);
                                s.start();
                                kill();
                                return;
                            } finally {
                                cell.lock.unlock();
                            }
                        }
                    } catch (InterruptedException ignored) {}
                }
            }
        } else {
            if (Math.random() < 0.4) rotate45();
        }
    }
}
