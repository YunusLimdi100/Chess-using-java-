package piece;

import main.Gamepanel;
import main.Type;

public class queen extends Piece {

    public queen(int colour,int col,int row)
    {
        super(colour,col,row);
        type = Type.QUEEN;
        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_queen");
        }
        else
        {
            image=getImage("/piece/black_queen");
        }
    }
    public boolean canMove(int targetCol,int targetRow)
    {
        if(isWithinBoard(targetCol,targetRow) && isSameSquare(targetCol,targetRow)==false)
        {
            //horizontal movement and vertical
            if(targetCol == precol || targetRow == prerow)
            {
                if (isValidSquare(targetCol, targetRow) && pieceIsOnStraightLine(targetCol, targetRow) == false)
                {
                    return true;
                }
            }

            //diagonal movement
            if(Math.abs(targetCol-precol)==Math.abs(targetRow-prerow))
            {
                if(isValidSquare(targetCol,targetRow) && pieceIsOnDiagonalLine(targetCol,targetRow)==false)
                {
                    return true;
                }
            }
        }
        return false;
    }
}
