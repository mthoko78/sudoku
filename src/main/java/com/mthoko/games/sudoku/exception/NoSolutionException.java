package com.mthoko.games.sudoku.exception;

import com.mthoko.games.sudoku.model.SudokuBoard;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NoSolutionException extends RuntimeException {
    private final SudokuBoard board;
}
