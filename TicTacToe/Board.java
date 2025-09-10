package TicTacToe;

import java.io.Console;

public class Board{
    
    private char[][] board;

    public Board(){
        this.board = new char[][]{{'\0', '\0', '\0'},
                                {'\0', '\0', '\0'},
                                {'\0', '\0', '\0'}};
    }

    public char[][] getBoard(){
        return(this.board);
    }

    public boolean populateBoard(int row, int column, Player player){
        /*
         * @return true if board is successfully updated
         * @return false if the board cannot be updated, e.g. square is already filled
         */
        if(board[row][column] == '\0'){
            board[row][column] = player.getSymbol();
            return(true);
        }
        else{
            return(false);
        }
    }

    public boolean checkWin(){
        for(int i = 0; i < 3; i++){
            if((board[i][0] == board[i][1]) && (board[i][0] == board[i][2]) && (board[i][0] != '\0')){
                return(true);
            }
            if((board[0][i] == board[1][i]) && (board[0][i] == board[2][i]) && (board[0][i] != '\0')){
                return(true);
            }
        }
        if((board[0][0] == board[1][1]) && (board[0][0] == board[2][2]) && (board[0][0] != '\0')){
            return(true);
        }
        if((board[2][0] == board[1][1]) && (board[2][0] == board[0][2]) && (board[2][0] != '\0')){
            return(true);
        }
        return(false);
    }

    public char whoWon(){
        for(int i = 0; i < 3; i++){
            if((board[i][0] == board[i][1]) && (board[i][0] == board[i][2]) && (board[i][0] == 'O')){
                return('O');
            }
            if((board[0][i] == board[1][i]) && (board[0][i] == board[2][i]) && (board[0][i] == 'O')){
                return('O');
            }
        }
        if((board[0][0] == board[1][1]) && (board[0][0] == board[2][2]) && (board[0][0] == 'O')){
            return('O');
        }
        if((board[2][0] == board[1][1]) && (board[2][0] == board[0][2]) && (board[2][0] == 'O')){
            return('O');
        }
        return('X');
    }

    public boolean checkBoardFull(){
        for(int row = 0; row < 3; row++){
            for(int column = 0; column < 3; column++){
                if(board[row][column] == '\0'){
                    return(false);
                }
            }
        }
        return(true);
    }

    public void refreshBoard(){
        this.board = new char[][]{{'\0', '\0', '\0'},
                                {'\0', '\0', '\0'},
                                {'\0', '\0', '\0'}};
    }

    public String getSquare(int row, int column){
        if(board[row][column] == '\0'){
            return(" ");
        }
        else{
            return(String.valueOf(board[row][column]));
        }
    }

    public void printBoard(){
        System.out.println(" " + getSquare(0, 0) + " | " + getSquare(0, 1) + " | " + getSquare(0, 2));
        System.out.println("-----------");
        System.out.println(" " + getSquare(1, 0) + " | " + getSquare(1, 1) + " | " + getSquare(1, 2));
        System.out.println("-----------");
        System.out.println(" " + getSquare(2, 0) + " | " + getSquare(2, 1) + " | " + getSquare(2, 2));
    }

