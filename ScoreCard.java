import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class ScoreCard {
    private Map<String, Integer> scores;
    private Yahtzee yahtzee;
    private boolean hasScoredYahtzee; 
    private int yahscore; 
    
    public ScoreCard(Yahtzee yahtzee) {
        this.yahtzee = yahtzee;
        scores = new HashMap<>();
    
        String[] categories = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes",
            "Three of a Kind", "Four of a Kind", "Full House",
            "Small Straight", "Large Straight", "Yahtzee", "Chance", "Extra Yahtzee Bonus"
        };

        for (String category : categories) {
            scores.put(category, null); // null indicates the category is unscored
        }

        this.hasScoredYahtzee = false; 
        this.yahscore = 0;
    }

    public void setScore(String category, int score) {
        scores.put(category, score);
    }

    public Integer getScore(String category) {
        return scores.get(category);
    }
    
    public boolean isCategoryScored(String category) {
        return scores.get(category) != null;
    }

    public Map<String, Integer> getScores() {
        return scores;
    }

    public int calculateScore(String category, int[] diceValues) {
        int score = 0;

        switch (category) {
            case "Ones":
                score = calculateSumOfDice(diceValues, 1);
                break;
            case "Twos":
                score = calculateSumOfDice(diceValues, 2);
                break;
            case "Threes":
                score = calculateSumOfDice(diceValues, 3);
                break;
            case "Fours":
                score = calculateSumOfDice(diceValues, 4);
                break;
            case "Fives":
                score = calculateSumOfDice(diceValues, 5);
                break;
            case "Sixes":
                score = calculateSumOfDice(diceValues, 6);
                break;
            case "Three of a Kind":
                score = checkForMultipleOfKind(diceValues, 3);
                break;
            case "Four of a Kind":
                score = checkForMultipleOfKind(diceValues, 4);
                break;
            case "Full House":
                score = checkFullHouse(diceValues);
                break;
            case "Small Straight":
                score = checkSmallStraight(diceValues);
                break;
            case "Large Straight":
                score = checkLargeStraight(diceValues);
                break;
            case "Yahtzee":
                score = checkYahtzee(diceValues);
                break;
            case "Chance":
                score = calculateChance(diceValues);
                break;
            case "Extra Yahtzee Bonus":
                score = applyExtraYahtzeeBonus(diceValues);
            break;
        }

        return score;
    }

 private int calculateSumOfDice(int[] diceValues, int valueToSum) {
        int sum = 0;
        for (int die : diceValues) {
            if (die == valueToSum) {
                sum += die;
            }
        }
        return sum;
    }

    public int applyExtraYahtzeeBonus(int[] diceValues) {

        if (!hasScoredYahtzee || yahscore == 0) {
            return 0; 
        }

        boolean isYahtzee = true;
        int firstDie = diceValues[0]; 
        
        for (int i = 1; i < diceValues.length; i++) {
            if (diceValues[i] != firstDie) {
                isYahtzee = false; 
                break;
            }
        }
        
        if (isYahtzee) {
            yahtzee.celebrateYahtzee(); 
            return 100;
        }

        return 0;
    }

    private int checkForMultipleOfKind(int[] diceValues, int num) {
        int[] counts = new int[6];
        for (int die : diceValues) {
            counts[die - 1]++;
        }

        for (int count : counts) {
            if (count >= num) {
                int sum = 0;
                for (int die : diceValues) {
                    sum += die;
                }
                return sum;
            }
        }
        return 0;
    }

    private int checkFullHouse(int[] diceValues) {
        int[] counts = new int[6];
        for (int die : diceValues) {
            counts[die - 1]++;
        }
    
        boolean hasThree = false;
        boolean hasTwo = false;
    
        for (int count : counts) {
            if (count == 3) hasThree = true;
            if (count == 2) hasTwo = true;
        }
    
        return (hasThree && hasTwo) ? 25 : 0; // Full House is worth 25 points
    }

    private int checkSmallStraight(int[] diceValues) {
    Arrays.sort(diceValues);

    if ((containsSequence(diceValues, 1, 2, 3, 4)) ||
        (containsSequence(diceValues, 2, 3, 4, 5)) ||
        (containsSequence(diceValues, 3, 4, 5, 6))) {
        return 30;
    }
    return 0;
}

private boolean containsSequence(int[] diceValues, int... sequence) {
    for (int i = 0; i < sequence.length; i++) {
        if (!contains(diceValues, sequence[i])) {
            return false;
        }
    }
    return true;
}

private boolean contains(int[] diceValues, int value) {
    for (int die : diceValues) {
        if (die == value) {
            return true;
        }
    }
    return false;
}

private int checkLargeStraight(int[] diceValues) {
    Arrays.sort(diceValues);

    if ((containsSequence(diceValues, 1, 2, 3, 4, 5)) ||
        (containsSequence(diceValues, 2, 3, 4, 5, 6))) {
        return 40; // Large Straight is worth 40 points
    }
    return 0;
}


private int checkYahtzee(int[] diceValues) {
    int firstDie = diceValues[0];
    for (int die : diceValues) {
        if (die != firstDie) {
            return 0; 
        }
    }
    // Celebration of Yahtzee
    if (yahtzee != null) {
        yahtzee.celebrateYahtzee();
        hasScoredYahtzee = true;
        yahscore = 50; // Yahtzee score is 50
    }

    return yahscore;
}

private int calculateChance(int[] diceValues) {
    int sum = 0;
    for (int die : diceValues) {
        sum += die;
    }
    return sum; // Chance is simply the sum of all dice
}

public void reset() {
    for (String category : scores.keySet()) {
        scores.put(category, null); 
    }
    this.hasScoredYahtzee = false; 

}

}

