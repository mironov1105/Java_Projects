package game2048;

import java.util.*;

public class Model {
    private final int FIELD_WIDTH = 4;
    private Tile[][] gameTiles;
    int score = 0;
    int maxTile = 2;
    private boolean isSaveNeeded = true;
    private Stack<Tile[][]> previousStates = new Stack<>();
    private Stack<Integer> previousScores = new Stack<>();
    public int[] arr =new int[] {1, 3, 5};

    public Model() {
        resetGameTiles();
    }

    public Tile[][] getGameTiles() {
        return gameTiles;
    }

    private void addTile(){
        List<Tile> emptyTiles = getEmptyTiles();
        if (emptyTiles.isEmpty()) return;

        Tile emptyTile = emptyTiles.get((int)(Math.random() * emptyTiles.size()) % emptyTiles.size());
        emptyTile.value = Math.random() < 0.9 ? 2 : 4;
    }

    private List<Tile> getEmptyTiles(){
        final List<Tile> emptyTiles = new ArrayList<>();

        for (Tile[] tileArray : gameTiles){
            for (Tile tile : tileArray){
                if (tile.isEmpty())
                    emptyTiles.add(tile);
            }
        }

        return emptyTiles;
    }

    private boolean compressTiles(Tile[] tiles){
        boolean isCompress = false;
        int insertPosition = 0;
        for (int i = 0; i < tiles.length; i++){
            if (!tiles[i].isEmpty()){
                if (i != insertPosition){
                    tiles[insertPosition] = tiles[i];
                    tiles[i] = new Tile();
                    isCompress = true;
                }
                insertPosition++;
            }
        }

        return isCompress;
    }

    private boolean mergeTiles(Tile[] tiles){
        LinkedList<Tile> list = new LinkedList<>();
        boolean isMerge = false;

        for (int i = 0; i < FIELD_WIDTH; i++){
            if (tiles[i].isEmpty()) continue;

            if (i < FIELD_WIDTH - 1 && tiles[i].value == tiles[i + 1].value){
                int updateValue = tiles[i].value * 2;
                if (updateValue > maxTile) maxTile = updateValue;

                score += updateValue;
                list.addLast(new Tile(updateValue));
                tiles[i + 1].value = 0;
                isMerge = true;
            } else {
                list.addLast(new Tile(tiles[i].value));
            }

            tiles[i].value = 0;
        }

        for (int i = 0; i < list.size(); i++)
            tiles[i] = list.get(i);

        return isMerge;
    }

    public boolean canMove(){
        for (int i = 0; i < FIELD_WIDTH; i++) {
            for (int j = 0; j < FIELD_WIDTH; j++) {
                if (gameTiles[i][j].isEmpty()) return true;

                if (j < FIELD_WIDTH - 1 && gameTiles[i][j].value == gameTiles[i][j + 1].value) return true;
                if (i < FIELD_WIDTH - 1 && gameTiles[i][j].value == gameTiles[i + 1][j].value) return true;
            }
        }

        return false;
    }

    public void left(){
        if (isSaveNeeded) saveState(gameTiles);
        boolean isMove = false;
        for (int i = 0; i < FIELD_WIDTH; i++){
            if (compressTiles(gameTiles[i]) | mergeTiles(gameTiles[i])) isMove = true;
        }
        if (isMove) addTile();

        isSaveNeeded = true;
    }

    public void right(){
        saveState(gameTiles);
        rotate();
        rotate();
        left();
        rotate();
        rotate();
    }

    public void down(){
        saveState(gameTiles);
        rotate();
        left();
        rotate();
        rotate();
        rotate();
    }

    public void up(){
        saveState(gameTiles);
        rotate();
        rotate();
        rotate();
        left();
        rotate();
    }

    public void randomMove() {
        int n = ((int)(Math.random() * 100)) % 4;

        switch (n){
            case 0 -> left();
            case 1 -> right();
            case 2 -> up();
            case 3 -> down();
        }
    }

    public void autoMove(){
        PriorityQueue<MoveEfficiency> queue = new PriorityQueue<>(4, Collections.reverseOrder());
        queue.offer(getMoveEfficiency(this::left));
        queue.offer(getMoveEfficiency(this::right));
        queue.offer(getMoveEfficiency(this::up));
        queue.offer(getMoveEfficiency(this::down));

        queue.peek().getMove().move();
    }

    private void rotate(){
        Tile[][] tempArr = new Tile[FIELD_WIDTH][FIELD_WIDTH];
        for (int i = 0; i < FIELD_WIDTH; i++) {
            for(int j = 0; j < FIELD_WIDTH; j++){
                tempArr[j][FIELD_WIDTH - i - 1] = gameTiles[i][j];
            }
        }

        gameTiles = tempArr;
    }

    private void saveState(Tile[][] game){
        Tile[][] state = new Tile[FIELD_WIDTH][FIELD_WIDTH];
        for (int i = 0; i < FIELD_WIDTH; i++) {
            for (int j = 0; j < FIELD_WIDTH; j++) {
                state[i][j] = new Tile(game[i][j].value);
            }
        }

        previousStates.push(state);
        previousScores.push(score);
        isSaveNeeded = false;
    }

    public void rollback(){
        if (previousStates.isEmpty() | previousScores.isEmpty()) return;

        gameTiles = previousStates.pop();
        score = previousScores.pop();
    }

    public boolean hasBoardChanged(){
        Tile[][] tiles = previousStates.peek();
        for (int i = 0; i < FIELD_WIDTH; i++) {
            for (int j = 0; j < FIELD_WIDTH; j++) {
                if (gameTiles[i][j].value != tiles[i][j].value) return true;
            }
        }

        return false;
    }

    public MoveEfficiency getMoveEfficiency(Move move){
        MoveEfficiency moveEfficiency = new MoveEfficiency(-1, 0, move);
        move.move();
        if (hasBoardChanged())
            moveEfficiency = new MoveEfficiency(getEmptyTiles().size(), score, move);

        rollback();
        return moveEfficiency;
    }

    public void resetGameTiles(){
        gameTiles = new Tile[FIELD_WIDTH][FIELD_WIDTH];
        for (int i = 0; i < FIELD_WIDTH; i++){
            for (int j = 0; j < FIELD_WIDTH; j++){
                gameTiles[i][j] = new Tile();
            }
        }

        addTile();
        addTile();
    }
}
