import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;

public class Yahtzee extends JFrame {

    // Components for the GUI
    private Dice[] dice;  
    private JPanel dicePanel;
    private JPanel buttonPanel;
    private JPanel scorecardPanel;
    private JLabel statusLabel;

    private JButton[] diceButtons;
    private Game game;
    private JButton newGameButton;

    private ScoreCard scoreCard;
    private HashMap<String, JButton> scoreButtons; 

    public Yahtzee() {
        
        setTitle("Yahtzee Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(255, 255, 204));

        game = new Game(2, this);
        scoreCard = new ScoreCard(this);
        scoreButtons = new HashMap<>(); 

        // Initialize panels
        initializeDicePanel();
        initializeButtonPanel();
        initializeScorecardPanel();
        initializeStatusLabel();

        // Add panels
        add(dicePanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        add(scorecardPanel, BorderLayout.EAST);
        add(statusLabel, BorderLayout.NORTH);

        // Make the window visible
        setVisible(true);
    }

    private void initializeDicePanel() {
        dicePanel = new JPanel();
        dicePanel.setLayout(new BoxLayout(dicePanel, BoxLayout.Y_AXIS)); 
        dicePanel.setBorder(BorderFactory.createTitledBorder("Dice"));
        dicePanel.setBackground(new Color(255, 255, 204));

        JPanel diceButtonPanel = new JPanel(); // Separate panel for dice
        diceButtonPanel.setLayout(new FlowLayout());
        diceButtonPanel.setBackground(new Color(255, 255, 204));

        
        diceButtons = new JButton[5];
        dice = new Dice[5]; 
        for (int i = 0; i < 5; i++) {
            dice[i] = new Dice();
            diceButtons[i] = new JButton("0"); 
            diceButtons[i].setFont(new Font("Arial", Font.BOLD, 18));
            diceButtons[i].setHorizontalAlignment(SwingConstants.CENTER);
            diceButtons[i].setBorder(BorderFactory.createLineBorder(Color.BLACK));
            diceButtons[i].setPreferredSize(new Dimension(100, 100));
            diceButtons[i].setBackground(getColorFromName(game.getCurrentPlayer().getDiceColor()));
            diceButtons[i].setOpaque(true);
           
            repaint();
            revalidate();

            final int index = i;
            diceButtons[i].addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    game.toggleHold(index,  diceButtons[index]); 

                    diceButtons[index].revalidate();
                  diceButtons[index].repaint();
                }

            });

        
            diceButtonPanel.add(diceButtons[i]);
        }

        dicePanel.add(diceButtonPanel);

            newGameButton = new JButton("New Game");
            newGameButton.setFont(new Font("Arial", Font.BOLD, 28));
            newGameButton.setBackground(Color.GREEN);
            newGameButton.setForeground(Color.BLACK);
            newGameButton.setOpaque(true);
            newGameButton.setPreferredSize(new Dimension(200, 60));
            newGameButton.setVisible(false); // Hide initially
            newGameButton.setBorderPainted(false);
            newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            newGameButton.setAlignmentY(Component.TOP_ALIGNMENT);
            newGameButton.addActionListener(new ActionListener() {
                 @Override
            public void actionPerformed(ActionEvent e) {
                 startNewGame();
                    }
            });
        
            dicePanel.add(newGameButton);

