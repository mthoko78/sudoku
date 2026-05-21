package com.mthoko.games.sudoku.service;

import com.mthoko.games.sudoku.model.SudokuBoard;
import lombok.SneakyThrows;

import java.util.List;

public interface SudokuService {
    void solve(SudokuBoard board);

    @SneakyThrows
    void saveBoard(SudokuBoard board);

    public List<Technique> getTechniques();
}
