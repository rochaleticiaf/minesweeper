package minesweeper;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */


import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList; // to store all the tiles with the mines
import java.util.Random; // to place mines in random tiles
import javax.swing.*;

public class Minesweeper {

    // defining a class for the buttons that inherit JButton properties, but adding
    // the row number and column number, because when we click on the button,
    // we need to know where that button is within our grid
    private class MineTile extends JButton {
        int row;
        int col;
        
        public MineTile(int row, int col) {
            this.row = row;
            this.col = col;
        }
    }
    
    int tileSize = 70;
    int numRows = 8;
    int numCols = numRows;
    int boardWidth = numCols * tileSize;
    int boardHeight = numRows * tileSize;
    
    
    JFrame frame = new JFrame("Minesweeper");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JButton resetButton = new JButton("New Game");
    
    int mineCount = 10;
    // array to store the tiles and its location
    MineTile[][] board = new MineTile[numRows][numCols];
    ArrayList<MineTile> mineList;
    Random random = new Random();
    
    //win and game over
    int tilesClicked = 0; // is going to keep track of how many tiles were clicked on
    // everytime a tile is clicked, is going to increment the tiles clicked
    // at the end, it will check to see if all the tiles were clicked, except the ones containing bomb tiles
    boolean gameOver = false; // set to true whenever a mine is clicked
    Minesweeper() {
        // frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null); // the window will open at the center of the screen
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        
        textLabel.setFont(new Font("Arial", Font.BOLD, 25));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Minesweeper: " + Integer.toString(mineCount));
        textLabel.setOpaque(true);
        
        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel, BorderLayout.CENTER);

