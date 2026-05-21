package com.mthoko.games.sudoku.util;

import com.mthoko.games.sudoku.enums.CellSource;
import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import lombok.SneakyThrows;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static com.mthoko.games.sudoku.enums.CellSource.COLUMN;
import static com.mthoko.games.sudoku.enums.CellSource.ROW;
import static java.nio.file.Files.readString;
import static java.util.Arrays.stream;
import static java.util.Objects.requireNonNull;
import static java.util.stream.IntStream.range;
import static java.util.stream.IntStream.rangeClosed;
import static org.springframework.util.ResourceUtils.getFile;

public class SudokuUtil {

    public static List<SudokuBoard> getBoardsInDirectory(String directory) throws FileNotFoundException {
        return stream(requireNonNull(getFile("classpath:" + directory).listFiles()))
                .map(file -> createFromFile(directory + file.getName()))
                .toList();
    }

    @SneakyThrows
    public static SudokuBoard createFromFile(String filename) {
        File file = ResourceUtils.getFile("classpath:" + filename);
        Path path = Path.of(file.toURI());
        try {
            return createFromString(readString(path));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Action getPeek(SudokuBoard board) {
        return board.getActions().isEmpty() ? null : board.getActions().peek();
    }

    public static Stack<Action> getActionsPerformedAfter(Action peek, SudokuBoard board) {
        if (peek == null) {
            return board.getActions();
        }
        Stack<Action> actions1 = new Stack<>();
        int indexOfPeek = range(0, board.getActions().size())
                .filter(index -> peek == board.getActions().get(index))
                .findFirst()
                .orElse(-1);
        if (indexOfPeek < 1) {
            return actions1;
        }
        List<Action> actions = board.getActions().subList(indexOfPeek + 1, board.getActions().size());
        actions.forEach(actions1::push);
        return actions1;
    }

    public static SudokuBoard createFromString(String string) {
        List<Integer> values = stringToValues(string);
        SudokuBoard board = new SudokuBoard(valuesToCells(values), false);
        board.getCells().stream()
                .filter(cell -> !cell.isFilled())
                .forEach(cell -> {
                    Set<Integer> disallowedValues = getReachableCellsFrom(board, cell).stream()
                            .filter(Cell::isFilled)
                            .map(Cell::getValue)
                            .collect(Collectors.toSet());
                    cell.getPossibleValues().addAll(oneToNine());
                    cell.getPossibleValues().removeAll(disallowedValues);
                });

        return board;
    }

    public static List<Set<Integer>> getZeroIndexedCombinationsOfTwo() {
        return getCombinationsOf(2).stream()
                .map(combinations ->
                        combinations.stream()
                                .map(index -> index - 1)
                                .collect(Collectors.toSet())
                )
                .toList();
    }

    public static List<Cell> valuesToCells(List<Integer> values) {
        final int[][] sudokuGridLookup = new int[][]{
                new int[]{0, 0, 0, 1, 1, 1, 2, 2, 2},
                new int[]{0, 0, 0, 1, 1, 1, 2, 2, 2},
                new int[]{0, 0, 0, 1, 1, 1, 2, 2, 2},
                new int[]{3, 3, 3, 4, 4, 4, 5, 5, 5},
                new int[]{3, 3, 3, 4, 4, 4, 5, 5, 5},
                new int[]{3, 3, 3, 4, 4, 4, 5, 5, 5},
                new int[]{6, 6, 6, 7, 7, 7, 8, 8, 8},
                new int[]{6, 6, 6, 7, 7, 7, 8, 8, 8},
                new int[]{6, 6, 6, 7, 7, 7, 8, 8, 8},
        };

        return range(0, values.size()).mapToObj(i -> new Cell(
                i,
                i / 9,
                i % 9,
                sudokuGridLookup[i / 9][i % 9],
                values.get(i),
                new TreeSet<>()
        )).toList();
    }

    public static List<Integer> stringToValues(String string) {
        List<Integer> values = stream(string
                .trim()
                .replaceAll("\\D+", "")
                .split(""))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return values;
    }

    public static Set<Integer> getDistinctPossibleValues(List<Cell> cells) {
        return cells.stream()
                .map(Cell::getPossibleValues)
                .reduce(new TreeSet<>(), (target, source) -> {
                    target.addAll(source);
                    return target;
                })
                .stream()
                .filter(possibleValue -> cells.stream().allMatch(cell -> cell.getPossibleValues().contains(possibleValue)))
                .collect(Collectors.toSet());
    }

    public static List<Cell> getCellsContainingOnlyPossibleValues(Set<Integer> possibleValues, SudokuBoard board) {
        return board.getCells().stream()
                .filter(cell -> cell.getPossibleValues().size() == possibleValues.size() && cell.getPossibleValues().containsAll(possibleValues))
                .toList();
    }

    public static List<Cell> getCellsByRowsAndColumns(SudokuBoard board, Set<Integer> rows, Set<Integer> columns) {
        List<Cell> candidates = new ArrayList<>();
        rows.forEach(row -> {
            columns.forEach(column -> {
                candidates.add(board.getCellAt(row, column));
            });
        });
        return candidates;
    }

    public static Set<Cell> getReachableCellsFrom(final SudokuBoard board, final Cell cell) {
        final Set<Cell> reachableCells = new LinkedHashSet<>(board.getRow(cell.getRow()));
        reachableCells.addAll(board.getColumn(cell.getColumn()));
        reachableCells.addAll(board.getGrid(cell.getGrid()));
        reachableCells.remove(cell);
        return reachableCells;
    }

    public static Set<Cell> findCellsContainingOnlyCombinationInRow(SudokuBoard board, int rowNumber, Set<Integer> combination) {
        return findCellsContainingOnlyPossibleValuesCombination(combination, board.getRow(rowNumber));
    }

    public static Set<Cell> findCellsContainingOnlyCombinationInColumn(SudokuBoard board, int columnNumber, Set<Integer> combination) {
        return findCellsContainingOnlyPossibleValuesCombination(combination, board.getColumn(columnNumber));
    }

    public static Set<Cell> findCellsContainingOnlyCombinationInGrid(SudokuBoard board, int gridNumber, Set<Integer> combination) {
        return findCellsContainingOnlyPossibleValuesCombination(combination, board.getGrid(gridNumber));
    }

    public static List<Set<Integer>> getCombinationsOf(int r) {
        return getCombinationsOf(r, rangeClosed(1, 9).boxed().toList());
    }

    public static List<Set<Integer>> getCombinationsOf(int r, List<Integer> values) {
        if (r == 1) {
            return values
                    .stream()
                    .map(value -> new TreeSet<>(Set.of(value))).collect(Collectors.toList());
        }
        List<Set<Integer>> combinationsBefore = getCombinationsOf(r - 1, values);
        List<Set<Integer>> combinations = new ArrayList<>();
        values.forEach(value -> {
            combinationsBefore.stream()
                    .filter(combination -> combination.size() == r - 1 && !combination.contains(value))
                    .forEach(combination -> {
                        Set<Integer> updated = new TreeSet<>(combination);
                        updated.add(value);
                        if (combinations.stream().noneMatch(saved -> saved.containsAll(updated))) {
                            combinations.add(updated);
                        }
                    });
        });
        return combinations;
    }

    public static Set<Cell> findCellsContainingOnlyPossibleValuesCombination(Set<Integer> combination, Collection<Cell> cells) {
        return cells.stream()
                .filter(cell -> possibleValuesContainOnlyValuesInCombination(cell.getPossibleValues(), combination))
                .collect(Collectors.toSet());
    }

    public static boolean possibleValuesContainOnlyValuesInCombination(Set<Integer> possibleValues, Set<Integer> combination) {
        boolean containsUnwantedValues = possibleValues.stream().anyMatch(value -> !combination.contains(value));
        if (containsUnwantedValues) {
            return false;
        }
        return possibleValues.stream().anyMatch(combination::contains);
    }

    public static List<Cell> findOccurrencesOfPossibleValue(Integer value, Collection<Cell> cells) {
        return cells.stream().filter(cell -> cell.getPossibleValues().contains(value)).toList();
    }

    public static int countOccurrencesOfPossibleValue(Integer value, Collection<Cell> cells) {
        return (int) cells.stream().filter(cell -> cell.getPossibleValues().contains(value)).count();
    }

    public static List<Integer> getDistinctRows(List<List<Cell>> cells) {
        return getDistinctIndexes(cells, ROW);
    }

    public static List<Integer> getDistinctColumns(List<List<Cell>> cells) {
        return getDistinctIndexes(cells, COLUMN);
    }

    public static List<Integer> getDistinctIndexes(List<List<Cell>> cells, CellSource source) {
        return join(cells.stream()
                .map(sudokuCells -> sudokuCells.stream().map(cell -> source == ROW ? cell.getRow() : cell.getColumn()).toList())
                .toList()).stream().distinct().toList();
    }

    public static List<Integer> zeroToEight() {
        return range(0, 9).boxed().toList();
    }

    public static <E> List<E> join(List<List<E>> elements) {
        return elements.stream().reduce(new ArrayList<>(), (target, source) -> {
            target.addAll(source);
            return target;
        });
    }

    public static List<List<Cell>> getCellsInRowsContainingPossibleValueWithOccurrenceCount(Integer value, int count, SudokuBoard board) {
        return zeroToEight().stream()
                .map(rowIndex ->
                        board.getRow(rowIndex).stream()
                                .filter(cell -> cell.getPossibleValues().contains(value))
                                .toList()
                )
                .filter(sudokuCells -> sudokuCells.size() == count)
                .toList();
    }

    public static List<List<Cell>> getCellsInColumnsContainingPossibleValueWithOccurrenceCount(Integer value, int count, SudokuBoard board) {
        return zeroToEight().stream()
                .map(colIndex ->
                        board.getColumn(colIndex).stream()
                                .filter(cell -> cell.getPossibleValues().contains(value))
                                .toList()
                )
                .filter(sudokuCells -> sudokuCells.size() == count)
                .toList();
    }

    public static List<Integer> oneToNine() {
        return rangeClosed(1, 9).boxed().toList();
    }

    public static String printBoard(SudokuBoard sudokuBoard, String tag) {
        return "%s\n%s\n%s\n".formatted(tag, com.mthoko.games.sudoku.model.SudokuBoard.getStyledLine(25, "="), sudokuBoard);
    }

    public static  <T> List<T> distinct(List<T> list) {
        List<T> result = new ArrayList<>();
        list.forEach(t -> {
            if (!result.contains(t)) {
                result.add(t);
            }
        });
        return result;
    }
}
