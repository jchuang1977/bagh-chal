package com.jchua.baghchal

import org.junit.Assert.*
import org.junit.Test

class GameTest {
    @Test fun goatsPlaceBeforeMoving() {
        val game = Game()
        assertEquals(21, game.legalMoves().size)
        assertTrue(game.play(Move(null, 6)))
        assertFalse(game.play(Move(6, 7)))
        assertEquals(Piece.TIGER, game.turn)
    }

    @Test fun tigerCapturesOnlyAlongConnectedLine() {
        val game = Game()
        assertTrue(game.play(Move(null, 1)))
        assertTrue(game.legalMoves().contains(Move(0, 2, 1)))
        assertTrue(game.play(Move(0, 2, 1)))
        assertEquals(1, game.goatsCaptured)
        assertEquals(Piece.EMPTY, game.board[1])
        assertEquals(Piece.TIGER, game.board[2])
    }

    @Test fun noDiagonalFromOddIntersection() {
        val game = Game()
        assertTrue(game.play(Move(null, 10)))
        assertTrue(game.play(Move(0, 1)))
        assertTrue(game.play(Move(null, 11)))
        assertFalse(game.legalMoves().contains(Move(1, 7)))
    }
}
