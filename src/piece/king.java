package piece;

import main.Gamepanel;
import main.Type;

public class king extends Piece {

    public king(int colour, int col, int row) {
        super(colour, col, row);

        type = Type.KING;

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
            //movement
            if(Math.abs(targetCol-precol)+Math.abs(targetRow-prerow)==1 ||
                    Math.abs(targetCol-precol)*Math.abs(targetRow-prerow)==1)
            {
                if(isValidSquare(targetCol,targetRow))
                {
                    return true;
                }
            }
            //castling
            if(moved==false)
            {
                //right castling
                if(targetCol==precol+2 && targetRow == prerow && pieceIsOnStraightLine(targetCol,targetRow)==false)
                {
                    for(Piece piece : Gamepanel.simpieces)
                    {
                        if(piece.col == precol+3 && piece.row== prerow && piece.moved == false)
                        {
                            Gamepanel.castlingP=piece;
                            return true;
                        }
                    }
                }
                //right castling
                if(targetCol==precol-2 && targetRow == prerow && pieceIsOnStraightLine(targetCol,targetRow)==false)
                {
                    Piece p[]=new Piece[2];
                    for (Piece piece : Gamepanel.simpieces)
                    {
                        if(piece.col==precol-3 && piece.row == targetRow)
                        {
                            p[0]=piece;
                        }
                        if(piece.col==precol-4 && piece.row == targetRow)
                        {
                            p[1]=piece;
                        }
                        if(p[0]==null && p[1]!=null && p[1].moved==false)
                        {
                            Gamepanel.castlingP=p[1];
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}