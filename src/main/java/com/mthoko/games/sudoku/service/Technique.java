package com.mthoko.games.sudoku.service;

import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.SudokuBoard;

import java.util.List;

import static com.mthoko.games.sudoku.util.SudokuUtil.getActionsPerformedAfter;
import static com.mthoko.games.sudoku.util.SudokuUtil.getPeek;
import static java.util.Collections.emptyList;

public interface Technique {

    default List<Action> apply(SudokuBoard board) {
        if (board.isSolved()) {
            return emptyList();
        }
        System.out.println("Applying "+ getClass().getSimpleName());
        final Action initialPeek = getPeek(board);
        Action peek;

        do {
            peek = getPeek(board);
            applyLogic(board);
        } while (!getActionsPerformedAfter(peek, board).isEmpty());

        return getActionsPerformedAfter(initialPeek, board);
    }

    void applyLogic(SudokuBoard board);

}
