package org.ifpe.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class Catch {
    private final int rows;
    private final int cols;
    private Player turn = Player.PLAYER1;
    private final CellState[][] board;

    public Catch(int rows, int cols) {
        if (rows < 2 || cols < 2) {
            throw new IllegalArgumentException("Board dimensions must be at least 2x2");
        }
        this.rows = rows;
        this.cols = cols;
        this.board = new CellState[rows][cols];
        startBoard();
    }

    private void startBoard() {
        for (CellState[] row : board) Arrays.fill(row, CellState.EMPTY);
    }

    public Winner move(Player p, int x, int y) {
        if (p == null) throw new IllegalArgumentException("Player is required");
        if (p != turn) throw new IllegalArgumentException("It's not your turn");

        int x2 = x + (p == Player.PLAYER1 ? 1 : 0);
        int y2 = y + (p == Player.PLAYER2 ? 1 : 0);

        if(!isValidCell(x, y) || !isValidCell(x2, y2))
            throw new IllegalArgumentException("Illegal cell");

        if(board[x][y] != CellState.EMPTY || board[x2][y2] != CellState.EMPTY)
            throw new IllegalArgumentException("Illegal cell: already marked");

        board[x][y] = p == Player.PLAYER1 ? CellState.PLAYER1 : CellState.PLAYER2;
        board[x2][y2] = p == Player.PLAYER1 ? CellState.PLAYER1 : CellState.PLAYER2;

        markSurroundRegions(p);

        Winner winner = isGameOver();
        if(winner != Winner.NONE) return winner;

        Player next = turn == Player.PLAYER1 ? Player.PLAYER2 : Player.PLAYER1;
        if(!hasValidMove(next)) return turn == Player.PLAYER1 ? Winner.PLAYER1 : Winner.PLAYER2;

        turn = next;
        return Winner.NONE;
    }

    private void markSurroundRegions(Player p) {
        boolean[][] visited = new boolean[rows][cols];

        for(int i=0;i<rows;i++) {
            for(int j=0;j<cols;j++) {
                if(!visited[i][j] && board[i][j] == CellState.EMPTY) {
                    List<int[]> comp = new ArrayList<>();
                    boolean touchesBorder = exploreComponent(i,j,visited,comp);
                    if(!touchesBorder && comp.size() >=1 && comp.size() <=3) {
                        CellState mark = p==Player.PLAYER1 ? CellState.P1_MARKED : CellState.P2_MARKED;
                        for(int[] c: comp) board[c[0]][c[1]] = mark;
                    }
                }
            }
        }
    }

    private boolean exploreComponent(int row, int col, boolean[][] visited, List<int[]> comp) {
        boolean touchesBorder = false;
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{row,col});
        visited[row][col] = true;

        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};

        while(!stack.isEmpty()) {
            int[] cell = stack.pop();
            int x = cell[0], y = cell[1];
            comp.add(new int[]{x,y});
            if(x==0 || y==0 || x==rows-1 || y==cols-1) touchesBorder = true;

            for(int[] d: dirs) {
                int nx=x+d[0], ny=y+d[1];
                if(isValidCell(nx,ny) && !visited[nx][ny] && board[nx][ny]==CellState.EMPTY) {
                    stack.push(new int[]{nx,ny});
                    visited[nx][ny]=true;
                }
            }
        }
        return touchesBorder;
    }

    private boolean hasValidMove(Player p) {
        for(int i=0;i<rows;i++) {
            for(int j=0;j<cols;j++) {
                int x2=i + (p==Player.PLAYER1?1:0);
                int y2=j + (p==Player.PLAYER2?1:0);
                if(isValidCell(i,j) && isValidCell(x2,y2) &&
                   board[i][j]==CellState.EMPTY && board[x2][y2]==CellState.EMPTY) return true;
            }
        }
        return false;
    }

    public long countPieces(Player p) {
        return Arrays.stream(board).flatMap(Arrays::stream)
                .filter(c -> (p==Player.PLAYER1 && c==CellState.P1_MARKED)
                          || (p==Player.PLAYER2 && c==CellState.P2_MARKED))
                .count();
    }

    private Winner isGameOver() {
        boolean empty = Arrays.stream(board).flatMap(Arrays::stream).anyMatch(c -> c==CellState.EMPTY);
        if(!empty) {
            long p1 = countPieces(Player.PLAYER1);
            long p2 = countPieces(Player.PLAYER2);
            if(p1>p2) return Winner.PLAYER1;
            else if(p2>p1) return Winner.PLAYER2;
            else return Winner.DRAW;
        }
        return Winner.NONE;
    }

    private boolean isValidCell(int x, int y) {
        return x>=0 && x<rows && y>=0 && y<cols;
    }

    public CellState[][] getBoard() {
        CellState[][] copy = new CellState[rows][cols];
        for (int i = 0; i < rows; i++) copy[i] = board[i].clone();
        return copy;
    }
    public Player getTurn() { return turn; }
}
