import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;


public class Main {
    private class Card{
        String value;
        String type;

        Card(String value, String type){
            this.value = value;
            this.type = type;
        }

        public String toString(){
            return value + "-" + type;
        }

        public int getValue(){
            if("AJQK".contains(value)){ //A J Q K
                if (value == "A"){
                    return 11;
                }
                return 10;
            }
            return Integer.parseInt(value); //2-10
        }

        public boolean isAce(){
            return value == "A";
        }

        public String getImagePath() {
            return "./cards/" + this + ".png";
        }
    }

    ArrayList<Card> deck;
    Random rand  = new Random(); //shuffle deck
    int balance = 100;
    int betAmount = 0;
    int ready = 0;
    //dealer
    Card hiddenCard;
    ArrayList<Card> dealerHand;
    int dealerSum;
    int dealerAceCount;

    //player
    ArrayList<Card> playerHand;
    int playerSum;
    int playerAceCount;

    //window
    int boardWidth = 600;
    int boardHeight = boardWidth;

    int cardWidth = 110; // ratio 1/1.4
    int cardHeight = 154;

    JFrame frame = new JFrame("Blackjack");
    JPanel gamePanel = new JPanel() {
        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);

            try {
                //draw hidden card
                Image hiddenCardImg = new ImageIcon(getClass().getResource("./cards/BACK.png")).getImage();
                if(!stayButton.isEnabled()){
                    hiddenCardImg = new ImageIcon(getClass().getResource(hiddenCard.getImagePath())).getImage();
                }
                if(ready == 1) {
                    g.drawImage(hiddenCardImg, 20, 20, cardWidth, cardHeight, null);
                }
                //draw dealers hand
                if(ready == 1) {
                    for (int i = 0; i < dealerHand.size(); i++) {
                        Card card = dealerHand.get(i);
                        Image cardImg = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                        g.drawImage(cardImg, cardWidth + 25 + (cardWidth + 5) * i, 20, cardWidth, cardHeight, null);
                    }
                }
                // draw player`s hand
                if(ready == 1) {
                    for (int i = 0; i < playerHand.size(); i++) {
                        Card card = playerHand.get(i);
                        Image cardImg = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                        g.drawImage(cardImg, 20 + (cardWidth + 5) * i, 320, cardWidth, cardHeight, null);
                    }
                }

                g.setFont(new Font("Times New Roman", Font.PLAIN, 20));
                g.setColor(Color.WHITE);
                String dealerAmount = "";
                if(stayButton.isEnabled()){
                    dealerAmount = "Dealer: " + (dealerSum - hiddenCard.getValue());}else {
                    dealerAmount = "Dealer: " + dealerSum;
                }
                String playerAmount = "Player: " + playerSum;

                if(ready == 1) {
                    g.drawString(dealerAmount, 40, 200);
                    g.drawString(playerAmount, 40, 500);
                }

                if(!stayButton.isEnabled() && ready == 1){
                    dealerSum = reduceDealerAce();
                    playerSum = reducePlayerAce();
                    System.out.println("Stay: ");
                    System.out.println(dealerSum);
                    System.out.println(playerSum);
                    String win = "";
                    String message = "";
                    if(playerSum > 21){
                        message = "You lose!";
                        win = "You lost " + betAmount + " credits.";
                        ready = 0;
                    }
                    else if(dealerSum > 21){
                        message = "You win!";
                        win = "You won " + betAmount  * 2 + " credits.";
                        balance += betAmount * 2;
                        buttonPanel.repaint();
                        ready = 0;
                    }
                    else if (dealerSum == playerSum){
                        message = "Tie!";
                        win = "Your credits remain the same.";
                        balance += betAmount;
                        buttonPanel.repaint();
                        ready = 0;
                    }
                    else if (playerSum > dealerSum){
                        message = "You win!";
                        win = "You won " + betAmount  * 2+ " credits.";
                        balance += betAmount * 2;
                        buttonPanel.repaint();
                        ready = 0;
                    }
                    else if (dealerSum > playerSum){
                        message = "You lose!";
                        win = "You lost " + betAmount + " credits.";
                        ready = 0;
                    }

                    g.setFont(new Font("Times New Roman", Font.PLAIN, 30));
                    g.setColor(Color.WHITE);
                    g.drawString(message, 220, 250);
                    g.drawString(win, 220, 300);


                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    JPanel buttonPanel = new JPanel() {
        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            String balanceMessage = "Balance: " + balance;
            String betMessage = "Bet: " + betAmount;
            g.setFont(new Font("Times New Roman", Font.PLAIN, 20));
            g.setColor(Color.BLACK);
            g.drawString(balanceMessage, 25, 25);
            g.drawString(betMessage, 500, 25);
        }
    };
    JButton hitButton = new JButton("Hit");
    JButton stayButton = new JButton("Stay");
    JButton resetButton = new JButton("Reset");
    JButton betButton = new JButton("Bet");
    JTextField balanceField = new JTextField( 6);


    Main(){
        startGame();

        frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        gamePanel.setLayout(new BorderLayout());
        gamePanel.setBackground(new Color(53, 101, 77));
        frame.add(gamePanel);

        hitButton.setFocusable(false);
        buttonPanel.add(hitButton);
        hitButton.setEnabled(false);
        stayButton.setFocusable(false);
        buttonPanel.add(stayButton);
        stayButton.setEnabled(false);
        resetButton.setFocusable(false);
        buttonPanel.add(resetButton);
        resetButton.setEnabled(false);
        buttonPanel.add(balanceField);
        balanceField.setEditable(true);
        balanceField.setBackground(new Color(53, 101, 77));
        balanceField.setFocusable(true);
        betButton.setFocusable(false);
        buttonPanel.add(betButton);

        frame.add(buttonPanel, BorderLayout.SOUTH);

        hitButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                Card card = deck.remove(deck.size()-1);
                playerSum += card.getValue();
                playerAceCount += card.isAce() ? 1 : 0;
                playerHand.add(card);
                if (reducePlayerAce() > 21) {
                    hitButton.setEnabled(false);
                }
                gamePanel.repaint();
            }
        });

        stayButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                hitButton.setEnabled(false);
                stayButton.setEnabled(false);
                resetButton.setEnabled(true);

                while(dealerSum < 17) {
                    Card card = deck.remove(deck.size()-1);
                    dealerSum += card.getValue();
                    dealerAceCount += card.isAce() ? 1 : 0;
                    dealerHand.add(card);
                }
                gamePanel.repaint();
            }
        });

        resetButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                hitButton.setEnabled(false);
                stayButton.setEnabled(false);
                resetButton.setEnabled(false);
                betButton.setEnabled(true);
                // Start a new game
                startGame();

                // Refresh the display
                gamePanel.repaint();

            }
        });

        betButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                hitButton.setEnabled(true);
                stayButton.setEnabled(true);

                try {
                    betAmount = Integer.parseInt(balanceField.getText());
                } catch (NumberFormatException e1) {
                    e1.printStackTrace();
                    betAmount = 0;
                }
                betButton.setEnabled(false);
                balance -= betAmount;
                balanceField.setText("");
                ready = 1;
                gamePanel.repaint();
                buttonPanel.repaint();

            }
        });

        balanceField.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                betAmount = Integer.parseInt(balanceField.getText());
            }
        });

        gamePanel.repaint();
    }

    public void startGame(){
        //deck
        buildDeck();
        shuffleDeck();

        //dealer
        dealerHand = new ArrayList<Card>();
        dealerSum = 0;
        dealerAceCount = 0;

        hiddenCard = deck.remove(deck.size()-1);
        dealerSum += hiddenCard.getValue();
        dealerAceCount += hiddenCard.isAce() ? 1 : 0;

        Card card = deck.remove(deck.size()-1);
        dealerSum += card.getValue();
        dealerAceCount += card.isAce() ? 1 : 0;
        dealerHand.add(card);

        System.out.println("Dealer: ");
        System.out.println(hiddenCard);
        System.out.println(dealerHand);
        System.out.println(dealerSum);
        System.out.println(dealerAceCount);

        //player
        playerHand = new ArrayList<Card>();
        playerSum = 0;
        playerAceCount = 0;
        for(int i = 0;i < 2;i++){
            card = deck.remove(deck.size()-1);
            playerSum += card.getValue();
            playerAceCount += card.isAce() ? 1 : 0;
            playerHand.add(card);
        }

        System.out.println("Player: ");
        System.out.println(playerHand);
        System.out.println(playerSum);
        System.out.println(playerAceCount);
    }

    public void buildDeck(){
        deck = new ArrayList<Card>();
        String[] values = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String[] types = {"C", "D", "H", "S"};

        for(int i = 0; i < types.length; i++){
            for(int j = 0; j < values.length; j++){
                Card card = new Card(values[j], types[i]);
                deck.add(card);
            }
        }
        System.out.println("Build Deck: ");
        System.out.println(deck);
    }

    public void shuffleDeck(){
        for(int i = 0; i < deck.size(); i++){
            int j = rand.nextInt(deck.size());
            Card currCard = deck.get(i);
            Card randCard = deck.get(j);
            deck.set(i, randCard);
            deck.set(j, currCard);
        }

        System.out.println("After Shuffle: ");
        System.out.println(deck);
    }

    public int reducePlayerAce()
    {
        while(playerSum > 21 && playerAceCount > 0){
            playerSum -= 10;
            playerAceCount--;
        }
        return playerSum;
    }

    public int reduceDealerAce()
    {
        while(dealerSum > 21 && dealerAceCount > 0){
            dealerSum -= 10;
            dealerAceCount--;
        }
        return dealerSum;
    }
}
