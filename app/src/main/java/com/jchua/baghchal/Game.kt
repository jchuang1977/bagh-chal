package com.jchua.baghchal

enum class Piece { EMPTY, TIGER, GOAT }
enum class Result { PLAYING, TIGERS, GOATS, DRAW }
data class Move(val from: Int?, val to: Int, val captured: Int? = null)

class Game {
    val board = MutableList(25) { Piece.EMPTY }
    var goatsPlaced = 0; private set
    var goatsCaptured = 0; private set
    var turn = Piece.GOAT; private set
    var result = Result.PLAYING; private set
    private val repetitions = mutableMapOf<String, Int>()

    init { listOf(0, 4, 20, 24).forEach { board[it] = Piece.TIGER }; recordPosition() }

    // Every orthogonal edge exists; diagonal edges join only even-parity intersections.
    private fun adjacent(a: Int, b: Int): Boolean {
        val dr = b / 5 - a / 5; val dc = b % 5 - a % 5
        return (kotlin.math.abs(dr) + kotlin.math.abs(dc) == 1) ||
            (kotlin.math.abs(dr) == 1 && kotlin.math.abs(dc) == 1 && (a / 5 + a % 5) % 2 == 0)
    }

    fun legalMoves(): List<Move> {
        if (result != Result.PLAYING) return emptyList()
        if (turn == Piece.GOAT && goatsPlaced < 20) return board.indices.filter { board[it] == Piece.EMPTY }.map { Move(null, it) }
        val moves = mutableListOf<Move>()
        for (from in board.indices) {
            if (board[from] != turn) continue
            for (mid in board.indices) {
                if (!adjacent(from, mid)) continue
                if (board[mid] == Piece.EMPTY) moves += Move(from, mid)
                if (turn == Piece.TIGER && board[mid] == Piece.GOAT) {
                    val r = 2 * (mid / 5) - from / 5; val c = 2 * (mid % 5) - from % 5
                    if (r in 0..4 && c in 0..4) {
                        val to = r * 5 + c
                        if (adjacent(mid, to) && board[to] == Piece.EMPTY) moves += Move(from, to, mid)
                    }
                }
            }
        }
        return moves
    }

    fun play(move: Move): Boolean {
        if (move !in legalMoves()) return false
        if (move.from == null) { board[move.to] = Piece.GOAT; goatsPlaced++ }
        else { board[move.from] = Piece.EMPTY; board[move.to] = turn }
        if (move.captured != null) { board[move.captured] = Piece.EMPTY; goatsCaptured++ }
        if (goatsCaptured >= 5) result = Result.TIGERS
        else {
            turn = if (turn == Piece.GOAT) Piece.TIGER else Piece.GOAT
            // A tiger must be able to step or capture. Check after every goat turn.
            if (turn == Piece.TIGER && legalMoves().isEmpty()) result = Result.GOATS
            else if (recordPosition() >= 3) result = Result.DRAW
        }
        return true
    }

    private fun recordPosition(): Int {
        val key = board.joinToString("") { when (it) { Piece.EMPTY -> "."; Piece.TIGER -> "T"; Piece.GOAT -> "G" } } + ":$turn:$goatsPlaced"
        val count = (repetitions[key] ?: 0) + 1
        repetitions[key] = count
        return count
    }
}
