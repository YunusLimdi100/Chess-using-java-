package piece;

import main.Gamepanel;

public class queen extends Piece {

    public queen(int colour,int col,int row)
    {
        super(colour,col,row);
        if(colour== Gamepanel.WHITE)
        {
            image=getImage("/piece/white_queen");
        }
        else
        {
            image=getImage("/piece/black_queen");
        }
    }
}
