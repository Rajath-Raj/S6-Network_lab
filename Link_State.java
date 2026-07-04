import java.util.*;

public class LinkState {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of routers: ");
        int n = sc.nextInt();

        int cost[][] = new int[n][n];

        System.out.println("Enter cost matrix:");

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                cost[i][j] = sc.nextInt();
                if (cost[i][j] == 0 && i != j)
                    cost[i][j] = 999;
            }
        }

        System.out.print("Enter source router: ");
        int src = sc.nextInt();

        int dist[] = new int[n];
        boolean visited[] = new boolean[n];

        for (int i = 0; i < n; i++) {
            dist[i] = cost[src][i];
        }

        visited[src] = true;
        dist[src] = 0;

        for (int i = 0; i < n - 1; i++) {

            int min = 999;
            int u = 0;

            for (int j = 0; j < n; j++) {
                if (!visited[j] && dist[j] < min) {
                    min = dist[j];
                    u = j;
                }
            }

            visited[u] = true;

            for (int j = 0; j < n; j++) {
                if (!visited[j] && dist[u] + cost[u][j] < dist[j]) {
                    dist[j] = dist[u] + cost[u][j];
                }
            }
        }

        System.out.println("\nShortest Paths:");

        for (int i = 0; i < n; i++) {
            System.out.println(src + " -> " + i + " = " + dist[i]);
        }
    }
}