    public static void main(String[] args) throws InvalidSquareException{
        Console console = System.console();
        Board gameBoard = new Board();
        boolean twoPlayer = false;
        boolean answered = false;
        while(!answered){
            String response = console.readLine("Do you want to play Single Player Mode? Enter Yes or No: ");
            if(response.toLowerCase().charAt(0) == 'y'){
                twoPlayer = false;
                answered = true;
            }
            else if(response.toLowerCase().charAt(0) == 'n'){
                twoPlayer = true;
                answered = true;
            }
            else{
                System.out.println("Invalid input, please try again");
            }
        }
        Player player1;
        Player player2;
        Bot bot;
        if(twoPlayer){
            String name1 = console.readLine("Player 1, please enter your name: ");
            String name2 = console.readLine("Player 2, please enter your name: ");
            player1 = new Player(name1, 'O');
            player2 = new Player(name2, 'X');
            bot = new Bot(gameBoard, 'H');
        }
        else{
            String name = console.readLine("Please enter your name: ");
            player1 = new Player(name, 'O');
            bot = new Bot(gameBoard, 'X');
            player2 = new Player("ERROR", 'H');
        }
        gameBoard.printBoard();
        while(gameBoard.checkWin() == false){
            if(gameBoard.checkBoardFull()){
                gameBoard.refreshBoard();
                gameBoard.printBoard();
            }
            boolean validInput = false;
            int row = 3;
            int column = 3;
            while(validInput == false){
                String playerInput = console.readLine(player1.getName() + ", please enter a row and column in the format \'row, column\': ");
                if((playerInput.length() < 4) || (!playerInput.contains(","))){
                    System.out.println("Invalid input structure");
                    continue;
                }
                char rowInput = playerInput.charAt(0);
                char columnInput = playerInput.charAt(3);
                if(rowInput == '1' || rowInput == '2' || rowInput == '3'){
                    if(columnInput == '1' || columnInput == '2' || columnInput == '3'){
                        if(gameBoard.getSquare(rowInput - '0' - 1, columnInput - '0' - 1).equals(" ")){
                            validInput = true;
                            row = rowInput - '0' - 1;
                            column = columnInput - '0' - 1;
                        }
                    }
                    else{
                        System.out.println("Invalid column, please try again");
                    }
                }
                else{
                    System.out.println("Invalid row, please try again");
                }
            }
            if(row == 3 || column == 3){
                throw(new InvalidSquareException("ERROR: row or column are not assigned correctly"));
            }
            else{
                gameBoard.populateBoard(row, column, player1);
            }
            if(gameBoard.checkWin()){
                continue;
            }
            if(gameBoard.checkBoardFull()){
                gameBoard.refreshBoard();
            }
            gameBoard.printBoard();
            if(twoPlayer){
                //Player 2 Logic
                validInput = false;
                row = 3;
                column = 3;
                while(validInput == false){
                    String playerInput = console.readLine(player2.getName() + ", please enter a row and column in the format \'row, column\': ");
                    char rowInput = playerInput.charAt(0);
                    char columnInput = playerInput.charAt(3);
                    if(rowInput == '1' || rowInput == '2' || rowInput == '3'){
                        if(columnInput == '1' || columnInput == '2' || columnInput == '3'){
                            if(gameBoard.getSquare(rowInput - '0' - 1, columnInput - '0' - 1).equals(" ")){
                                validInput = true;
                                row = rowInput - '0' - 1;
                                column = columnInput - '0' - 1;
                            }
                        }
                        else{
                            System.out.println("Invalid column, please try again");
                        }
                    }
                    else{
                        System.out.println("Invalid row, please try again");
                    }
                }
                if(row == 3 || column == 3){
                    throw(new InvalidSquareException("ERROR: row or column are not assigned correctly"));
                }
                else{
                    gameBoard.populateBoard(row, column, player2);
                    gameBoard.printBoard();
                }
            }
            else{
                //Calls to Bot to make a move
                System.out.print("AI is thinking");
                for(int i = 0; i < 3; i++){
                    try{
                        Thread.sleep(400);
                        System.out.print(".");
                    }
                    catch(InterruptedException e){
                        e.printStackTrace();
                    }
                }
                System.out.print('\n');
                String move = bot.optimalMove();
                gameBoard.populateBoard(move.charAt(0) - '0', move.charAt(3) - '0', bot);
                gameBoard.printBoard();
            }
        }
        if(gameBoard.whoWon() == player1.getSymbol()){
            gameBoard.printBoard();
            System.out.println(player1.getName() + " Wins!!");
        }
        else if(twoPlayer){
            System.out.println(player2.getName() + " Wins!!");
        }
        else{
            System.out.println(bot.getName() + " Wins!!");
        }
    }
}