package hu.kriwdi.intersolarsystem.ruins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.util.RandomSource;

class ElderVaultsTest {
	@Test
	void pressIsItsOwnInverse() {
		for (boolean diagonal : new boolean[] {false, true}) {
			for (int i = 0; i < 9; i++) {
				int start = 0b101_010_110;
				assertEquals(start, ElderVaults.press(ElderVaults.press(start, i, diagonal), i, diagonal));
			}
		}
	}

	@Test
	void centrePressFlipsTheCross() {
		assertEquals(0b010_111_010, ElderVaults.press(0, 4, false));
		assertEquals(0b111_111_111, ElderVaults.press(0, 4, true));
	}

	@Test
	void everyBalanceCanBeLevelled() {
		RandomSource r = RandomSource.create(42);
		for (int n : new int[] {5, 7}) {
			for (int k = 0; k < 300; k++) {
				ElderVaults.State s = new ElderVaults.State();
				ElderVaults.balance(s, n, r);
				boolean found = false;
				for (int mask = 0; mask < (1 << n) && !found; mask++) {
					for (int i = 0; i < n; i++) {
						s.side[i] = (mask & (1 << i)) != 0 ? 1 : -1;
					}
					found = ElderVaults.torque(s) == 0;
				}
				assertTrue(found, "balance " + k + " of " + n + " masses has no level solution");
				for (int i = 0; i < n; i++) {
					assertTrue(s.mass[i] >= 1 && s.mass[i] <= 12 && s.arm[i] >= 1 && s.arm[i] <= 4);
				}
			}
		}
	}
}
