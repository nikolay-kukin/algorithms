package ru.ya.training.topic_1_2;

import java.util.*;
import java.util.stream.Collectors;

public class FigonInterpreter {
    static class FigonList {
        List<Integer> data;
        int from, to;
        boolean isRoot;

        FigonList(List<Integer> data, int from, int to, boolean isRoot) {
            this.data = data;
            this.from = from;
            this.to = to;
            this.isRoot = isRoot;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = Integer.parseInt(sc.nextLine());

        Map<String, FigonList> lists = new HashMap<>();

        for (int line = 0; line < n; line++) {
            String cmd = sc.nextLine().trim();

            if (cmd.startsWith("List ")) {
                String name = cmd.split(" ")[1];
                if (cmd.contains("new List(")) {
                    String inside = cmd.substring(cmd.indexOf('(') + 1, cmd.indexOf(')'));
                    List<Integer> arr = inside.isEmpty() ? new ArrayList<>() :
                            Arrays.stream(inside.split(","))
                                    .map(Integer::parseInt)
                                    .collect(Collectors.toList());
                    lists.put(name, new FigonList(arr, 1, arr.size(), true));

                } else if (cmd.contains(".subList(")) {
                    String[] parts = cmd.split(" = ");
                    String left = parts[0].split(" ")[1];
                    String right = parts[1];
                    String parentName = right.substring(0, right.indexOf('.'));
                    FigonList parent = lists.get(parentName);

                    String inside = right.substring(right.indexOf('(') + 1, right.indexOf(')'));
                    String[] nums = inside.split(",");
                    int from = Integer.parseInt(nums[0]);
                    int to = Integer.parseInt(nums[1]);

                    lists.put(left, new FigonList(
                            parent.data,
                            parent.from + from - 1,
                            parent.from + to - 1,
                            false
                    ));
                }

            } else if (cmd.contains(".get(")) {
                String name = cmd.substring(0, cmd.indexOf('.'));
                FigonList f = lists.get(name);
                int i = Integer.parseInt(cmd.substring(cmd.indexOf('(') + 1, cmd.indexOf(')')));
                System.out.println(f.data.get(f.from + i - 2));

            } else if (cmd.contains(".set(")) {
                String name = cmd.substring(0, cmd.indexOf('.'));
                FigonList f = lists.get(name);
                String inside = cmd.substring(cmd.indexOf('(') + 1, cmd.indexOf(')'));
                String[] nums = inside.split(",");
                int i = Integer.parseInt(nums[0]);
                int x = Integer.parseInt(nums[1]);
                f.data.set(f.from + i - 2, x);

            } else if (cmd.contains(".add(")) {
                String name = cmd.substring(0, cmd.indexOf('.'));
                FigonList f = lists.get(name);
                int x = Integer.parseInt(cmd.substring(cmd.indexOf('(') + 1, cmd.indexOf(')')));
                if (!f.isRoot)
                    throw new RuntimeException("Cannot add to sublist");
                f.data.add(x);
                f.to++;
            }
        }
    }
}
