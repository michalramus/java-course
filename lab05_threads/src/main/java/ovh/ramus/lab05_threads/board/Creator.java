package ovh.ramus.lab05_threads.board;

import ovh.ramus.lab05_threads.figures.Figure;
import ovh.ramus.lab05_threads.figures.Searcher;
import ovh.ramus.lab05_threads.figures.Pusher;
import ovh.ramus.lab05_threads.figures.Shooter;

// import java.util.concurrent.atomic.AtomicInteger;

public class Creator extends Thread {
    private final Board board;
    private volatile boolean running = true;
    private volatile int idCounter = 1;
    private final long creatorDelay; // milliseconds between creation cycles
    private final double timeScaler;

    public Creator(Board board, long creatorDelay, double timeScaler) {
        this.board = board;
        this.creatorDelay = creatorDelay;
        this.timeScaler = timeScaler;
        setName("Creator");
    }

    public void shutdown() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(creatorDelay);
            } catch (InterruptedException e) {
                break;
            }

            // choose action: treasure (30%), figure (60%), nothing (10%)
            double r = Math.random();
            if (r < 0.3) {
                // Don't create new treasures if there are already 7 or more
                if (board.getTreasuresSnapshot().size() >= 7) {
                    continue;
                }
                
                int[] pos = board.getRandomFreeCell();
                if (pos != null) {
                    int x = pos[0], y = pos[1];
                    Cell c = board.getCell(x, y);
                    try {
                        if (c.lock.tryLock(100, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            try {
                                if (c.occupant == null && c.treasure == null) {
                                    c.creatorOperating = true;
                                    Thread.sleep(100); // simulate placement time
                                    Treasure t = new Treasure(x, y);
                                    c.treasure = t;
                                    board.addTreasure(t);
                                    c.creatorOperating = false;
                                }
                            } finally {
                                c.creatorOperating = false;
                                c.lock.unlock();
                            }
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            } else if (r < 0.9) {
                // Don't create new figures if there are already 18 or more
                if (board.getFiguresSnapshot().size() >= 18) {
                    continue;
                }
                
                int[] pos = board.getRandomFreeCell();
                if (pos != null) {
                    int x = pos[0], y = pos[1];
                    Cell c = board.getCell(x, y);
                    try {
                        if (c.lock.tryLock(100, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            try {
                                if (c.occupant == null) {
                                    c.creatorOperating = true;
                                    Thread.sleep(100); // simulate placement time
                                    // choose figure type with simple weights
                                    double t = Math.random();
                                    Figure f;
                                    // String id = "F" + idCounter.getAndIncrement();
                                    String id = "F" + (idCounter++);
                                    long moveDelay = (long) (300 / timeScaler);
                                    
                                    // Don't create Pusher if there are already 6 or more
                                    if (t < 0.5) {
                                        f = new Searcher(board, x, y, id + "-S", moveDelay);
                                    } else if (t < 0.8 && board.countPushers() < 6) {
                                        f = new Pusher(board, x, y, id + "-P", moveDelay);
                                    } else {
                                        f = new Shooter(board, x, y, id + "-SH", moveDelay);
                                    }
                                    
                                    c.occupant = f;
                                    board.addFigure(f);
                                    f.start();
                                    c.creatorOperating = false;
                                }
                            } finally {
                                c.creatorOperating = false;
                                c.lock.unlock();
                            }
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        }
    }
}
