package com.mthoko.games.sudoku.service.impl;

import com.mthoko.games.sudoku.exception.NoSolutionException;
import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import com.mthoko.games.sudoku.service.Technique;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import static com.mthoko.games.sudoku.util.SudokuUtil.getActionsPerformedAfter;
import static com.mthoko.games.sudoku.util.SudokuUtil.getPeek;
import static java.nio.file.StandardOpenOption.APPEND;

@Slf4j
@Service
@RequiredArgsConstructor
public class SudokuServiceImpl implements SudokuService {

    @Getter
    private final List<Technique> techniques;

    @Override
    public void solve(SudokuBoard board) {
        SudokuBoard original = board.clone();
        attemptToSolve(board);
        if (board.isSolved()) {
            saveBoard(original);
        } else {
            throw new NoSolutionException(board);
        }
    }

    private void attemptToSolve(SudokuBoard board) {
        Action peek = getPeek(board);
        techniques.forEach(technique -> technique.apply(board));
        if (!getActionsPerformedAfter(peek, board).isEmpty() && !board.isSolved()) {
            attemptToSolve(board);
        }
    }

    @SneakyThrows
    @Override
    public void saveBoard(SudokuBoard board) {
        File file = ResourceUtils.getFile("file:src/main/resources/validated-boards.txt");
        try (FileInputStream inputStream = new FileInputStream(file)) {
            String valuesAsString = board.getCells().stream()
                    .map(cell -> String.valueOf(cell.getValue()))
                    .collect(Collectors.joining());
            String existingValues = new String(inputStream.readAllBytes());
            if (!existingValues.contains(valuesAsString)) {
                Files.writeString(Paths.get(file.toURI()), (existingValues.isBlank() ? "" : "\r\n") + valuesAsString, APPEND);
            }
        }

    }

}