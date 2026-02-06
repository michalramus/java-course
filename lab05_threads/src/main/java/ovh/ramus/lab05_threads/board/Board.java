package ovh.ramus.lab05_threads.board;

import lombok.Getter;
import ovh.ramus.lab05_threads.figures.Figure;
import ovh.ramus.lab05_threads.figures.Pusher;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class Board {
    @Getter
    private final int width;
    @Getter
    private final int height;
    private final Cell[][] cells;
    private final List<Figure> figures = new ArrayList<>();
    private final List<Treasure> treasures = new ArrayList<>();
    private final Random rnd = new Random();

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
        cells = new Cell[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                cells[r][c] = new Cell();
            }
        }
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public Cell getCell(int x, int y) {
        return cells[y][x];
    }

    public synchronized void addFigure(Figure f) {
        figures.add(f);
    }

    public synchronized void addTreasure(Treasure t) {
        treasures.add(t);
    }

    public synchronized void removeFigure(Figure f) {
        // clear occupant if still present
        if (isInBounds(f.getX(), f.getY())) {
            Cell cell = getCell(f.getX(), f.getY());
            try {
                if (cell.lock.tryLock(200, TimeUnit.MILLISECONDS)) {
                    try {
                        if (cell.occupant == f) cell.occupant = null;
                    } finally {
                        cell.lock.unlock();
                    }
                }
            } catch (InterruptedException ignored) {
            }
        }
        figures.remove(f);
    }

    public synchronized Treasure pickupTreasure(int x, int y) {
        if (!isInBounds(x, y)) return null;
        Cell cell = getCell(x, y);
        try {
            if (!cell.lock.tryLock(200, TimeUnit.MILLISECONDS)) return null;
        } catch (InterruptedException e) {
            return null;
        }
        try {
            Treasure t = cell.treasure;
            if (t != null) {
                cell.treasure = null;
                treasures.remove(t);
            }
            return t;
        } finally {
            cell.lock.unlock();
        }
    }

    // Called by Shooter. Returns true if shot should stop propagation (hit or pusher encountered)
    public boolean takeOverCell(int tx, int ty) {
        if (!isInBounds(tx, ty)) return true;
        Cell cell = getCell(tx, ty);
        try {
            if (!cell.lock.tryLock(300, TimeUnit.MILLISECONDS)) return true;
        } catch (InterruptedException e) {
            return true;
        }
        try {
            if (cell.creatorOperating) return true; // shot cannot pass
            if (cell.occupant == null) return false; // no occupant, continue
            Figure target = cell.occupant;
            // taking over: prevent movement briefly
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
            if (target instanceof Pusher) {
                return true; // stop propagation
            } else {
                // hit: remove target
                target.kill();
                cell.occupant = null;
                return true;
            }
        } finally {
            cell.lock.unlock();
        }
    }

    public synchronized List<Figure> getFiguresSnapshot() {
        return new ArrayList<>(figures);
    }

    public synchronized int countPushers() {
        return (int) figures.stream()
                .filter(f -> f instanceof Pusher)
                .count();
    }

    public synchronized List<Treasure> getTreasuresSnapshot() {
        return new ArrayList<>(treasures);
    }

    public int[] getRandomFreeCell() {
        for (int tries = 0; tries < 100; tries++) {
            int rx = rnd.nextInt(width);
            int ry = rnd.nextInt(height);
            Cell c = getCell(rx, ry);
            // Just check if cell looks free, don't check locks yet
            if (c.occupant == null && c.treasure == null && !c.creatorOperating) {
                return new int[]{rx, ry};
            }
        }
        return null;
    }
}
