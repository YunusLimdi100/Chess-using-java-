package piece;

import main.Gamepanel;

public class pawn extends Piece {

    public pawn(int colour,int col,int row)
    {
        super(colour,col,row);
        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_pawn");
        }
        else
        {
            image=getImage("/piece/black_pawn");
        }
    }
}
