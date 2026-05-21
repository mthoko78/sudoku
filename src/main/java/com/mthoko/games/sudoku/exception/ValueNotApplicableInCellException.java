package com.mthoko.games.sudoku.exception;

import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ValueNotApplicableInCellException extends RuntimeException {
    private final Cell cell;
    private final Integer value;
    private final SudokuBoard board;
}
