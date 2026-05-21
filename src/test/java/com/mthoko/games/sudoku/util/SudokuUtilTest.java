package com.mthoko.games.sudoku.util;

import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.mthoko.games.sudoku.util.SudokuUtil.createFromFile;
import static com.mthoko.games.sudoku.util.SudokuUtil.findCellsContainingOnlyPossibleValuesCombination;
import static com.mthoko.games.sudoku.util.SudokuUtil.printBoard;
import static java.util.stream.IntStream.rangeClosed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SudokuUtilTest {

    private final SudokuService sudokuService;

    @Test
    void countCombinationsOf() {
        rangeClosed(2, 8).boxed().forEach(r -> {
            assertEquals(countCombinationsOf(9, r), SudokuUtil.getCombinationsOf(r).size());
        });
    }

    private int countCombinationsOf(int n, int r) {
        return factorial(n) / (factorial(r) * factorial(n - r));
    }

    private int factorial(int number) {
        if (number <= 2) {
            return number;
        }
        return number * factorial(number - 1);
    }

    @Test
    void getCombinationsOf() {
        List<Integer> values = rangeClosed(1, 4).boxed().collect(Collectors.toList());
        List<Set<Integer>> combinations = SudokuUtil.getCombinationsOf(2, values);
        assertEquals(6, combinations.size());
    }

    @Test
    void testFindCellsContainingPossibleValue() {
        SudokuBoard board = createFromFile("sudoku.txt");
        printBoard(board, "BEFORE");
        sudokuService.solve(board);
        printBoard(board, "AFTER");

        int rowNumber = 4;
        int colNumber = 0;
        int gridNumber = 3;
        Set<Integer> expectedValue = Set.of(3);
        List<Cell> row = board.getRow(rowNumber);
        List<Cell> column = board.getColumn(colNumber);
        List<Cell> grid = board.getGrid(gridNumber);
        Set<Cell> cellsInRow = findCellsContainingOnlyPossibleValuesCombination(expectedValue, row);
        Set<Cell> cellsInCol = findCellsContainingOnlyPossibleValuesCombination(expectedValue, column);
        Set<Cell> cellsInGrid = findCellsContainingOnlyPossibleValuesCombination(expectedValue, grid);
        Cell expected = board.getCellAt(rowNumber, colNumber);

        assertTrue(cellsInRow.isEmpty());
        assertTrue(cellsInCol.isEmpty());
        assertTrue(cellsInGrid.isEmpty());
        assertTrue(expected.isFilled());
    }
}