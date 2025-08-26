package game2048;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Controller extends KeyAdapter {
    private static final int WINNING_TILE = 2048;

    private Model model;
    private View view;

    public Controller(Model model) {
        this.model = model;
        view = new View(this);
    }

    public Tile[][] getGameTiles(){
        return model.getGameTiles();
    }

    public View getView() {
        return view;
    }

    public int getScore(){
        return model.score;
    }

    public void resetGame(){
        model.resetGameTiles();
        model.score = 0;
        model.maxTile = 2;
        view.isGameLost = false;
        view.isGameWon = false;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) resetGame();
        if (!model.canMove()) view.isGameLost = true;
        switch (e.getKeyCode()){
            case KeyEvent.VK_LEFT -> model.left();
            case KeyEvent.VK_RIGHT -> model.right();
            case KeyEvent.VK_UP -> model.up();
            case KeyEvent.VK_DOWN -> model.down();
            case KeyEvent.VK_Z -> model.rollback();
            case KeyEvent.VK_A -> model.autoMove();
        }

        if (model.maxTile == WINNING_TILE) view.isGameWon = true;

        view.repaint();
    }
}
