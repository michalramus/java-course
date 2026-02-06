package ovh.ramus.lab05_threads.board;

import java.util.concurrent.locks.ReentrantLock;

import ovh.ramus.lab05_threads.figures.Figure;

public class Cell {
    public final ReentrantLock lock = new ReentrantLock();
    public volatile Figure occupant = null;
    public volatile Treasure treasure = null;
    public volatile boolean creatorOperating = false;
}