            JLabel imageLabel = new JLabel();
            ImageIcon icon = new ImageIcon("picture.jpeg"); 
            Image scaledImage = icon.getImage().getScaledInstance(450, 250, Image.SCALE_SMOOTH); // Adjust dimensions
            icon = new ImageIcon(scaledImage);
            imageLabel.setIcon(icon);
            
            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT); 
            dicePanel.add(imageLabel);
    }

    private void initializeButtonPanel() {
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Controls"));
        buttonPanel.setBackground(new Color(255, 255, 204));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton endGameButton = new JButton("End Game");
        JButton rollButton = new JButton("Roll Dice");
        JButton rulesButton = new JButton("Rules"); 

        // Add action listeners for buttons
        rollButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.rollDice();
                updateDiceDisplay();
            }
        });

        endGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                    Yahtzee.this,
                    "Are you sure you want to end the game early?",
                    "Confirm End Game",
                    JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    endGameEarly();
                }
            }
        });

        rulesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRules(); 
            }
        });
    

        buttonPanel.add(rollButton);
        buttonPanel.add(endGameButton);
        buttonPanel.add(rulesButton); 
    }

    private void initializeScorecardPanel() {
        scorecardPanel = new JPanel();
        scorecardPanel.setLayout(new GridLayout(15, 2));
        scorecardPanel.setBackground(new Color(255, 255, 204)); 

        updateScorecardDisplay(); 
    }

        private void updateScorecardDisplay() {
        scorecardPanel.setBorder(BorderFactory.createTitledBorder(game.getCurrentPlayer().getName() +" Scorecard"));
          scorecardPanel.removeAll(); 

            String[] categories = {
                "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", 
                "Three of a Kind", "Four of a Kind", "Full House", 
                "Small Straight", "Large Straight", "Yahtzee", "Chance", "Extra Yahtzee Bonus"
            };

            ScoreCard currentScoreCard = game.getCurrentPlayer().getScoreCard();
            
        for (String category : categories) {
            JLabel categoryLabel = new JLabel(category);
            categoryLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            categoryLabel.setForeground(Color.RED); 
            categoryLabel.setHorizontalAlignment(SwingConstants.LEFT);
            scorecardPanel.add(categoryLabel);
    
            JButton scoreButton = new JButton("Select");
            scoreButton.setForeground(Color.RED);
            scoreButton.setBackground(new Color(255, 240, 200));
            

            if (currentScoreCard.isCategoryScored(category)) {
                scoreButton.setText(String.valueOf(currentScoreCard.getScore(category))); // Display the score
                scoreButton.setEnabled(false); // Disable button if already scored
            } else {
                scoreButton.setText("Select"); 
            }

            scorecardPanel.add(scoreButton);

            scoreButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (currentScoreCard.isCategoryScored(category)) {
                        JOptionPane.showMessageDialog(
                            Yahtzee.this,
                            "Category " + category + " is already scored!",
                            "Invalid Action",
                            JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                    int score = 0;
                    int[] diceValues = game.getDiceValues();
                    score = currentScoreCard.calculateScore(category, diceValues);
                    
                    currentScoreCard.setScore(category, score);
                    scoreButton.setText(String.valueOf(score));

                    for (int i = 0; i < diceButtons.length; i++) {
                        diceButtons[i].setBackground(Color.WHITE); 
                    }
                    
                    game.nextTurn();

                    updateStatusLabel(); 
                    updateScorecardDisplay(); 
                    updateDiceButtons();

                    if (areAllCategoriesScored()) {
                        calculateAndDisplayWinner();
                    }
                }
            });
        }
        scorecardPanel.revalidate();
        scorecardPanel.repaint();
    }

    private boolean areAllCategoriesScored() {
        ScoreCard player1ScoreCard = game.getCurrentPlayer().getScoreCard();
        ScoreCard player2ScoreCard = game.getOtherPlayer().getScoreCard();
    
        String[] categories = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", 
            "Three of a Kind", "Four of a Kind", "Full House", 
            "Small Straight", "Large Straight", "Yahtzee", "Chance"
        };
        for (String category : categories) {
            if (!player1ScoreCard.isCategoryScored(category) || !player2ScoreCard.isCategoryScored(category)) {
                return false;
            }
        }
        return true; // All categories are filled
    }
    
    private void calculateAndDisplayWinner() {
        // Calculate total score for both players
        int player1Score = calculateTotalScore(game.getCurrentPlayer().getScoreCard());
        int player2Score = calculateTotalScore(game.getOtherPlayer().getScoreCard());
    
        String winnerMessage;
        if (player1Score > player2Score) {
            winnerMessage = game.getCurrentPlayer().getName() + " wins with a score of " + player1Score;
        } else if (player2Score > player1Score) {
            winnerMessage = game.getOtherPlayer().getName() + " wins with a score of " + player2Score;
        } else if (player2Score == player1Score){
            winnerMessage = "It's a tie with both players scoring " + player1Score;
        }
        else 
        winnerMessage ="oops";
    
        WinnerCely();

        JOptionPane.showMessageDialog(this, winnerMessage, "Game Over", JOptionPane.INFORMATION_MESSAGE);


        for (JButton button : diceButtons) {
            button.setEnabled(false);
        }
        scorecardPanel.setEnabled(false);

        newGameButton.setVisible(true);
        newGameButton.revalidate();
        newGameButton.repaint();
    
    }

    private int calculateUpperSectionScore(ScoreCard scoreCard) {
        
        int upperSectionScore = 0;
        for (String category : new String[]{"Ones", "Twos", "Threes", "Fours", "Fives", "Sixes"}) {
            Integer score = scoreCard.getScore(category);
            if (score != null) {
                upperSectionScore += score;
            }
        }
        return upperSectionScore;
    }
    
    private int calculateTotalScore(ScoreCard scoreCard) {
        int totalScore = 0;
        String[] categories = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", 
            "Three of a Kind", "Four of a Kind", "Full House", 
            "Small Straight", "Large Straight", "Yahtzee", "Chance", "Extra Yahtzee Bonus"
        };
    
        for (String category : categories) {
            if (scoreCard.isCategoryScored(category)) {
                totalScore += scoreCard.getScore(category);
            }
        }

        if (calculateUpperSectionScore(game.getCurrentPlayer().getScoreCard()) > 62) {
            totalScore += 35; // Upper section bonus
        }
    
        return totalScore;
    }
    
        
    private void initializeStatusLabel() {
        statusLabel = new JLabel("Welcome to Yahtzee! It is " + game.getCurrentPlayer().getName() + "'s turn!");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 25));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        statusLabel.setForeground(Color.RED); 
    }

    public void updateDiceDisplay() {
        int[] diceValues = game.getDiceValues();
        for (int i = 0; i < diceButtons.length; i++) {
            diceButtons[i].setText(String.valueOf(diceValues[i]));
        }
    }

    public void updateDiceButtons() {
        for (int i = 0; i < diceButtons.length; i++) {
            dice[i].reset();
            diceButtons[i].setText(String.valueOf(dice[i].getValue()));
            diceButtons[i].setBackground(getColorFromName(game.getCurrentPlayer().getDiceColor())); 

        }
    }

    private void updateStatusLabel() {
        statusLabel.setText("Current Player: " + game.getCurrentPlayer().getName());
    }

    private void endGameEarly() {
        // Get the scores for both players
        int player1Score = calculateTotalScore(game.getCurrentPlayer().getScoreCard());
        int player2Score = calculateTotalScore(game.getOtherPlayer().getScoreCard());
    
        String winnerMessage;
        if (player1Score > player2Score) {
            winnerMessage = game.getCurrentPlayer().getName() + " wins with a score of " + player1Score;
        } else if (player2Score > player1Score) {
            winnerMessage = game.getOtherPlayer().getName() + " wins with a score of " + player2Score;
        } else if (player2Score == player1Score){
            winnerMessage = "It's a tie with both players scoring " + player1Score;
        }
        else 
        winnerMessage ="oops";
    
        WinnerCely();

        JOptionPane.showMessageDialog(this, winnerMessage, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    
        buttonPanel.setEnabled(false);
         for (JButton button : diceButtons) {
        button.setEnabled(false);
             }
            scorecardPanel.setEnabled(false);
            newGameButton.setVisible(true);
            newGameButton.revalidate();
            newGameButton.repaint();
            
}
       

private void startNewGame() {
    // Reset game state
    game.reset(); 
    game.askPlayerNames();
    game.askColor();

    // Reset UI components
    for (JButton button : diceButtons) {
        button.setEnabled(true);
        button.setBackground(Color.WHITE);
    }
    scorecardPanel.setEnabled(true);
    updateScorecardDisplay();
    updateDiceButtons();
    updateStatusLabel();

    
    newGameButton.setVisible(false);

    JOptionPane.showMessageDialog(this, "New game started!", "New Game", JOptionPane.INFORMATION_MESSAGE);
}

private void showRules() {
    String rules = "Gameplay:\n" +
                       "1. Players: 2 players\n" +
                       "2. Dice: 5 standard 6-sided dice.\n" +
                       "3. Scoring: In each round, the player must choose one scoring category and score points based on the dice they roll. A player may only score in each category once per game.\n" +
                       "Categories on the Scorecard:\n" +
                       "1. Upper Section (categories based on the value of the dice)\n" +
                       "   * Ones: Sum of dice showing 1.\n" +
                       "   * Twos: Sum of dice showing 2.\n" +
                       "   * Threes: Sum of dice showing 3.\n" +
                       "   * Fours: Sum of dice showing 4.\n" +
                       "   * Fives: Sum of dice showing 5.\n" +
                       "   * Sixes: Sum of dice showing 6.\n" +
                       "2. Lower Section (combinations and patterns)\n" +
                       "   * Three of a Kind: Sum of all dice if three dice are the same.\n" +
                       "   * Four of a Kind: Sum of all dice if four dice are the same.\n" +
                       "   * Full House: 25 points if the dice show a combination of three of one number and two of another (e.g., 3, 3, 5, 5, 5).\n" +
                       "   * Small Straight: 30 points for a sequence of four consecutive numbers (e.g., 1, 2, 3, 4 or 2, 3, 4, 5).\n" +
                       "   * Large Straight: 40 points for a sequence of five consecutive numbers (e.g., 1, 2, 3, 4, 5 or 2, 3, 4, 5, 6).\n" +
                       "   * Yahtzee: 50 points for five of the same number.\n" +
                       "   * Chance: Sum of all dice, no specific combination required.\n" +
                       "   * Yahtzee Bonus: Additional 100 points for each subsequent Yahtzee after the first one, if Yahtzee is already scored.\n" +
                       "Scoring Rules:\n" +
                       "1. Upper Section: In the upper section, players score points by summing the values of the dice that match a specific number. For example, for the \"Ones\" category, a roll of 1, 1, 3, 5, 6 would result in a score of 2 (since there are two ones). If a player achieves a total of 63 or more points in the upper section, they receive a 35-point bonus. This is called the Upper Section Bonus.\n" +
                       "2. Lower Section: The lower section consists of various combinations that players aim for:\n" +
                       "   * Three of a Kind: If a player rolls three or more dice showing the same value, they score the sum of all five dice.\n" +
                       "   * Four of a Kind: If a player rolls four or more dice showing the same value, they score the sum of all five dice.\n" +
                       "   * Full House: This is a combination of three of one number and two of another number. It’s worth 25 points.\n" +
                       "   * Small Straight: A sequence of four consecutive numbers. It’s worth 30 points.\n" +
                       "   * Large Straight: A sequence of five consecutive numbers. It’s worth 40 points.\n" +
                       "   * Yahtzee: Five of the same number. It’s worth 50 points.\n" +
                       "   * Chance: The total of all five dice, regardless of the values.\n" +
                       "3. Yahtzee Bonus: If a player rolls a Yahtzee (five of a kind) after having already scored in the \"Yahtzee\" category, they receive an additional 100 points for each additional Yahtzee. This is called the Yahtzee Bonus.\n" +
                       "Bonus Rules:\n" +
                       "1. Upper Section Bonus: If the total score in the upper section (the sum of scores in the \"Ones\" through \"Sixes\" categories) is 63 or more points, the player gets a 35-point bonus added to their score.\n" +
                       "2. Yahtzee Bonus: If the player has already scored in the Yahtzee category, any additional Yahtzees rolled during the game result in a 100-point bonus per additional Yahtzee.\n" +
                       "Winning the Game:\n" +
                       "The game ends after all rounds have been played. The player with the highest total score wins.\n" +
                       "Summary of Scoring and Bonuses:\n" +
                       "* Upper Section: Score based on the value of each die (1-6). If the player scores at least 63 points in this section, they earn a 35-point bonus.\n" +
                       "* Lower Section: Points for various combinations like Full House, Small Straight, Large Straight, Three/Four of a Kind, Yahtzee, and Chance.\n" +
                       "* Yahtzee Bonus: Additional 100 points for each additional Yahtzee scored after the first Yahtzee.";
    
    // Create a JTextArea to display the rules in a scrollable format
    JTextArea textArea = new JTextArea(rules);
    textArea.setWrapStyleWord(true);
    textArea.setLineWrap(true);
    textArea.setCaretPosition(0); 
    textArea.setEditable(false);  
    textArea.setBackground(Color.WHITE);

    // Create a JScrollPane to make the rules scrollable
    JScrollPane scrollPane = new JScrollPane(textArea);
    scrollPane.setPreferredSize(new Dimension(500, 400)); 
    // Display the rules in a JOptionPane
    JOptionPane.showMessageDialog(
        Yahtzee.this, 
        scrollPane,   
        "Yahtzee Rules",
        JOptionPane.INFORMATION_MESSAGE 
    );
}
private void playCelebrationSound() {
    try {
        File soundFile = new File("yay-6326.wav"); 
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);
        clip.start();
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
        System.err.println("Error playing sound: " + e.getMessage());
    }
}

