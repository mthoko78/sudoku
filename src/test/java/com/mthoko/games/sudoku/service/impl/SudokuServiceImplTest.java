package com.mthoko.games.sudoku.service.impl;

import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import com.mthoko.games.sudoku.service.impl.technique.SwordFishTechnique;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static com.mthoko.games.sudoku.util.SudokuUtil.createFromFile;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SudokuServiceImplTest {

    private final SudokuService sudokuService;
    private final SwordFishTechnique swordFishTechnique;

    private void printBoard(SudokuBoard sudokuBoard, String tag) {
        System.out.println(tag + "\n" + SudokuBoard.getStyledLine(25, "=") + "\n" + sudokuBoard);
    }

    @Test
    void solve() {
        SudokuBoard board = createFromFile("sudoku.txt");
        sudokuService.solve(board);
        assertTrue(board.isSolved());
    }

    @Test
    void testCloneBoardAndEquals() {
        SudokuBoard board = createFromFile("sudoku.txt");
        SudokuBoard board2 = createFromFile("sudoku.txt");

        assertEquals(board, board2);

        sudokuService.solve(board);
        sudokuService.solve(board2);

        board.getActions().forEach(boardAction -> assertEquals(boardAction, boardAction.clone()));
        board.getCells().forEach(cell -> assertEquals(cell, cell.clone()));

        assertEquals(board, board2);
    }
}