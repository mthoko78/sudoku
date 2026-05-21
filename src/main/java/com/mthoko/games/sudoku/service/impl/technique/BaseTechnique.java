package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.enums.CellSource;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.mthoko.games.sudoku.enums.CellSource.COLUMN;
import static com.mthoko.games.sudoku.enums.CellSource.ROW;
import static com.mthoko.games.sudoku.util.SudokuUtil.findCellsContainingOnlyCombinationInColumn;
import static com.mthoko.games.sudoku.util.SudokuUtil.findCellsContainingOnlyCombinationInGrid;
import static com.mthoko.games.sudoku.util.SudokuUtil.findCellsContainingOnlyCombinationInRow;
import static com.mthoko.games.sudoku.util.SudokuUtil.findCellsContainingOnlyPossibleValuesCombination;
import static com.mthoko.games.sudoku.util.SudokuUtil.findOccurrencesOfPossibleValue;
import static com.mthoko.games.sudoku.util.SudokuUtil.getCombinationsOf;
import static com.mthoko.games.sudoku.util.SudokuUtil.oneToNine;
import static com.mthoko.games.sudoku.util.SudokuUtil.zeroToEight;
import static java.util.stream.Collectors.toList;

@Component
public class BaseTechnique extends AbstractTechnique {


    @Override
    public void applyLogic(SudokuBoard board) {
        findAndFillObviousValues(board);
        findAndFillDeducibleValues(board);
        eliminatePossibleValuesExistingInGridOnly(board);
        findCombinationsOfTwoAndEliminateRedundantDuplicates(board);
        findCombinationsOfThreeAndEliminateRedundantDuplicates(board);
        findCombinationsOfFourAndEliminateRedundantDuplicates(board);
    }

    private void findAndFillObviousValues(SudokuBoard board) {
        zeroToEight().forEach(index -> {
            oneToNine().forEach(value -> {
                Set<Cell> cells = findCellsContainingOnlyCombinationInRow(board, index, Set.of(value));
                cells.addAll(findCellsContainingOnlyCombinationInColumn(board, index, Set.of(value)));
                cells.addAll(findCellsContainingOnlyCombinationInGrid(board, index, Set.of(value)));
                cells.forEach(cell -> {
                    setCellValue(cell, value, board);
                });
            });
        });
    }

    private void findAndFillDeducibleValues(SudokuBoard board) {
        zeroToEight().forEach(index -> {
            List<Cell> row = board.getRow(index);
            List<Cell> column = board.getColumn(index);
            List<Cell> grid = board.getGrid(index);
            Stream.of(row, column, grid).forEach(cells -> {
                oneToNine().forEach(value -> {
                    List<Cell> cellsContainingPossibleValue = findOccurrencesOfPossibleValue(value, cells);
                    if (cellsContainingPossibleValue.size() == 1) {
                        setCellValue(cellsContainingPossibleValue.get(0), value, board);
                    }
                });
            });
        });
    }

    private void eliminatePossibleValuesExistingInGridOnly(SudokuBoard board) {
        zeroToEight().forEach(gridNumber ->
                oneToNine().forEach(value -> {
                    eliminatePossibleValuesExistingInGridOnly(board, gridNumber, value, ROW);
                    eliminatePossibleValuesExistingInGridOnly(board, gridNumber, value, COLUMN);
                })
        );
    }

    private void findCombinationsOfTwoAndEliminateRedundantDuplicates(SudokuBoard board) {
        List<Set<Integer>> combinationsOfTwo = getCombinationsOf(2);
        combinationsOfTwo
                .forEach(combination ->
                        findCombinationsAndEliminateRedundantDuplicates(board, combination)
                );
    }

    private void findCombinationsOfThreeAndEliminateRedundantDuplicates(SudokuBoard board) {
        getCombinationsOf(3)
                .forEach(combination ->
                        findCombinationsAndEliminateRedundantDuplicates(board, combination)
                );
    }

    private void findCombinationsOfFourAndEliminateRedundantDuplicates(SudokuBoard board) {
        getCombinationsOf(4)
                .forEach(combination ->
                        findCombinationsAndEliminateRedundantDuplicates(board, combination)
                );
    }

    private void eliminatePossibleValuesExistingInGridOnly(SudokuBoard board, int gridNumber, Integer value, CellSource source) {
        List<Cell> grid = board.getGrid(gridNumber);
        List<Cell> occurrencesOfPossibleValue = findOccurrencesOfPossibleValue(value, grid);
        List<Integer> distinctPositions = occurrencesOfPossibleValue.stream()
                .map(cell -> ROW == source ? cell.getRow() : cell.getColumn())
                .distinct()
                .toList();

        if (distinctPositions.size() == 1) {
            int index = distinctPositions.get(0);
            (ROW == source ? board.getRow(index) : board.getColumn(index)).stream()
                    .filter(cell -> cell.getPossibleValues().contains(value) && !occurrencesOfPossibleValue.contains(cell))
                    .forEach(cell -> removePossibleValue(board, cell, value));
        }

    }

    private void findCombinationsAndEliminateRedundantDuplicates(SudokuBoard board, Set<Integer> combination) {
        zeroToEight().forEach(index -> {
                    List<Cell> row = board.getRow(index);
                    List<Cell> column = board.getColumn(index);
                    List<Cell> grid = board.getGrid(index);
                    findCombinationsAndEliminateRedundantDuplicates(row, combination, board);
                    findCombinationsAndEliminateRedundantDuplicates(column, combination, board);
                    findCombinationsAndEliminateRedundantDuplicates(grid, combination, board);
                }
        );
    }

    private void findCombinationsAndEliminateRedundantDuplicates(Collection<Cell> cells, Set<Integer> combination, SudokuBoard board) {
        List<Cell> unfilledCells = cells.stream().filter(cell -> !cell.isFilled()).collect(toList());
        Set<Cell> cellsContainingCombination = findCellsContainingOnlyPossibleValuesCombination(combination, unfilledCells);
        if (cellsContainingCombination.size() == combination.size()) {
            unfilledCells.removeAll(cellsContainingCombination);
            combination.forEach(possibleValue -> {
                unfilledCells.stream()
                        .filter(unfilled -> unfilled.getPossibleValues().contains(possibleValue))
                        .forEach(cell -> removePossibleValue(board, cell, possibleValue));
            });
        }
    }
}

