package org.code.snakeandladder.v2;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

class SnakeAndLadderGame {
    private Board board;
    private Player[] players;
    private int turn;
    private Dice dice;

    public SnakeAndLadderGame() {
        initialize();
    }

    private void initialize() {
        board = new Board();
        dice = new Dice();
        players = new Player[2];
        players[0] = new Player("A", dice);
        players[1] = new Player("B", dice);
        turn = 0;
    }

    public void startGame() {
        boolean gameOver = false;
        while (!gameOver) {
            Player player = getCurrentPlayer();

            playTurn(player);

            if (checkIfPlayerIsWinner(player)) {
                displayWinner(player);
                gameOver = true;
            } else {
                switchTurn();
            }
        }
    }

    private void playTurn(Player player) {
        int diceValue = dice.roll();
        int nextPosition = calculateNextPosition(player, diceValue);

        player.setPosition(nextPosition);
    }

    private void switchTurn() {
        turn = (turn + 1) % players.length;
    }

    private Player getCurrentPlayer() {
        return players[turn];
    }

    private int calculateNextPosition(Player player, int diceValue) {
        int currPosition = player.getPosition();
        if (currPosition + diceValue <= board.getFinalPosition()) {
            currPosition += diceValue;

            // check if any snakes is there
            Integer tailPosition = board.getSnakeOnCurrentPosition(currPosition);
            // check if any ladder is there
            Integer ladderEndPosition = board.getLadderOnCurrentPosition(currPosition);
            if (tailPosition != null) {
                System.out.println("<<<<<<<< Opps !!! we got a snake from " + currPosition + " to " + tailPosition + " >>>>>>>>>");
                currPosition = tailPosition;
            } else if (ladderEndPosition != null) {
                System.out.println("=========Yaeeee !!! we got a ladder from " + currPosition + " to " + ladderEndPosition + " =============");
                currPosition = ladderEndPosition;
            }
            return currPosition;
        } else {
            System.out.println("----Ignoring dice value " + diceValue + "  for the player : " +
                    player.getName() + "as it going beyond final position " + board.getFinalPosition() + " ----");
            return player.getPosition();
        }
    }


    private void displayWinner(Player player) {
        System.out.println("~~~~~~~~~~~~~~~ Huraay !!!!!, The winner of the game is :" + player.getName() + " ~~~~~~~~~~~~~~~~~~~~");
    }

    private boolean checkIfPlayerIsWinner(Player player) {
        return player.getPosition() == board.getFinalPosition();
    }
}

class Board {
    private final int rows;
    private final int cols;
    private final int finalPosition;
    private Map<Integer, Integer> snakes;
    private Map<Integer, Integer> ladders;
    private static final Integer SIZE = 10;

    public Board() {
        this.rows = SIZE;
        this.cols = SIZE;
        finalPosition = rows * cols;
        initialize();
    }

    private void initialize() {
        initializeSnakes();
        initializeLadder();
    }

    private void initializeSnakes() {
        snakes = new HashMap<>();
        snakes.put(18, 5);
        snakes.put(26, 10);
        snakes.put(31, 7);
        snakes.put(54, 35);
        snakes.put(60, 21);
        snakes.put(72, 52);
        snakes.put(75, 1);
        snakes.put(83, 45);
        snakes.put(92, 25);
        snakes.put(99, 63);
    }

    private void initializeLadder() {
        ladders = new HashMap<>();
        ladders.put(6, 27);
        ladders.put(11, 32);
        ladders.put(17, 74);
        ladders.put(20, 37);
        ladders.put(39, 57);
        ladders.put(49, 70);
        ladders.put(56, 77);
        ladders.put(80, 98);
        ladders.put(86, 96);
        ladders.put(89, 94);
    }

    public int getFinalPosition() {
        return finalPosition;
    }

    public Integer getSnakeOnCurrentPosition(int position) {
        return snakes.getOrDefault(position, null);
    }

    public Integer getLadderOnCurrentPosition(int position) {
        return ladders.getOrDefault(position, null);
    }

}

class Player {
    private final String name;
    private int position;

    public Player(String name, final Dice dice) {
        this.name = name;
        this.position = 1;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public void printCurrPosition() {
        System.out.println(name + " is now on cell no : " + position);
    }
}

class Dice {
    private static final Integer MAX_VALUE = 6;
    private Random randomNumber = new Random();

    public int roll() {
        return randomNumber.nextInt(1,MAX_VALUE + 1);
    }
}

public class SnakeAndLadderProblem {
    // Core Entities
    // Game
    // Board
    // Players, Dice, Driver class
    //
    public static void main(String[] args) {
        SnakeAndLadderGame game = new SnakeAndLadderGame();
        game.startGame();
    }


}

