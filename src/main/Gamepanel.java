package main;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import piece.Piece;
import piece.*;

public class Gamepanel extends JPanel implements Runnable
{
        public static final int WIDTH=800;
        public static final int HEIGHT=600;
        final int FPS=60;
        Thread gameThread;
        Board board = new Board();
        Mouse mouse = new Mouse();


        public static ArrayList<Piece> pieces = new ArrayList<>();
        public static ArrayList<Piece> simpieces = new ArrayList<>();
        ArrayList<Piece> promopieces= new ArrayList<>();

        Piece activeP,checkingP;
        public static Piece castlingP;

        public static final int WHITE=0;
        public static final int BLACK = 1;
        int currentcolour= WHITE;

        boolean canMove;
        boolean ValidSquare;
        boolean promotion;
        boolean gameover;
        boolean stalemate;

        public Gamepanel()
        {
            setPreferredSize(new Dimension(WIDTH,HEIGHT));
            setBackground(Color.black);
            addMouseMotionListener(mouse);
            addMouseListener(mouse);

            //Original set
            setPieces();

            //to test castling
//            testCastling();

            //to test promotion
//          testPromotion();

            //to test illegal move
//            testIllegal();

            //to test stalemate
//            testStalemate();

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
        public void testPromotion()
        {
            pieces.add(new king(WHITE, 3, 7));
            pieces.add(new king(BLACK, 4, 0));
            pieces.add(new pawn(WHITE,0,3));
            pieces.add(new pawn(BLACK,5,4));
        }

        //To test illegal move
        public void testIllegal()
        {
            pieces.add(new pawn(WHITE, 7, 6));
            pieces.add(new king(WHITE, 3, 7));
            pieces.add(new king(BLACK, 0, 3));
            pieces.add(new bishop(BLACK, 1, 4));
            pieces.add(new queen(BLACK, 4, 5));
        }

        //To test castling
        public void testCastling()
        {
            pieces.add(new king(BLACK, 4, 0));
            pieces.add(new king(WHITE, 4, 7));
            pieces.add(new rook(WHITE, 7, 7));
            pieces.add(new rook(WHITE, 0, 7));
        }

        //To test Stalemate
        public void testStalemate()
        {

            pieces.add(new king(BLACK, 0, 3));
            pieces.add(new king(WHITE, 2, 4));
            pieces.add(new queen(WHITE, 2, 1));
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
            if(promotion)
            {
                promoting();
            }
            else if ( gameover == false && stalemate == false)
            {
                if(mouse.pressed)
                {
                    if(activeP == null)
                    {
                        for(Piece piece : simpieces)
                        {
                            if(piece.colour==currentcolour &&
                                    piece.col == mouse.x/Board.SQUARE_SIZE &&
                                    piece.row == mouse.y/Board.SQUARE_SIZE)
                            {
                                activeP = piece;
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

                    if(activeP !=null)
                    {
                        if(ValidSquare)
                        {
                            //Move Confirmed
                            copypieces(simpieces,pieces);
                            activeP.updatePositio();

                            if(castlingP != null)
                            {
                                castlingP.updatePositio();
                            }

                            if(isKingInCheck() && isCheckmate())
                            {
                                gameover = true;
                            }
                            else if (isStalemate() && isKingInCheck() == false)
                            {
                                stalemate=true;
                            }
                            else
                            {
                                if(canPromote())
                                {
                                    promotion=true;
                                }
                                else
                                {
                                    changePlayer();
                                }
                            }
                        }
                        else
                        {
                            copypieces(pieces,simpieces);
                            activeP.resetPosition();
                            activeP =null;
                        }

                    }
                }
            }

        }

        private void simulate()
        {
              canMove=false;
              ValidSquare=false;

              copypieces(pieces,simpieces);
              //reset castling

              if(castlingP != null)
              {
                  castlingP.col = castlingP.precol;
                  castlingP.x = castlingP.getX(castlingP.col);
                  castlingP=null;
              }
              activeP.x = mouse.x - Board.HALF_SQUARE_SIZE;
              activeP.y = mouse.y - Board.HALF_SQUARE_SIZE;
              activeP.col= activeP.getCol(activeP.x);
              activeP.row= activeP.getRow(activeP.y);

              if(activeP.canMove(activeP.col, activeP.row ))
              {
                  canMove=true;

                  if(activeP.hittingP != null)
                  {
                      simpieces.remove(activeP.hittingP.getIndex());
                  }
                  checkcastling();
                  if(isIllegal(activeP) == false && oppenentCanCaptureKing() == false)
                  {
                      ValidSquare = true;
                  }
              }
        }
        private boolean isIllegal(Piece king)
        {
            if(king.type == Type.KING)
            {
                for(Piece piece : simpieces)
                {
                    if(piece!=king && piece.colour != king.colour && piece.canMove(king.col,king.row))
                    {
                        return true;
                    }
                }
            }
            return false;
        }

        private boolean oppenentCanCaptureKing()
        {
            Piece king = getKing(false);
            for(Piece piece : simpieces)
            {
                if(piece.colour != king.colour && piece.canMove(king.col,king.row))
                {
                    return true;
                }
            }
            return false;
        }

        private boolean isKingInCheck()
        {
            Piece king = getKing(true);

            if(activeP.canMove(king.col,king.row))
            {
                checkingP=activeP;
                return true;
            }
            else
            {
                checkingP=null;
            }
            return false;
        }

        private Piece getKing(boolean opponent)
        {
            Piece king = null;

            for(Piece piece : simpieces)
            {
                if(opponent)
                {
                    if(piece.type==Type.KING && piece.colour != currentcolour)
                    {
                        king=piece;
                    }
                }
                else
                {
                    if(piece.type==Type.KING && piece.colour == currentcolour)
                    {
                        king=piece;
                    }
                }
            }
            return king;
        }

        private boolean isCheckmate()
        {
            Piece king= getKing(true);
            if(kingCanMove(king))
            {
                return false;
            }
            else
            {
                int colDiff = Math.abs(checkingP.col - king.col);
                int rowDiff = Math.abs(checkingP.row - king.row);

                if(colDiff==0)
                {
                    if (checkingP.row < king.row)
                    {
                        for (int row = checkingP.row;row < king.row;row++)
                        {
                            for (Piece piece : simpieces)
                            {
                                if (piece != king && piece.colour != currentcolour && piece.canMove(checkingP.col,row))
                                {
                                    return false;
                                }
                            }
                        }
                    }
                    if (checkingP.row > king.row)
                    {
                        for (int row = checkingP.row;row > king.row; row--)
                        {
                            for (Piece piece : simpieces)
                            {
                                if (piece != king && piece.colour != currentcolour && piece.canMove(checkingP.col,row))
                                {
                                    return false;
                                }
                            }
                        }
                    }
                }
                else if (rowDiff==0)
                {
                    if(checkingP.col <king.col)
                    {
                        for (int col = checkingP.col; col < king.col ;col++)
                        {
                            for (Piece piece : simpieces)
                            {
                                if (piece != king && piece.colour != currentcolour && piece.canMove(col,checkingP.row))
                                {
                                    return false;
                                }
                            }
                        }
                    }
                    if(checkingP.col > king.col)
                    {
                        for (int col = checkingP.col; col > king.col ; col--)
                        {
                            for (Piece piece : simpieces)
                            {
                                if (piece != king && piece.colour != currentcolour && piece.canMove(col,checkingP.row))
                                {
                                    return false;
                                }
                            }
                        }
                    }
                }
                else if (colDiff==rowDiff)
                {
                    if (checkingP.row < king.row)
                    {
                        if (checkingP.col < king.col)
                        {
                            for (int col = checkingP.col, row = checkingP.row; col < king.col; col++, row++)
                            {
                                for (Piece piece : simpieces)
                                {
                                    if(piece != king && piece.colour != currentcolour && piece.canMove(col,row))
                                    {
                                        return false;
                                    }
                                }
                            }
                        }
                        if (checkingP.col > king.col)
                        {
                            for (int col = checkingP.col, row = checkingP.row; col > king.col; col--, row++)
                            {
                                for (Piece piece : simpieces)
                                {
                                    if(piece != king && piece.colour != currentcolour && piece.canMove(col,row))
                                    {
                                        return false;
                                    }
                                }
                            }
                        }
                    }
                    if (checkingP.row > king.row)
                    {
                        if (checkingP.col < king.col)
                        {
                            for (int col = checkingP.col, row = checkingP.row; col < king.col; col++, row--)
                            {
                                for (Piece piece : simpieces)
                                {
                                    if(piece != king && piece.colour != currentcolour && piece.canMove(col,row))
                                    {
                                        return false;
                                    }
                                }
                            }
                        }
                        if (checkingP.col > king.col)
                        {
                            for (int col = checkingP.col, row = checkingP.row; col > king.col; col--, row--)
                            {
                                for (Piece piece : simpieces)
                                {
                                    if(piece != king && piece.colour != currentcolour && piece.canMove(col,row))
                                    {
                                        return false;
                                    }
                                }
                            }
                        }
                    }
                }
//                else {}

            }
            return true;
        }

        private boolean kingCanMove(Piece king)
        {
            //Check whether a king can move to that postition or not
            if(isValidMove(king,-1,-1)){return true;}
            if(isValidMove(king,0,-1)){return true;}
            if(isValidMove(king,1,-1)){return true;}
            if(isValidMove(king,-1,0)){return true;}
            if(isValidMove(king,1,0)){return true;}
            if(isValidMove(king,-1,1)){return true;}
            if(isValidMove(king,0,1)){return true;}
            if(isValidMove(king,1,1)){return true;}

            return false;
        }

        private boolean isValidMove(Piece king,int colPlus,int rowPlus)
        {
            boolean isValidMove=false;
            king.col += colPlus;
            king.row += rowPlus;
            if(king.canMove(king.col,king.row))
            {
                if(king.hittingP != null)
                {
                    simpieces.remove(king.hittingP.getIndex());
                }
                if(isIllegal(king) == false)
                {
                    isValidMove =true;
                }
            }

            //reset the king's position and restore the removed piece
            king.resetPosition();
            copypieces(pieces,simpieces);

            return isValidMove;
        }

        private boolean isStalemate()
        {
            int count = 0;
            for(Piece piece : simpieces)
            {
                if(piece.colour != currentcolour)
                {
                    count++;
                }
            }
            if(count==1)
            {
                if(kingCanMove(getKing(true))==false)
                {
                    return true;
                }
            }
            return false;
        }

        private void checkcastling()
        {
            if(castlingP != null)
            {
                if(castlingP.col==0)
                {
                    castlingP.col+=3;
                }
                else if(castlingP.col==7)
                {
                    castlingP.col -= 2;
                }
                castlingP.x= castlingP.getX(castlingP.col);
            }
        }
        private void changePlayer()
        {
            if(currentcolour==WHITE)
            {
                currentcolour=BLACK;
                //Reset blacks two step status
                for(Piece piece : pieces)
                {
                    if(piece.colour == BLACK)
                    {
                        piece.twoStepped=false;
                    }
                }
            }
            else
            {
                currentcolour=WHITE;
                //Reset whites two step status
                for(Piece piece : pieces)
                {
                    if(piece.colour == WHITE)
                    {
                        piece.twoStepped=false;
                    }
                }
            }
            activeP =null;
        }
        public boolean canPromote()
        {
            if(activeP.type==Type.PAWN)
            {
                if(currentcolour==WHITE && activeP.row == 0 || currentcolour==BLACK && activeP.row==7)
                {
                    promopieces.clear();
                    promopieces.add(new rook(currentcolour,9,2));
                    promopieces.add(new knight(currentcolour,9,3));
                    promopieces.add(new bishop(currentcolour,9,4));
                    promopieces.add(new queen(currentcolour,9,5));
                    return true;
                }
            }
            return false;
        }
        public void promoting()
        {
            if(mouse.pressed)
            {
                for(Piece piece : promopieces)
                {
                    if(piece.col==mouse.x/Board.SQUARE_SIZE && piece.row==mouse.y/Board.SQUARE_SIZE)
                    {
                        switch (piece.type)
                        {
                            case ROOK : simpieces.add(new rook(currentcolour,activeP.col,activeP.row));break;
                            case KNIGHT : simpieces.add(new knight(currentcolour,activeP.col,activeP.row));break;
                            case BISHOP : simpieces.add(new bishop(currentcolour,activeP.col,activeP.row));break;
                            case QUEEN : simpieces.add(new queen(currentcolour,activeP.col,activeP.row));break;
                            default: break;
                        }
                        simpieces.remove(activeP.getIndex());
                        copypieces(simpieces,pieces);
                        activeP=null;
                        promotion=false;
                        changePlayer();
                    }
                }
            }
        }
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);

            Graphics2D g2=(Graphics2D)g;

            board.draw(g2);

            g2.setColor(new Color(245, 245, 245)); // Very light gray
            g2.fillRect(600, 0, 200, HEIGHT); // Fill only the right 200px with white

            for(Piece p : simpieces)
            {
                p.draw(g2);
            }

            if(activeP !=null)
            {
               if(canMove)
               {
                   if (isIllegal(activeP)  || oppenentCanCaptureKing())
                   {
                       g2.setColor(Color.red);
                       g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                       g2.fillRect(activeP.col * Board.SQUARE_SIZE, activeP.row * Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                       g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                   }
                   else
                   {
                       g2.setColor(Color.BLACK);
                       g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                       g2.fillRect(activeP.col * Board.SQUARE_SIZE, activeP.row * Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                       g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                   }
               }
             activeP.draw(g2);

            }
            //messages
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(new Font("Times New Romam",Font.PLAIN,25));
            g2.setColor(new Color(50, 50, 50)); // Dark gray

            if(promotion)
            {
                g2.drawString("Promote to:",650,130);
                for(Piece piece : promopieces)
                {
                    g2.drawImage(piece.image,piece.getX(piece.col),piece.getY(piece.row),
                            Board.SQUARE_SIZE,Board.SQUARE_SIZE,null);
                }
            }
            else
            {
                // Enable smooth text rendering
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));

                if(currentcolour == WHITE)
                {
                    // White's turn - Soft blue
                    g2.setColor(new Color(70, 130, 180)); // Steel blue
                    g2.drawString("White's Turn", 620, 500);

                    if(checkingP != null && checkingP.colour == BLACK)
                    {
                        // Check warning - Different blue shade
                        g2.setColor(new Color(30, 144, 255)); // Dodger blue
                        g2.drawString("The King", 620, 550);
                        g2.drawString("is in check!", 620, 580);
                    }
                }
                else
                {
                    // Black's turn - Soft blue
                    g2.setColor(new Color(70, 130, 180)); // Steel blue
                    g2.drawString("Black's Turn", 620, 50);

                    if(checkingP != null && checkingP.colour == WHITE)
                    {
                        // Check warning - Different blue shade
                        g2.setColor(new Color(30, 144, 255)); // Dodger blue
                        g2.drawString("The King", 620, 100);
                        g2.drawString("is in check!", 620, 130);
                    }
                }
            }
            if (gameover)
            {
                String s="";
                if(currentcolour == WHITE)
                {
                    s="White Wins";
                }
                else
                {
                    s="Black Wins";
                }
                // Shadow
                g2.setFont(new Font("Arial", Font.BOLD, 90));
                g2.setColor(new Color(60, 60, 60, 120));
                g2.drawString(s, 102, 302);

                // Main text
                g2.setColor(new Color(25, 25, 112));
                g2.drawString(s, 100, 300);
            }
            if (stalemate)
            {
                // Shadow
                g2.setFont(new Font("Arial", Font.BOLD, 92));
                g2.setColor(new Color(60, 60, 60, 120));
                g2.drawString("Stalemate", 102, 302);

                // Main text
                g2.setFont(new Font("Arial", Font.BOLD, 90));
                g2.setColor(new Color(25, 25, 112));
                g2.drawString("Stalemate", 100, 300);
            }
        }
}