private void playWinnerSound() {
    try {
        File soundFile = new File("new-year-fireworks-sound4-180205.wav");  
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);
        clip.start();
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
        System.err.println("Error playing sound: " + e.getMessage());
    }
}

public void WinnerCely(){
    playWinnerSound();

    FireworkAnimation fireworkAnimation = new FireworkAnimation();
    fireworkAnimation.setBounds(0, 0, getWidth(), getHeight());
    getContentPane().add(fireworkAnimation, 0); 
    getContentPane().revalidate();
    getContentPane().repaint();
    fireworkAnimation.triggerFirework(400,300);

    new Timer(7000, e -> {
        getContentPane().remove(fireworkAnimation);
        getContentPane().revalidate();
        getContentPane().repaint();
    }).start();
    

}

public void celebrateYahtzee() {
    playCelebrationSound();

    ConfettiPanel confettiPanel = new ConfettiPanel();
    confettiPanel.setBounds(0, 0, getWidth(), getHeight()); // Match the size of the main window
    getContentPane().add(confettiPanel, 0); // Add confetti panel to the main content pane
    getContentPane().revalidate();
    getContentPane().repaint();
    confettiPanel.startConfetti();

    // Remove the confetti panel after 5 seconds
    new Timer(5000, e -> {
        getContentPane().remove(confettiPanel);
        getContentPane().revalidate();
        getContentPane().repaint();
    }).start();
    
    statusLabel.setText("🎉 Yahtzee! Congratulations! 🎉");
}

public Color getColorFromName(String colorName) {
    switch (colorName) {
        case "Pink": return Color.PINK;
        case "Blue": return Color.BLUE;
        case "Orange": return Color.orange;
        case "Red": return Color.RED;
        case "Grey": return Color.lightGray;
        case "white": return Color.WHITE;
        default: return Color.WHITE; // Default color
    }
}

        public static void main(String[] args) {
        new Yahtzee();
    }
}
