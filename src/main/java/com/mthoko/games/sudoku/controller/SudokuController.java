package com.mthoko.games.sudoku.controller;

import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.mthoko.games.sudoku.util.SudokuUtil.createFromString;
import static com.mthoko.games.sudoku.util.SudokuUtil.printBoard;

@RestController
@RequestMapping("sudoku")
@RequiredArgsConstructor
public class SudokuController {

    private final SudokuService sudokuService;

    @PostMapping("solve")
    public ResponseEntity<String> solve(@RequestBody String values) {
        SudokuBoard sudokuBoard = createFromString(values);
        StringBuilder stringBuilder = new StringBuilder(printBoard(sudokuBoard, "BEFORE"));
        System.out.println(stringBuilder);
        sudokuService.solve(sudokuBoard);
        stringBuilder.append(printBoard(sudokuBoard, "AFTER"));
        return ResponseEntity.ok(stringBuilder.toString());
    }

}
