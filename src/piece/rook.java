package piece;

import main.Gamepanel;
import main.Type;

public class rook extends Piece {

    public rook(int colour,int col,int row)
    {
        super(colour,col,row);

        type = Type.ROOK;

        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_rook");
        }
        else
        {
            image=getImage("/piece/black_rook");
        }
    }
    public boolean canMove(int targetCol,int targetRow)
    {
        if(isWithinBoard(targetCol,targetRow) && isSameSquare(targetCol,targetRow) == false)
        {
            if(targetCol == precol || targetRow == prerow)
            {
                if(isValidSquare(targetCol,targetRow) && pieceIsOnStraightLine(targetCol,targetRow)==false)
                {
                    return true;
                }
            }
        }
        return false;
    }
}
