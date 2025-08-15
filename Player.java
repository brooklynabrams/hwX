public class Player {
    private String name;
    private ScoreCard scoreCard;
    private Dice[] dice;
    private boolean hasScoredYahtzee;
    private String selectedColor;

    public Player(String name, Yahtzee yahtzee) {
        this.name = name;
        this.scoreCard = new ScoreCard(yahtzee);// Initialize with a new ScoreCard
        this.dice = new Dice[5];  // A player has 5 dice
        this.hasScoredYahtzee = false;
        for (int i = 0; i < dice.length; i++) {
            dice[i] = new Dice();  // Initialize each die
        }
       
    }

    public String getName() {
        return name;
    }

    public ScoreCard getScoreCard() {
        return scoreCard;
    }

    public void setName(String name) {
        this.name = name;
    }
    public boolean hasScoredYahtzee() {
        return hasScoredYahtzee;
    }

    public void setHasScoredYahtzee(boolean hasScoredYahtzee) {
        this.hasScoredYahtzee = hasScoredYahtzee;
    }
    public String getDiceColor(){
        return selectedColor;
    }

    public Dice[] getDice() {
        return dice;  // This returns the dice array of the player
    }

    void setDiceColor(String selectedColor) {
        this.selectedColor = selectedColor;
        }
}