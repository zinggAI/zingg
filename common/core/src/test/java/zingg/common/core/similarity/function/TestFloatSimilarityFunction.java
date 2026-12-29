package zingg.common.core.similarity.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TestFloatSimilarityFunction {

	private final FloatSimilarityFunction simFn = new FloatSimilarityFunction();

	@Test
	public void testNullAndNaN() {
		assertEquals(1d, simFn.call(null, 1f));
		assertEquals(1d, simFn.call(1f, null));
		assertEquals(1d, simFn.call(Float.NaN, 1f));
		assertEquals(1d, simFn.call(1f, Float.NaN));
	}

	@Test
	public void testPositiveValues() {
		assertEquals(0.95d, simFn.call(10f, 9f), 0.01d);
		assertEquals(0.3d, simFn.call(1f, 8f), 0.01d);
	}

	@Test
	public void testNegativeValuesScoreLikePositiveValues() {
		assertEquals(simFn.call(73.98f, 118.24f), simFn.call(-73.98f, -118.24f));
	}

	@Test
	public void testScoreStaysBetweenZeroAndOne() {
		float[] values = {-118.24f, -73.98f, -5f, -1f, -0.5f, 0f, 0.5f, 4f, 73.98f, 118.24f};
		for (float first : values) {
			for (float second : values) {
				double score = simFn.call(first, second);
				assertTrue(score >= 0 && score <= 1, "score of " + first + " and " + second + " is " + score);
			}
		}
	}

}
