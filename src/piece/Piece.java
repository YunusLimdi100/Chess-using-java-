package piece;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import main.Board;
import main.Gamepanel;
import main.Type;

import javax.imageio.ImageIO;

public class Piece {
    public Type type;
    public BufferedImage image;
    public int x , y;
    public int col, row, precol,prerow;
    public int colour;
    public Piece hittingP;
    public boolean moved,twoStepped;
    public Piece(int colour, int col, int row)
    {
     this.colour = colour;
     this.row = row;
     this.col = col;
     x=getX(col);
     y=getY(row);

     precol=col;
     prerow=row;
    }
         public BufferedImage getImage(String imagePath)
         {
             BufferedImage image=null;
             try
             {
                 image= ImageIO.read(getClass().getResourceAsStream(imagePath + ".png"));
             }
             catch (IOException e)
             {
                 e.printStackTrace();
             }
             return image;
         }

         public int getX(int col)
         {
             return col*Board.SQUARE_SIZE;
         }

         public int getY(int row)
         {
             return row*Board.SQUARE_SIZE;
         }

         public int getCol(int x)
         {
             return (x + Board.HALF_SQUARE_SIZE)/Board.SQUARE_SIZE;
         }

        public int getRow(int y)
        {
             return (y + Board.HALF_SQUARE_SIZE)/Board.SQUARE_SIZE;
        }

        public int getIndex()
        {
            for(int index=0;index<Gamepanel.simpieces.size();index++)
            {
                if(Gamepanel.simpieces.get(index)==this)
                {
                    return index;
                }
            }
            return 0;
        }
        public void updatePositio()
        {
         if(type == Type.PAWN)
         {
             if(Math.abs(row-prerow)==2)
             {
                 twoStepped=true;
             }
         }
         x=getX(col);
         y=getY(row);
         precol=getCol(x);
         prerow=getRow(y);
         moved=true;
        }

        public void resetPosition()
        {
            col=precol;
            row=prerow;
            x=getX(col);
            y=getY(row);
        }
        public boolean canMove(int targetCol,int targetRow )
        {
            return false;
        }

        public boolean isWithinBoard(int targetCol, int targetRow)
        {
         if(targetCol >=0 && targetCol <=7 && targetRow >=0 && targetRow <=7)
         {
             return true;
         }
         return false;
        }

        public boolean isSameSquare(int targetCol,int targetRow)
        {
            if(targetCol==precol && targetRow==prerow)
            {
                return true;
            }
            return false;
        }
        public Piece getHittingP(int targetCol,int targetRow)
        {
             for (Piece piece : Gamepanel.simpieces)
             {
                if(piece.col == targetCol && piece.row== targetRow && piece!=this)
                {
                    return piece;
                }
             }
          return null;
        }
        public boolean isValidSquare(int targetCol,int targetRow)
        {
            hittingP=getHittingP(targetCol,targetRow);

            if(hittingP==null)
            {
                return true;
            }
            else
            {
               if(hittingP.colour!=this.colour)
               {
                   return true;
               }
               else
               {
                   hittingP=null;
               }
            }
            return false;
        }
        public boolean pieceIsOnStraightLine(int targetCol,int targetRow)
        {
            // When this piece is moving to the left
            for (int c = precol-1; c > targetCol; c -- ) {
                for (Piece piece : Gamepanel.simpieces) {
                    if (piece.col == c && piece.row == targetRow) {
                        hittingP = piece;
                        return true;
                    }
                }
            }
            // When this piece is moving to rthe right
            for (int c = precol+1; c < targetCol; c++) {
                for (Piece piece : Gamepanel.simpieces) {
                    if (piece.col == c && piece.row == targetRow) {
                        hittingP = piece;
                        return true;
                    }
                }
            }
            for (int r = prerow-1; r > targetRow; r -- ) {
                for (Piece piece : Gamepanel.simpieces) {
                    if (piece.col == targetCol && piece.row == r) {
                        hittingP = piece;
                        return true;
                    }
                }
            }
            for (int r = precol+1; r < targetCol; r++) {
                for (Piece piece : Gamepanel.simpieces) {
                    if (piece.col == targetCol && piece.row == r) {
                        hittingP = piece;
                        return true;
                    }
                }
            }
            return false;
        }
        public boolean pieceIsOnDiagonalLine(int targetCol,int targetRow)
        {
            if(targetRow<prerow)
            {
                for (int c = precol-1; c > targetCol; c -- ) {
                    int diff=Math.abs(c-precol);
                    for (Piece piece : Gamepanel.simpieces) {
                        if (piece.col == c && piece.row == prerow-diff) {
                            hittingP = piece;
                            return true;
                        }
                    }
                }
                for (int c = precol+1; c < targetCol; c ++ ) {
                    int diff=Math.abs(c-precol);
                    for (Piece piece : Gamepanel.simpieces) {
                        if (piece.col == c && piece.row == prerow-diff) {
                            hittingP = piece;
                            return true;
                        }
                    }
                }
            }
            if(targetRow>prerow)
            {
                for (int c = precol-1; c > targetCol; c -- ) {
                    int diff=Math.abs(c-precol);
                    for (Piece piece : Gamepanel.simpieces) {
                        if (piece.col == c && piece.row == prerow+diff) {
                            hittingP = piece;
                            return true;
                        }
                    }
                }
                for (int c = precol+1; c < targetCol; c ++ ) {
                    int diff=Math.abs(c-precol);
                    for (Piece piece : Gamepanel.simpieces) {
                        if (piece.col == c && piece.row == prerow+diff) {
                            hittingP = piece;
                            return true;
                        }
                    }
                }
            }
            return false;
        }
        public void draw(Graphics2D g2)
        {
             g2.drawImage(image,x,y,Board.SQUARE_SIZE,Board.SQUARE_SIZE,null);
        }
}
