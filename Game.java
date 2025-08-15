import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.*;
import java.awt.Color;

public class Game {
    private ArrayList<Player> players;
    private Dice[] dice;
    private int currentPlayerIndex;
    private int currentRolls;
    private Yahtzee yahtzee;

    public Game(int numPlayers, Yahtzee yahtzee) {
        players = new ArrayList<>();
        for (int i = 1; i <= numPlayers; i++) {
            players.add(new Player("Player " + i, yahtzee));
        }
        dice = new Dice[5];
        for (int i = 0; i < 5; i++) {
            dice[i] = new Dice();
        }
        currentPlayerIndex = 0;
        currentRolls =0;
        askPlayerNames();
        askColor();
    }

    
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }
     
     
    public Player getOtherPlayer(){
        // If the current player is player1, return player2, otherwise return player1
       return players.get((currentPlayerIndex + 1) % players.size());
}
    
    public void rollDice() {
        if(currentRolls < 3){
        for (Dice die : dice) {
            die.roll();
        }
        currentRolls++;
    }
    else {
        JOptionPane.showMessageDialog(null, "You have reached the maximum number of rolls. Please select a category.");

    }
}

    public void resetRolls() {
        currentRolls = 0;  // Reset roll count for the next player
    }

    public void askPlayerNames() {
        for (int i = 0; i < players.size(); i++) {
            String name = JOptionPane.showInputDialog(
                null,
                "Enter name for Player " + (i + 1) + ":",
                "Player Name Input",
                JOptionPane.PLAIN_MESSAGE
            );
            if (name != null && !name.trim().isEmpty()) {
                players.get(i).setName(name.trim());
            } else {
                players.get(i).setName("Player " + (i + 1)); // Default name if input is empty
            }
        }
    }

    public void askColor() {
        String[] colors = {"Pink", "Blue", "Orange", "Red", "Grey", "White"};

        for (Player player : players) {
            String selectedColor = (String) JOptionPane.showInputDialog(
                null,
                "Select a dice color for " + player.getName() + ":",
                "Dice Color Selection",
                JOptionPane.PLAIN_MESSAGE,
                null,
                colors, // Options
                colors[0] // Default
            );
    
            if (selectedColor == null || selectedColor.isEmpty()) {
                selectedColor = "White"; // Default color
            }
            player.setDiceColor(selectedColor); 
        }
    }


    public int[] getDiceValues() {
        int[] values = new int[dice.length];
        for (int i = 0; i < dice.length; i++) {
            values[i] = dice[i].getValue();
        }
        return values;
    }

        public void nextTurn() {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            resetRolls();
            
            // Reset all dice when switching players
            for (Dice die : dice) {
                die.reset();  // Reset each die
            }

        }

    public void holdDice(int dieIndex) {
        dice[dieIndex].hold();
    }

    public int getCurrentRolls() {
        return currentRolls;
    }

    public void toggleHold(int index, JButton button) {
    Dice currentDice = dice[index];
    currentDice.setHeld(!currentDice.isHeld()); // Toggle the held status
    
    if (currentDice.isHeld()) {
        button.setBackground(Color.GREEN);
    }
    else 
        button.setBackground(Color.white);
    
}

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    
    public Dice[] getDice() {
        return dice;
    }

    public void setDice(Dice[] dice) {
        this.dice = dice;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public void setCurrentRolls(int currentRolls) {
        this.currentRolls = currentRolls;
    }

    public void reset() {
       
        getCurrentPlayer().getScoreCard().reset();
        getOtherPlayer().getScoreCard().reset();
    

         for (Dice d : dice) { 
                d.reset();       
        }
         currentPlayerIndex = 0;

         currentRolls = 0;

    }
    public int applyExtraYahtzeeBonus(int[] diceValues) {
        Player currentPlayer = getCurrentPlayer(); // Get the current player
        
        // If the player has already scored a Yahtzee, return 0
        if (currentPlayer.hasScoredYahtzee()) {
            return 0;
        }
    
        boolean isYahtzee = true;
        int firstDie = diceValues[0]; // Take the first die value to compare against
    
        for (int i = 1; i < diceValues.length; i++) {
            if (diceValues[i] != firstDie) {
                isYahtzee = false;
                break;
            }
        }
    
        if (isYahtzee) {
            // If Yahtzee is scored, set the player's Yahtzee status and award bonus
            currentPlayer.setHasScoredYahtzee(true);
            yahtzee.celebrateYahtzee(); // Trigger the Yahtzee celebration (e.g., fireworks)
        }
    
        // Return the bonus if it's a Yahtzee, otherwise return 0
        return isYahtzee ? 100 : 0;
    }

    }