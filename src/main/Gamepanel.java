package main;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import piece.Piece;
import piece.*;

public class Gamepanel extends JPanel implements Runnable
{
        public static final int WIDTH=600;
        public static final int HEIGHT=600;
        final int FPS=60;
        Thread gameThread;
        Board board = new Board();
        Mouse mouse = new Mouse();


        public static ArrayList<Piece> pieces = new ArrayList<>();
        public static ArrayList<Piece> simpieces = new ArrayList<>();
        Piece activep;

        public static final int WHITE=0;
        public static final int BLACK = 1;
        int currentcolour= WHITE;

        boolean canMove;
        boolean ValidSquare;

        public Gamepanel()
        {
            setPreferredSize(new Dimension(WIDTH,HEIGHT));
            setBackground(Color.black);
            addMouseMotionListener(mouse);
            addMouseListener(mouse);


            setPieces();
            copypieces(pieces,simpieces);
        }

        public void launchGame()
        {
            gameThread = new Thread(this);
            gameThread.start();
        }

        public void setPieces ()
        {
            // White team

            pieces.add(new pawn(WHITE, 0, 6));
            pieces.add(new pawn(WHITE, 1, 6));
            pieces.add(new pawn(WHITE, 2, 6));
            pieces.add(new pawn(WHITE, 3, 6));
            pieces.add(new pawn(WHITE, 4, 6));
            pieces.add(new pawn(WHITE, 5, 6));
            pieces.add(new pawn(WHITE, 6, 6));
            pieces.add(new pawn(WHITE, 7, 6));
            pieces.add(new rook(WHITE, 0, 7));
            pieces.add(new rook(WHITE, 7, 7));
            pieces.add(new knight(WHITE, 1, 7));
            pieces.add(new knight(WHITE, 6, 7));
            pieces.add(new bishop(WHITE, 2, 7));
            pieces.add(new bishop(WHITE, 5, 7));
            pieces.add(new queen(WHITE, 3, 7));
            pieces.add(new king(WHITE, 4, 7));

            //black team

            pieces.add(new pawn(BLACK, 0, 1));
            pieces.add(new pawn(BLACK, 1, 1));
            pieces.add(new pawn(BLACK, 2, 1));
            pieces.add(new pawn(BLACK, 3, 1));
            pieces.add(new pawn(BLACK, 4, 1));
            pieces.add(new pawn(BLACK, 5, 1));
            pieces.add(new pawn(BLACK, 6, 1));
            pieces.add(new pawn(BLACK, 7, 1));
            pieces.add(new rook(BLACK, 0, 0));
            pieces.add(new rook(BLACK, 7, 0));
            pieces.add(new knight(BLACK, 1, 0));
            pieces.add(new knight(BLACK, 6, 0));
            pieces.add(new bishop(BLACK, 2, 0));
            pieces.add(new bishop(BLACK, 5, 0));
            pieces.add(new queen(BLACK, 3, 0));
            pieces.add(new king(BLACK, 4, 0));
        }

        private void copypieces(ArrayList<Piece> source, ArrayList<Piece> target)
        {
            target.clear();
            for(int i=0;i<source.size();i++)
            {
                target.add(source.get(i));
            }

        }

        public void run() {

            // GAME LOOP
            double drawInterval = 1000000000 / FPS;
            double delta = 0;
            long lastTime = System.nanoTime();
            long currentTime;

            while (gameThread != null) {

                currentTime = System.nanoTime();

                delta += (currentTime - lastTime) / drawInterval;
                lastTime = currentTime;

                if (delta >= 1) {
                    update();
                    repaint();
                    delta--;

                }
            }
        }
        private void update()
        {
            if(mouse.pressed)
            {
                if(activep == null)
                {
                    for(Piece piece : simpieces)
                    {
                        if(piece.colour==currentcolour &&
                                 piece.col == mouse.x/Board.SQUARE_SIZE &&
                                 piece.row == mouse.y/Board.SQUARE_SIZE)
                        {
                            activep = piece;
                        }
                    }
                }
                else
                {
                    simulate();
                }
            }

            if(mouse.pressed == false)
            {

                if(activep!=null)
              {
                 if(ValidSquare)
                 {
                     copypieces(simpieces,pieces);
                     activep.updatePositio();
                 }
                 else
                 {
                     copypieces(pieces,simpieces);
                     activep.resetPosition();
                     activep=null;
                 }

              }
            }
        }

        private void simulate()
        {
              canMove=false;
              ValidSquare=false;

              copypieces(pieces,simpieces);
              activep.x = mouse.x - Board.HALF_SQUARE_SIZE;
              activep.y = mouse.y - Board.HALF_SQUARE_SIZE;
              activep.col=activep.getCol(activep.x);
              activep.row=activep.getRow(activep.y);

              if(activep.canMove(activep.col,activep.row ))
              {
                  canMove=true;

                  if(activep.hittingP != null)
                  {
                      simpieces.remove(activep.hittingP.getIndex());
                  }

                  ValidSquare=true;

              }
        }
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);

            Graphics2D g2=(Graphics2D)g;

            board.draw(g2);

            for(Piece p : simpieces)
            {
                p.draw(g2);
            }

            if(activep !=null)
            {
               if(canMove)
               {
                   g2.setColor(Color.BLACK);
                   g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                   g2.fillRect(activep.col * Board.SQUARE_SIZE, activep.row * Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                   g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
               }
             activep.draw(g2);

            }
        }
}
