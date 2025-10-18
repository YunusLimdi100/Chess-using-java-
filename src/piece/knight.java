package piece;

import main.Gamepanel;
import main.Type;

public class knight extends Piece {

    public knight(int colour,int col,int row)
    {
        super(colour,col,row);

        type = Type.KNIGHT;

        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_knight");
        }
        else
        {
            image=getImage("/piece/black_knight");
        }
    }
    public boolean canMove(int targetCol,int targetRow)
    {
        if(isWithinBoard(targetCol,targetRow))
        {
            if(Math.abs(targetCol-precol)*Math.abs(targetRow-prerow)==2)
            {
                if(isValidSquare(targetCol,targetRow))
                {
                    return true;
                }
            }
        }
        return false;
    }
}
