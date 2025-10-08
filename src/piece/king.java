package piece;

import main.Gamepanel;

public class king extends Piece {

    public king(int colour, int col, int row) {
        super(colour, col, row);
        if (colour == Gamepanel.WHITE) {
            image = getImage("/piece/white_king");
        } else {
            image = getImage("/piece/black_king");
        }
    }

    public boolean canMove(int targetCol, int targetRow)
    {
        if(isWithinBoard(targetCol,targetRow))
        {
            if(Math.abs(targetCol-precol)+Math.abs(targetRow-prerow)==1 ||
                    Math.abs(targetCol-precol)*Math.abs(targetRow-prerow)==1)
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