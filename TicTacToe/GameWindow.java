package TicTacToe;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.control.Button;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public class GameWindow extends Application{

    private boolean twoPlayer = false;
    private Board gameBoard = new Board();
    private Player player1 = new Player("Player 1", 'O');
    private Player player2 = new Player("Player 2", 'X');
    private Bot AI = new Bot(this.gameBoard, 'X');
    private boolean player1sTurn = true;

    @Override
    public void start(Stage stage){
        /*
         * WHAT WE NEED:
         * A tic tac toe grid in the middle of the stage, only shows once one or two player has been selected
         * Inside the grid are 90x90 buttons. Once these buttons are selected by a player, they are replaced by a shape, red X or blue O
         * At the Top of the grid is a coloured setance saying whos turn it is
         * At the bottom is a button to reset the game
         * gameScene will only be set active once single player or two player is selected.
         */
        Pane root = new Pane();
        Pane startPane = new Pane();
        Pane gamePane = new Pane();
        gamePane.setVisible(false);
        Pane gameGrid = new Pane();
        Pane buttonGrid = new Pane();
        Pane XOGrid = new Pane();

        Label selectMode = new Label("Select your preferred Game Mode:");
        selectMode.setFont(new Font("Verdana", 20));
        selectMode.setLayoutX(180);
        selectMode.setLayoutY(250);

        Button onePlayerButton = new Button("One Player");
        onePlayerButton.setStyle(
            "-fx-background-color: #0000FF; " +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;"
        );
        onePlayerButton.setLayoutX(200);
        onePlayerButton.setLayoutY(300);
        onePlayerButton.setOnAction(e -> {
            this.twoPlayer = false;
            startPane.setVisible(false);
            gamePane.setVisible(true);
        });
        onePlayerButton.setOnMouseEntered(e -> {
            onePlayerButton.setStyle("-fx-background-color: #0000AA;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;");
        });
        onePlayerButton.setOnMouseExited(e -> {
            onePlayerButton.setStyle("-fx-background-color: #0000FF;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;");
        });

        Button twoPlayerButton = new Button("Two Player");
        twoPlayerButton.setStyle(
            "-fx-background-color: #FF0000; " +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;"
        );
        twoPlayerButton.setLayoutX(400);
        twoPlayerButton.setLayoutY(300);
        twoPlayerButton.setOnAction(e -> {
            this.twoPlayer = true;
            startPane.setVisible(false);
            gamePane.setVisible(true);
        });
        twoPlayerButton.setOnMouseEntered(e -> {
            twoPlayerButton.setStyle("-fx-background-color: #AA0000;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;");
        });
        twoPlayerButton.setOnMouseExited(e -> {
            twoPlayerButton.setStyle(
            "-fx-background-color: #FF0000; " +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;"
        );});

        Label whosTurn = new Label();
        this.updateTurnText(whosTurn);
        whosTurn.setLayoutX(100);
        whosTurn.setLayoutY(50);

        Rectangle column1 = new Rectangle(295, 100, 10, 300);
        column1.setFill(Color.BLACK);
        Rectangle column2 = new Rectangle(395, 100, 10, 300);
        column2.setFill(Color.BLACK);
        Rectangle row1 = new Rectangle(200, 195, 300, 10);
        row1.setFill(Color.BLACK);
        Rectangle row2 = new Rectangle(200, 295, 300, 10);
        row2.setFill(Color.BLACK);

        //Need to generate a whole grid of Blue Os and Red Xs
        Pane[][] Os = new Pane[3][3];
        Pane[][] Xs = new Pane[3][3];
        for(int row = 0; row < 3; row++){
            for(int column = 0; column < 3; column++){
                Circle outer = new Circle(250+(column*100), 150+(row*100), 40, Color.BLUE);
                Circle inner = new Circle(250+(column*100), 150+(row*100), 30, Color.WHITE);
                Pane O = new Pane();
                O.getChildren().addAll(outer, inner);
                XOGrid.getChildren().add(O);
                Os[row][column] = O;
                Os[row][column].setVisible(false);
                Line firstLine = new Line(220+(column*100), 120+(row*100), 280+(column*100), 180+(row*100));
                Line secondLine = new Line(220+(column*100), 180+(row*100), 280+(column*100), 120+(row*100));
                firstLine.setStrokeWidth(10);
                secondLine.setStrokeWidth(10);
                firstLine.setStroke(Color.RED);
                secondLine.setStroke(Color.RED);
                Pane X = new Pane();
                X.getChildren().addAll(firstLine, secondLine);
                XOGrid.getChildren().add(X);
                Xs[row][column] = X;
                Xs[row][column].setVisible(false);
            }
        }

        Button[][] squares = new Button[3][3];
        for(int row = 0; row < 3; row++){
            for(int column = 0; column < 3; column++){
                Button square = new Button();
                square.setPrefSize(100, 100);
                square.setOpacity(0);
                square.setLayoutX(200 + (column * 100));
                square.setLayoutY(100 + (row * 100));
                squares[row][column] = square;
                square.setOnAction(e -> {
                    double selectedRow = ((square.getLayoutY() - 100) / 100);
                    double selectedColumn = ((square.getLayoutX() - 200) / 100);
                    if(!this.twoPlayer){
                        //One Player Logic
                        boolean validPick = false;
                        if(this.player1sTurn){
                            validPick = gameBoard.populateBoard((int) selectedRow, (int) selectedColumn, this.player1);
                            if(validPick){
                                Os[(int) selectedRow][(int) selectedColumn].setVisible(true);
                                if(this.gameBoard.checkWin()){
                                    //Hide button grid and Display a label saying who won
                                    buttonGrid.setVisible(false);
                                    this.updateTurnText(whosTurn);
                                }
                                else if(this.gameBoard.checkBoardFull()){
                                    this.gameBoard.refreshBoard();
                                    for(int i = 0; i < 3; i++){
                                        for(int j = 0; j < 3; j++){
                                            Xs[i][j].setVisible(false);
                                            Os[i][j].setVisible(false);
                                        }
                                    }
                                }
                                this.player1sTurn = false;
                                if(!this.gameBoard.checkWin()){
                                    String move = this.AI.optimalMove();
                                    //Say AI is thinking
                                    Timeline timeline = new Timeline();
                                    for(int i = 0; i < 4; i++){
                                        final int dots = i;
                                        timeline.getKeyFrames().add(
                                            new KeyFrame(Duration.millis(i*400), event -> {
                                                whosTurn.setText("AI is thinking" + ".".repeat(dots % 4));
                                                whosTurn.setStyle(
                                                    "-fx-font-family: Verdana;" +
                                                    "-fx-font-size: 20px;" +
                                                    "-fx-text-fill: #FF0000;" +
                                                    "-fx-font-weight: bold;"
                                                );
                                            })
                                        );
                                    }
                                    timeline.play();
                                    PauseTransition pause = new PauseTransition(Duration.millis(1600));
                                    pause.setOnFinished(event -> {
                                        timeline.stop();
                                        this.player1sTurn = true;
                                        this.updateTurnText(whosTurn);
                                        this.gameBoard.populateBoard(move.charAt(0) - '0', move.charAt(3) - '0', this.AI);
                                        Xs[move.charAt(0) - '0'][move.charAt(3) - '0'].setVisible(true);
                                        if(this.gameBoard.checkWin()){
                                            //Hide button grid and Display a label saying who won
                                            buttonGrid.setVisible(false);
                                            this.updateTurnText(whosTurn);
                                        }
                                        else if(this.gameBoard.checkBoardFull()){
                                            this.gameBoard.refreshBoard();
                                            for(int i = 0; i < 3; i++){
                                                for(int j = 0; j < 3; j++){
                                                    Xs[i][j].setVisible(false);
                                                    Os[i][j].setVisible(false);
                                                }
                                            }
                                        }
                                    });
                                    pause.play();
                                    validPick = true;
                                }
                            }
                        }
                        //If successful
                        if(validPick){
                            this.updateTurnText(whosTurn);
                        }
                    }
                    else{
                        //If two player:
                        boolean validPick = false;
                        if(this.player1sTurn){
                            validPick = gameBoard.populateBoard((int) selectedRow, (int) selectedColumn, this.player1);
                            if(validPick){
                                Os[(int) selectedRow][(int) selectedColumn].setVisible(true);
                                this.player1sTurn = false;
                                this.updateTurnText(whosTurn);
                            }
                        }
                        else{
                            validPick = gameBoard.populateBoard((int) selectedRow, (int) selectedColumn, this.player2);
                            if(validPick){
                                Xs[(int) selectedRow][(int) selectedColumn].setVisible(true);
                                this.player1sTurn = true;
                                this.updateTurnText(whosTurn);
                            }
                        }
                        if(this.gameBoard.checkWin()){
                            //Hide button grid and Display a label saying who won
                            buttonGrid.setVisible(false);
                            this.updateTurnText(whosTurn);
                        }
                        else if(this.gameBoard.checkBoardFull()){
                            this.gameBoard.refreshBoard();
                            for(int i = 0; i < 3; i++){
                                for(int j = 0; j < 3; j++){
                                    Xs[i][j].setVisible(false);
                                    Os[i][j].setVisible(false);
                                }
                            }
                        }
                    }
                });
                buttonGrid.getChildren().add(square);
            }
        }

        //New game button
        Button newGame = new Button("New Game");
        newGame.setPrefSize(150, 30);
        newGame.setMinWidth(150);
        newGame.setMinHeight(30);
        newGame.setStyle("-fx-background-color: #0000FF;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;");
        newGame.setLayoutX(150);
        newGame.setLayoutY(500);
        newGame.setOnMouseEntered(e -> {
            newGame.setStyle("-fx-background-color: #0000AA;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;" +
            "-fx-border-width: 0;");
        });
        newGame.setOnMouseExited(e -> {
            newGame.setStyle("-fx-background-color: #0000FF;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;");
        });
        newGame.setOnAction(e-> {
            //Clear board phisically and visually. Set player 1s turn
            buttonGrid.setVisible(false);
            this.gameBoard.refreshBoard();
            for(int i = 0; i < 3; i++){
                for(int j = 0; j < 3; j++){
                    Xs[i][j].setVisible(false);
                    Os[i][j].setVisible(false);
                }
            }
            this.player1sTurn = true;
            this.updateTurnText(whosTurn);
            //Clear again to ensure it really was reset
            PauseTransition pause = new PauseTransition(Duration.millis(1600));
            pause.setOnFinished(event -> {
                this.gameBoard.refreshBoard();
                for(int i = 0; i < 3; i++){
                    for(int j = 0; j < 3; j++){
                        Xs[i][j].setVisible(false);
                        Os[i][j].setVisible(false);
                    }
                }
                this.player1sTurn = true;
                this.updateTurnText(whosTurn);
            });
            pause.play();
            buttonGrid.setVisible(true);
        });

        //Main Menu button
        Button mainMenu = new Button("Main Menu");
        mainMenu.setPrefSize(150, 30);
        mainMenu.setMinWidth(150);
        mainMenu.setMinHeight(30);
        mainMenu.setStyle("-fx-background-color: #FF0000;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;" +
            "-fx-border-width: 0;");
        mainMenu.setLayoutX(400);
        mainMenu.setLayoutY(500);
        mainMenu.setOnMouseEntered(e -> {
            mainMenu.setStyle("-fx-background-color: #AA0000;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;" +
            "-fx-border-width: 0;");
        });
        mainMenu.setOnMouseExited(e -> {
            mainMenu.setStyle("-fx-background-color: #FF0000;"  +
            "-fx-text-fill: WHITE; " +
            "-fx-font-family: Verdana;" +
            "-fx-font-size: 16px;" +
            "-fx-border-width: 0;");
        });
        mainMenu.setOnAction(e -> {
            //Re initialise the game
            buttonGrid.setVisible(true);
            PauseTransition pause = new PauseTransition(Duration.millis(1600));
            pause.setOnFinished(event -> {
                this.gameBoard.refreshBoard();
                for(int i = 0; i < 3; i++){
                    for(int j = 0; j < 3; j++){
                        Xs[i][j].setVisible(false);
                        Os[i][j].setVisible(false);
                    }
                }
                this.player1sTurn = true;
                this.updateTurnText(whosTurn);
            });
            pause.play();
            gamePane.setVisible(false);
            startPane.setVisible(true);
        });

        //Add all pane shi
        startPane.getChildren().addAll(selectMode,
                                        onePlayerButton,
                                        twoPlayerButton);

        gameGrid.getChildren().addAll(column1,
                                        column2,
                                        row1,
                                        row2);

        gamePane.getChildren().addAll(gameGrid,
                                        XOGrid,
                                        buttonGrid,
                                        whosTurn,
                                        newGame,
                                        mainMenu);

        root.getChildren().addAll(startPane,
                                    gamePane);

        Scene startScene = new Scene(root, 700, 700);
        stage.setScene(startScene);
        stage.setTitle("Tic tac toe");
        stage.show();
    }

    public void updateTurnText(Label whosTurn){
        if(this.gameBoard.checkWin()){
            if(this.gameBoard.whoWon() == 'O'){
                whosTurn.setText("Player 1 Wins!!!");
                whosTurn.setStyle(
                    "-fx-font-family: Verdana;" +
                    "-fx-font-size: 20px;" +
                    "-fx-text-fill: #0000FF; " +
                    "-fx-font-weight: bold;"
                );
            }
            else{
                whosTurn.setText("Player 2 Wins!!!");
                whosTurn.setStyle(
                    "-fx-font-family: Verdana;" +
                    "-fx-font-size: 20px;" +
                    "-fx-text-fill: #FF0000; " +
                    "-fx-font-weight: bold;"
                );
            }
        }
        else if(player1sTurn){
            whosTurn.setText("Player 1's turn:");
            whosTurn.setStyle(
                "-fx-font-family: Verdana;" +
                "-fx-font-size: 20px;" +
                "-fx-text-fill: #0000FF; " +
                "-fx-font-weight: bold;"
            );
        }
        else{
            whosTurn.setText("Player 2's turn:");
            whosTurn.setStyle(
                "-fx-font-family: Verdana;" +
                "-fx-font-size: 20px;" +
                "-fx-text-fill: #FF0000;" +
                "-fx-font-weight: bold;"
            );
        }
    }

    public static void main(String[] args){
        launch(args);
    }
}