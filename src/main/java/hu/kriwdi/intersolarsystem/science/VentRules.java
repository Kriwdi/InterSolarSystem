package hu.kriwdi.intersolarsystem.science;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The vent drone's run, shared by the server (how many crawlers there are) and the first-person screen. The ducts are
 * a maze on a grid (a recursive backtracker, then a few extra openings so it loops), the drone goes in at the panel
 * in a corner; crawlers nest in the far dead ends. The drone has a battery that drains as it moves and shoots, and
 * three hits of armour; it must clear every crawler and come back out of the panel.
 */
public final class VentRules {
	public static final int SIZE = 13;
	public static final int BATTERY = 2400;
	public static final int ARMOUR = 3;
	/** Wall = 1, duct = 0. Cells at odd coordinates are rooms of the maze. */
	public static final int WALL = 1;

	private VentRules() {
	}

	public static int[][] maze(long seed) {
		int[][] m = new int[SIZE][SIZE];
		for (int[] row : m) {
			java.util.Arrays.fill(row, WALL);
		}
		Random r = new Random(seed ^ 0xD0C7L);
		ArrayDeque<int[]> stack = new ArrayDeque<>();
		m[1][1] = 0;
		stack.push(new int[] {1, 1});
		int[][] dirs = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}};
		while (!stack.isEmpty()) {
			int[] c = stack.peek();
			List<int[]> open = new ArrayList<>();
			for (int[] d : dirs) {
				int nx = c[0] + d[0];
				int ny = c[1] + d[1];
				if (nx > 0 && ny > 0 && nx < SIZE - 1 && ny < SIZE - 1 && m[ny][nx] == WALL) {
					open.add(d);
				}
			}
			if (open.isEmpty()) {
				stack.pop();
				continue;
			}
			int[] d = open.get(r.nextInt(open.size()));
			m[c[1] + d[1] / 2][c[0] + d[0] / 2] = 0;
			m[c[1] + d[1]][c[0] + d[0]] = 0;
			stack.push(new int[] {c[0] + d[0], c[1] + d[1]});
		}
		// Loops: knock out a few inner walls between two ducts.
		for (int i = 0; i < SIZE; i++) {
			int x = 1 + r.nextInt(SIZE - 2);
			int y = 1 + r.nextInt(SIZE - 2);
			if (m[y][x] == WALL && (x % 2 == 1 ^ y % 2 == 1)) {
				m[y][x] = 0;
			}
		}
		return m;
	}

	/** Crawlers for this run: more the further out the ship is (0: inner .. 4: deep space). */
	public static int crawlers(long seed, int region) {
		return 3 + Math.min(4, region) + new Random(seed ^ 0xC4A1L).nextInt(2);
	}

	/** The crawlers' cells (x, y), the furthest dead ends first, never at the panel. */
	public static List<int[]> nests(long seed, int count) {
		int[][] m = maze(seed);
		int[][] dist = distances(m, 1, 1);
		List<int[]> cells = new ArrayList<>();
		for (int y = 1; y < SIZE - 1; y++) {
			for (int x = 1; x < SIZE - 1; x++) {
				if (m[y][x] == 0 && dist[y][x] > 4) {
					cells.add(new int[] {x, y, dist[y][x]});
				}
			}
		}
		cells.sort((a, b) -> Integer.compare(b[2], a[2]));
		Random r = new Random(seed ^ 0x4E57L);
		List<int[]> out = new ArrayList<>();
		for (int[] c : cells) {
			if (out.size() >= count) {
				break;
			}
			boolean near = out.stream().anyMatch(o -> Math.abs(o[0] - c[0]) + Math.abs(o[1] - c[1]) < 3);
			if (!near || r.nextInt(4) == 0) {
				out.add(new int[] {c[0], c[1]});
			}
		}
		return out;
	}

	/** Steps from (sx, sy) to every duct cell (-1: unreachable). */
	public static int[][] distances(int[][] m, int sx, int sy) {
		int[][] d = new int[SIZE][SIZE];
		for (int[] row : d) {
			java.util.Arrays.fill(row, -1);
		}
		ArrayDeque<int[]> q = new ArrayDeque<>();
		d[sy][sx] = 0;
		q.add(new int[] {sx, sy});
		while (!q.isEmpty()) {
			int[] c = q.poll();
			for (int[] dd : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				int nx = c[0] + dd[0];
				int ny = c[1] + dd[1];
				if (m[ny][nx] == 0 && d[ny][nx] < 0) {
					d[ny][nx] = d[c[1]][c[0]] + 1;
					q.add(new int[] {nx, ny});
				}
			}
		}
		return d;
	}

	/** Cleared: every crawler down and the drone back out of the panel with armour left. */
	public static boolean cleared(long seed, int region, int killed, boolean out, int armour) {
		return killed >= crawlers(seed, region) && out && armour > 0;
	}
}
