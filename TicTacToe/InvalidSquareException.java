package TicTacToe;

public class InvalidSquareException extends Exception{
    public InvalidSquareException(String message){
        super(message);
    }
}