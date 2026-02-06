package ovh.ramus.lab05_threads.figures;

import ovh.ramus.lab05_threads.board.Board;

public class Shooter extends Figure {
    public Shooter(Board board, int x, int y, String id, long moveDelay) {
        super(board, x, y, id, moveDelay);
    }

    @Override
    protected void step() throws Exception {
        // rotate a bit randomly
        if (Math.random() < 0.2) rotate45();
        // shoot in facing direction up to 3 fields
        for (int i = 1; i <= 3; i++) {
            int tx = x + i * DX[dirIndex];
            int ty = y + i * DY[dirIndex];
            // wrap around (toroidal board)
            tx = ((tx % board.getWidth()) + board.getWidth()) % board.getWidth();
            ty = ((ty % board.getHeight()) + board.getHeight()) % board.getHeight();

            boolean stop = board.takeOverCell(tx, ty);
            if (stop) break;
            // small pause to simulate propagation
            try {
                Thread.sleep(80);
            } catch (InterruptedException e) {
                break;
            }
        }
        // occasionally move forward
        if (Math.random() < 0.4) tryMoveForward();
    }
}
