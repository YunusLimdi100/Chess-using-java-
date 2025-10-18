package piece;

import main.Gamepanel;
import main.Type;

public class pawn extends Piece {

    public pawn(int colour,int col,int row) {
        super(colour, col, row);
        type = Type.PAWN;
        if (colour == Gamepanel.WHITE) {
            image = getImage("/piece/white_pawn");
        } else {
            image = getImage("/piece/black_pawn");
        }
    }
        public boolean canMove(int targetCol, int targetRow)
        {
            if(isValidSquare(targetCol,targetRow) && pieceIsOnDiagonalLine( targetCol,targetRow) == false)
            {
                int moveValue;
                if(colour == Gamepanel.WHITE)
                {
                    moveValue=-1;
                }
                else
                {
                    moveValue=1;
                }

                hittingP=getHittingP(targetCol,targetRow);
                if(targetCol==precol && targetRow== prerow + moveValue && hittingP==null)
                {
                    return true;
                }
                if(targetCol==precol && targetRow== prerow + moveValue*2 && hittingP==null && moved==false && pieceIsOnStraightLine(targetCol,targetRow)==false)
                {
                    return true;
                }
                //capture
                if(Math.abs(targetCol-precol)==1 && targetRow== prerow+moveValue && hittingP !=null &&  hittingP.colour !=colour)
                {
                    return true;
                }
                //En passant
                if(Math.abs(targetCol-precol)==1 && targetRow== prerow+moveValue )
                {
                    for(Piece piece: Gamepanel.simpieces)
                    {
                        if(piece.col == targetCol && piece.row == prerow && piece.twoStepped==true)
                        {
                            hittingP=piece;
                            return true;
                        }
                    }
                }

            }
            return false;
        }
    }
