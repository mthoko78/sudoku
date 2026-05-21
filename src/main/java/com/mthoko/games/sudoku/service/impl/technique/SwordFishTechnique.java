package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.enums.CellSource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.mthoko.games.sudoku.enums.CellSource.COLUMN;
import static com.mthoko.games.sudoku.enums.CellSource.ROW;
import static com.mthoko.games.sudoku.util.SudokuUtil.getCellsInColumnsContainingPossibleValueWithOccurrenceCount;
import static com.mthoko.games.sudoku.util.SudokuUtil.getCellsInRowsContainingPossibleValueWithOccurrenceCount;
import static com.mthoko.games.sudoku.util.SudokuUtil.getCombinationsOf;
import static com.mthoko.games.sudoku.util.SudokuUtil.getDistinctColumns;
import static com.mthoko.games.sudoku.util.SudokuUtil.getDistinctRows;
import static com.mthoko.games.sudoku.util.SudokuUtil.join;
import static com.mthoko.games.sudoku.util.SudokuUtil.oneToNine;
import static java.util.stream.IntStream.range;

@Component
public class SwordFishTechnique extends AbstractTechnique {

    @Override
    public void applyLogic(SudokuBoard board) {
        getCandidatesOfSwordFish(board, ROW)
                .forEach((value, cells) -> handleSwordFish(value, cells, ROW, board));
        getCandidatesOfSwordFish(board, COLUMN)
                .forEach((value, cells) -> handleSwordFish(value, cells, COLUMN, board));
    }

    private void handleSwordFish(Integer value, List<List<Cell>> cells, CellSource source, SudokuBoard board) {
        List<Cell> joinedCells = join(cells);
        List<Integer> distinctTargets = source == ROW
                ? getDistinctColumns(cells)
                : getDistinctRows(cells);

        List<Cell> targetCells = join(distinctTargets.stream()
                .map(index ->
                        (source == ROW ? board.getColumn(index) : board.getRow(index)).stream()
                                .filter(cell -> cell.getPossibleValues().contains(value) && !joinedCells.contains(cell))
                                .toList()
                )
                .toList());

        targetCells.forEach(cell -> {
            removePossibleValue(board, cell, value);
        });
    }

    private Map<Integer, List<List<Cell>>> getCandidatesOfSwordFish(SudokuBoard board, CellSource source) {
        Map<Integer, List<List<Cell>>> candidates = new LinkedHashMap<>();
        oneToNine().forEach(value -> {
            List<List<Cell>> candidateCells = source == ROW
                    ? getCellsInRowsContainingPossibleValueWithOccurrenceCount(value, 2, board)
                    : getCellsInColumnsContainingPossibleValueWithOccurrenceCount(value, 2, board);
            loadSwordFishCandidates(value, candidateCells, candidates);
        });
        return candidates;
    }

    private void loadSwordFishCandidates(Integer value, List<List<Cell>> candidateCells, Map<Integer, List<List<Cell>>> candidates) {
        getCombinationsOf(3, range(0, candidateCells.size()).boxed().toList()).forEach(rowIndexes -> {
            List<Cell> joined = join(rowIndexes.stream()
                    .map(candidateCells::get)
                    .toList());
            int distinctRowCount = (int) joined.stream().map(Cell::getRow).distinct().count();
            int distinctColumnCount = (int) joined.stream().map(Cell::getColumn).distinct().count();
            boolean isCandidate = distinctRowCount <= 3 && distinctColumnCount <= 3;

            if (isCandidate) {
                candidates.computeIfAbsent(value, integer -> new ArrayList<>());
                candidates.get(value).add(joined);
            }
        });
    }

}
