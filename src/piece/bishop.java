package piece;

import main.Gamepanel;
import main.Type;

public class bishop extends Piece {

    public bishop(int colour,int col,int row)
    {
        super(colour,col,row);
        type = Type.BISHOP;
        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_bishop");
        }
        else
        {
            image=getImage("/piece/black_bishop");
        }
    }
    public boolean canMove(int targetCol,int targetRow)
    {
        if(isWithinBoard(targetCol,targetRow) && isSameSquare(targetCol,targetRow) == false)
        {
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
