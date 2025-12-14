package omok.service;

import omok.model.Stone;

public class OmokRule {

    // 15x15 기준
    public static boolean isWin(Stone[][] board, int x, int y) {
        Stone me = board[y][x];
        if (me == Stone.EMPTY) return false;

        // 4방향: 가로, 세로, 대각(/), 대각(\)
        int[][] dirs = { {1,0}, {0,1}, {1,1}, {1,-1} };

        for (int[] d : dirs) {
            int count = 1;
            count += countDir(board, x, y, d[0], d[1], me);
            count += countDir(board, x, y, -d[0], -d[1], me);
            if (count >= 5) return true;
        }
        return false;
    }

    private static int countDir(Stone[][] b, int x, int y, int dx, int dy, Stone me) {
        int c = 0;
        int nx = x + dx, ny = y + dy;
        while (0 <= nx && nx < 15 && 0 <= ny && ny < 15 && b[ny][nx] == me) {
            c++;
            nx += dx; ny += dy;
        }
        return c;
    }
}