        // reset button: hidden until the game ends
        resetButton.setFont(new Font("Arial", Font.BOLD, 15));
        resetButton.setFocusable(false);
        resetButton.setVisible(false); 
        resetButton.addActionListener(e -> resetGame());
        resetButton.setBackground(new Color(152, 251, 152));   // button color
        resetButton.setForeground(Color.BLACK);                // text color
        resetButton.setBorderPainted(false);                   // removes the default border
        resetButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16)); // padding
        resetButton.setFocusPainted(false);                    // removes the focus outline
        resetButton.setPreferredSize(new Dimension(120, 20));  // width, height
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR)); // pointer on hover
        resetButton.setToolTipText("Start a new game");        // hover tooltip

        // hover effect
        resetButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (resetButton.isEnabled()) resetButton.setBackground(new Color(102, 205, 102));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                resetButton.setBackground(new Color(152, 251, 152)); 
            }
        });

        textPanel.add(resetButton, BorderLayout.EAST);

        frame.add(textPanel, BorderLayout.NORTH);
        
        boardPanel.setLayout(new GridLayout(numRows, numCols)); // grid 8x8
        // boardPanel.setBackground(Color.green);
        frame.add(boardPanel);
        
        // creating the mine tiles
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                MineTile tile = new MineTile(row, col);
                board[row][col] = tile;
                
                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 45)); // to display the emojis
                // tile.setText("💣");
                tile.addMouseListener(new MouseAdapter() {
                   @Override
                   public void mousePressed(MouseEvent e) {
                       // if game over, the logic will no longer be processed, and it will not respond to the click
                       if (gameOver) { 
                           return;
                       }
                       MineTile tile = (MineTile) e.getSource();
                       
                       //left click
                       if (e.getButton() == MouseEvent.BUTTON1) {
                           if (tile.getText() == "") { // only able to open tiles that don't have anything on them, like the pin
                               if (mineList.contains(tile)) {
                                   revealMines();
                               }
                               else {
                                   checkMine(tile.row, tile.col);
                               }
                           }
                       }
                       // right click
                       else if (e.getButton() == MouseEvent.BUTTON3) {
                           if (tile.getText() == "" && tile.isEnabled()) { // add the pin to mark a bomb
                               tile.setText("📍");
                           }
                           else if (tile.getText() == "📍") { // remove the pin
                               tile.setText("");
                           }
                       }
                   }
                });
                boardPanel.add(tile);
            }
        }
        
        frame.setVisible(true); // the frame will be visible only after it loaded all the components
        
        setMines();
    }
    
    // function to randomly set the mines
    void setMines() {
        mineList = new ArrayList<MineTile>();
// testing the mines before set it randomly on the board        
//        mineList.add(board[2][2]);
//        mineList.add(board[5][6]);
//        mineList.add(board[2][3]);

        int mineLeft = mineCount;
        // using a while loop instead of a for loop to prevent the chance to get the same
        // two numbers twice and two mines could be placed at the same tile
        while (mineLeft > 0) {
            int row = random.nextInt(numRows); // random number from 0 to 8, not including 8
            int col = random.nextInt(numCols); 
            
            MineTile tile = board[row][col];
            // check if mine list already has this tile
            if(!mineList.contains(tile)) {
                mineList.add(tile);
                mineLeft -= 1;
            }
        }
    }
    
    // function to reveal mines
    void revealMines() {
        // iterate through the array list containing all the tiles with mines and set the text to be the 'bomb emoji'
        for (int i = 0; i < mineList.size(); i++) {
            MineTile tile = mineList.get(i);
            tile.setText("💣");
        }
        
        gameOver = true;
        textLabel.setText("Game Over!");
        resetButton.setVisible(true); 
        textPanel.revalidate();
        textPanel.repaint();
    }
    
    // function that would take in the row and column numbers and check to see how many mines are nearby
    void checkMine(int row, int col) {
        if (row < 0 || row >= numRows || col < 0 || col >= numCols) { // check to see if the rows and columns are within the boundaries of the board
            return;
        }
        
        MineTile tile = board[row][col];
        if(!tile.isEnabled()) { // verify the enabled tile
            return;
        }
        tile.setEnabled(false); // disabiling the button so that it can not be clicked again
        tilesClicked += 1;
        int minesFound = 0;
        
        // checking to see if the neighbor tile is a mine
        //top 3
        minesFound += countMine(row-1, col-1); // top left
        minesFound += countMine(row-1, col); // top
        minesFound += countMine(row-1, col+1); // top right
        // left and right
        minesFound += countMine(row, col-1); // left
        minesFound += countMine(row, col+1);
        // bottom 3
        minesFound += countMine(row+1, col-1); // bottom left
        minesFound += countMine(row+1, col); // bottom
        minesFound += countMine(row+1, col+1); // bottom right
        
        if (minesFound > 0) {
            tile.setText(Integer.toString(minesFound));
        }
        else {
            tile.setText("");
            
            // checking the neighbors
            // top 3
            checkMine(row-1, col-1); // top left
            checkMine(row-1, col); // top
            checkMine(row-1, col+1); // top right
            // left and right
            checkMine(row, col-1); // left
            checkMine(row, col+1); // right
            // bottom 3
            checkMine(row+1, col-1); // bottom left
            checkMine(row+1, col); // bottom
            checkMine(row+1, col+1); // bottom right
        }
        
        if(tilesClicked == numRows * numCols - mineList.size()) { // if the player clicked on all tiles, except the bombs, its a win, and the remaining buttons will not respond to the click
            gameOver = true;
            textLabel.setText("Mines Cleared!");
            resetButton.setVisible(true);   
            textPanel.revalidate();
            textPanel.repaint();
        }
    }
    
    int countMine(int row, int col) {
        if (row < 0 || row >= numRows || col < 0 || col >= numCols) { // out of bounds
            return 0;
        }
        if (mineList.contains(board[row][col])) { // contains the mine
            return 1;
        }
        return 0; // don't contain the mine
    }
    
    void resetGame() {
        // clear every tile
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                MineTile tile = board[row][col];
                tile.setText("");
                tile.setEnabled(true);
            }
        }

        // reset game state
        tilesClicked = 0;
        gameOver = false;

        // place new random mines
        setMines();

        // reset UI
        textLabel.setText("Minesweeper: " + mineCount);
        resetButton.setVisible(false); 
        textPanel.revalidate();
        textPanel.repaint();
    }
    
}
