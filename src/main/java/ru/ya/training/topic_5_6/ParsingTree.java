package ru.ya.training.topic_5_6;

/*
* I. Дерево разбора (не решено так как было лень делать нормальную визуализацию строго как в примере)
*
* Ввод: (a+b+c)*(d-a)
* Вывод:
*            .----[*]----.
*            |           |
*      .----[+]-.     .-[-]-.
*      |        |     |     |
*   .-[+]-.     c     d     a
*   |     |
*   a     b
*
* */

import java.util.*;
import java.io.*;

public class ParsingTree {
    static String s;
    static int pos;

    static abstract class Node {
        int h, w;
        char[][] mat;
        int connectPos;
        int[] rowLeft, rowRight;
    }

    static final int INF = 1_000_000;

    static class Leaf extends Node {
        Leaf(char c) {
            h = 1;
            w = 1;
            mat = new char[1][1];
            mat[0][0] = c;
            connectPos = 0;
            rowLeft = new int[]{0};
            rowRight = new int[]{0};
        }
    }

    static class OpNode extends Node {
        OpNode(Node L, Node R, char op) {
            int h1 = L.h, h2 = R.h, maxh = Math.max(h1, h2);
            int minGap = 5; // минимальное расстояние между поддеревьями!

            // минимальный безопасный сдвиг
            int shift = 1;
            for (int r = 0; r < maxh; r++) {
                int rl = (r < h1) ? L.rowRight[r] : -INF;
                int rr = (r < h2) ? R.rowLeft[r] : INF;
                if (rl != -INF && rr != INF) {
                    shift = Math.max(shift, rl - rr + minGap + 1);
                }
            }
            if (shift < minGap) {
                shift = minGap;
            }

            int leftOffset = 0;
            int rightOffset = shift;

            // позиции подключения
            int gl = leftOffset + L.connectPos;
            int gr = rightOffset + R.connectPos;

            // расстояние между подключениями
            if (gr - gl < 6) {
                shift += (6 - (gr - gl));
                rightOffset = shift;
                gr = rightOffset + R.connectPos;
            }

            // размеры матрицы
            h = maxh + 2;
            w = Math.max(L.w, rightOffset + R.w);
            if (w < 3) w = 3;
            mat = new char[h][w];
            for (int i = 0; i < h; i++) Arrays.fill(mat[i], ' ');

            // копирование поддеревьев
            for (int r = 0; r < L.h; r++)
                for (int c = 0; c < L.w; c++)
                    if (L.mat[r][c] != ' ')
                        mat[2 + r][leftOffset + c] = L.mat[r][c];

            for (int r = 0; r < R.h; r++)
                for (int c = 0; c < R.w; c++)
                    if (R.mat[r][c] != ' ')
                        mat[2 + r][rightOffset + c] = R.mat[r][c];

            gl = leftOffset + L.connectPos;
            gr = rightOffset + R.connectPos;

            // центр оператора
            int center = (gl + gr) / 2;
            int leftB = center - 1, mid = center, rightB = center + 1;

            // верхний уровень
            mat[0][gl] = '.';
            mat[0][gr] = '.';
            mat[0][leftB] = '[';
            mat[0][mid] = op;
            mat[0][rightB] = ']';
            for (int c = gl + 1; c < leftB; c++) mat[0][c] = '-';
            for (int c = rightB + 1; c < gr; c++) mat[0][c] = '-';
            mat[1][gl] = '|';
            mat[1][gr] = '|';

            connectPos = mid;

            w = mat[0].length;
            rowLeft = new int[h];
            rowRight = new int[h];
            for (int r = 0; r < h; r++) {
                int lf = INF, rg = -INF;
                for (int c = 0; c < w; c++) {
                    if (mat[r][c] != ' ') {
                        lf = Math.min(lf, c);
                        rg = Math.max(rg, c);
                    }
                }
                rowLeft[r] = lf;
                rowRight[r] = rg;
            }
        }
    }

    // ---------- Парсер ----------
    static Node parseExpression() {
        Node left = parseTerm();
        while (true) {
            skipSpaces();
            if (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                char op = s.charAt(pos++);
                Node right = parseTerm();
                left = new OpNode(left, right, op);
            } else break;
        }
        return left;
    }

    static Node parseTerm() {
        Node left = parseFactor();
        while (true) {
            skipSpaces();
            if (pos < s.length() && (s.charAt(pos) == '*' || s.charAt(pos) == '/')) {
                char op = s.charAt(pos++);
                Node right = parseFactor();
                left = new OpNode(left, right, op);
            } else break;
        }
        return left;
    }

    static Node parseFactor() {
        skipSpaces();
        Node base = parseElement();
        skipSpaces();
        if (pos < s.length() && s.charAt(pos) == '^') {
            pos++;
            Node right = parseFactor();
            return new OpNode(base, right, '^');
        }
        return base;
    }

    static Node parseElement() {
        skipSpaces();
        if (pos < s.length() && s.charAt(pos) == '(') {
            pos++;
            Node inside = parseExpression();
            skipSpaces();
            if (pos < s.length() && s.charAt(pos) == ')') pos++;
            return inside;
        } else {
            if (pos < s.length()) return new Leaf(s.charAt(pos++));
            return new Leaf(' ');
        }
    }

    static void skipSpaces() {
        while (pos < s.length() && s.charAt(pos) == ' ') pos++;
    }

    static void printNode(Node root) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < root.h; r++) {
            int last = root.w - 1;
            while (last >= 0 && root.mat[r][last] == ' ') last--;
            sb.append(last < 0 ? "" : new String(root.mat[r], 0, last + 1)).append("\n");
        }
        System.out.print(sb);
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        s = br.readLine().trim();
        pos = 0;
        Node root = parseExpression();
        printNode(root);
    }
}