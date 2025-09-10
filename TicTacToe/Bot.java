package TicTacToe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

class Bot extends Player{
    HashMap<String, Integer> moveList;
    //USE A HASHSET INSTEAD. Have a key for each square, and add to the priority whenever something makes a move more favourable. At the end, choose move with highest priority
    Board currentBoard;

    public Bot(Board currentBoard, char symbol){
        super("AI", symbol);
        this.moveList = new HashMap<>();
        this.currentBoard = currentBoard;
    }

    public int getRowNull(char[] row){
        int rowNullIndex = 0;
        for(int i = 0; i < row.length; i++){
            if(row[i] == '\0'){
                rowNullIndex = i;
            }
        }
        return(rowNullIndex);
    }

    public int getColumnNull(char[][] square, int column){
        int columnNullIndex = 0;
        for(int row = 0; row < 3; row++){
            if(square[row][column] == '\0'){
                columnNullIndex = row;
            }
        }
        return(columnNullIndex);
    }

    public void updateMoveList(String move, int priority){
        Integer currentPriority = this.moveList.get(move);
        if(currentPriority == null){
            this.moveList.put(move, priority);
        }
        else{
            this.moveList.put(move, (currentPriority + priority));
        }
    }

    public boolean checkMove(String move, char[][] board){
        if(board[move.charAt(0) - '0'][move.charAt(3) - '0'] == '\0'){
            return(true);
        }
        return(false);
    }

    public String optimalMove(){
        //Calculate the best move based on the board. AI is X, Player is O
        //Look through and assign priority to each square. Go with move with highest priority. If there is move than one moves og highest priority, pick random
        //Priority goes as follows:
        /*
         * A winning move - 200
         * Player has 2 squares in a row, so block this by placing in the third - 100
         * Next to one of the AIs squares, with potential for a three in a row. More if there is multiple paths - 20 per possible path
         * On its own with potential for three in a row, more if there is multiple paths - 5 per possible path
         * Random spot - will likely be caused by a stalemate - 0
         */
        char[][] board = currentBoard.getBoard();
        this.moveList.clear();
        for(int i = 0; i < 3; i++){
            //Check rows
            int rowXCount= 0;
            int rowOCount = 0;
            int rowNullCount = 0;
            int columnXCount = 0;
            int columnOCount = 0;
            int columnNullCount = 0;
            for(int j = 0; j < 3; j++){
                if(board[i][j] == 'X'){
                    rowXCount++;
                }
                else if(board[i][j] == 'O'){
                    rowOCount++;
                }
                else{
                    rowNullCount++;
                }
                if(board[j][i] == 'X'){
                    columnXCount++;
                }
                else if(board[j][i] == 'O'){
                    columnOCount++;
                }
                else{
                    columnNullCount++;
                }
            }
            if((rowXCount == 2) && (rowNullCount == 1)){
                String move = ("" + i + ", " + getRowNull(board[i]));
                updateMoveList(move, 200);
            }
            else if((rowOCount == 2) && (rowNullCount == 1)){
                String move = ("" + i + ", " + getRowNull(board[i]));
                updateMoveList(move, 100);
            }
            else if((rowXCount == 1) && (rowNullCount == 2)){
                for(int j = 0; j < 3; j++){
                    if(board[i][j] == '\0'){
                        String move = ("" + i + ", " + j);
                        updateMoveList(move, 20);
                    }
                }
            }
            else if(rowNullCount == 3){
                for(int j = 0; j < 3; j++){
                    String move = ("" + i + ", " + j);
                    updateMoveList(move, 5);
                }
            }
            //Column logic
            if((columnXCount == 2) && (columnNullCount == 1)){
                String move = ("" + getColumnNull(board, i) + ", " + i);
                updateMoveList(move, 200);
            }
            else if((columnOCount == 2) && (columnNullCount == 1)){
                String move = ("" + getColumnNull(board, i) + ", " + i);
                updateMoveList(move, 100);
            }
            else if((columnXCount == 1) && (columnNullCount == 2)){
                for(int j = 0; j < 3; j++){
                    if(board[j][i] == '\0'){
                        String move = ("" + j + ", " + i);
                        updateMoveList(move, 20);
                    }
                }
            }
            else if(columnNullCount == 3){
                for(int j = 0; j < 3; j++){
                    String move = ("" + j + ", " + i);
                    updateMoveList(move, 5);
                }
            }
            else{
                for(int j = 0; j < 3; j++){
                    String move = ("" + i + ", " + j);
                    updateMoveList(move, 0);
                }
            }
        }
        //Diagonal logic
        int firstDiagXCount = 0;
        int firstDiagOCount = 0;
        int firstDiagNullCount = 0;
        int secondDiagXCount = 0;
        int secondDiagOCount = 0;
        int secondDiagNullCount = 0;
        for(int i = 0; i < 3; i++){
            if(board[i][i] == 'X'){
                firstDiagXCount++;
            }
            else if(board[i][i] == 'O'){
                firstDiagOCount++;
            }
            else{
                firstDiagNullCount++;
            }
            if(board[i][2-i] == 'X'){
                secondDiagXCount++;
            }
            else if(board[i][2-i] == 'O'){
                secondDiagOCount++;
            }
            else{
                secondDiagNullCount++;
            }
        }
        if((firstDiagXCount == 2) && (firstDiagNullCount == 1)){
            for(int i = 0; i < 3; i++){
                if(board[i][i] == '\0'){
                    String move = ("" + i + ", " + i);
                    updateMoveList(move, 200);
                }
            }
        }
        else if((firstDiagOCount == 2) && (firstDiagNullCount == 1)){
            for(int i = 0; i < 3; i++){
                if(board[i][i] == '\0'){
                    String move = ("" + i + ", " + i);
                    updateMoveList(move, 100);
                }
            }
        }
        else if((firstDiagXCount == 1) && (firstDiagNullCount == 2)){
            for(int i = 0; i < 3; i++){
                if(board[i][i] == '\0'){
                    String move = ("" + i + ", " + i);
                    updateMoveList(move, 20);
                }
            }
        }
        else if(firstDiagNullCount == 3){
            for(int i = 0; i < 3; i++){
                if(board[i][i] == '\0'){
                    String move = ("" + i + ", " + i);
                    updateMoveList(move, 5);
                }
            }
        }
        //Loop through hashMap and select highest value. If there are multiple, get a random one. Make sure this move is valid.
        int mostPriority = 0;
        ArrayList<String> bestMoves = new ArrayList<>();
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                String move = ("" + i + ", " + j);
                if(!this.moveList.containsKey(move)){
                    continue;
                }
                if(this.moveList.get(move) > mostPriority){
                    bestMoves.clear();
                    bestMoves.add(move);
                    mostPriority = this.moveList.get(move);
                }
                else if(this.moveList.get(move) == mostPriority){
                    bestMoves.add(move);
                }
            }
        }
        boolean validMove = false;
        Random random = new Random();
        String move = "";
        while(!validMove){
            move = bestMoves.get(random.nextInt(bestMoves.size()));
            if(move.equals(null)){
                continue;
            }
            validMove = checkMove(move, board);
        }
        return(move);
    }
}