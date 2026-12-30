package zingg.common.core.similarity.function;

import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestDoubleSimilarityFunction {


	public TestDoubleSimilarityFunction() throws URISyntaxException {
	}

	@Test
	public void testFirstNumsimFn() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(null, 1d));
	}

	@Test
	public void testFirstNumIsNAN() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(Double.NaN, 1d));
	}

	@Test
	public void testSecondNumsimFn() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(1d, null));
	}

	@Test
	public void testSecondNumIsNAN() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(1d, Double.NaN));
	}
	@Test
	public void testBothNAN() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(Double.NaN, Double.NaN));
	}

	@Test
	public void testBothNull() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(null, null));
	}

	@Test
	public void testBothNotNullNorNAN() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(1d, 1d));
	}

	@Test
	public void testValues0And0() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(1d, simFn.call(0d, 0d));
	}

	@Test
	public void testValues10And9() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(0.95d, simFn.call(10d, 9d), 0.01d);
	}

	@Test
	public void testValues1And8() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		assertEquals(0.3d, simFn.call(1.0, 8d), 0.01d);
	}

	@Test
	public void testNegativeValuesScoreLikePositiveValues() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		//longitudes of New York and Los Angeles
		assertEquals(simFn.call(73.98d, 118.24d), simFn.call(-73.98d, -118.24d));
		assertEquals(0.77d, simFn.call(-73.98d, -118.24d), 0.01d);
	}

	@Test
	public void testOppositeSignsThatCancelOut() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		//1 + first + second is 0 here
		assertEquals(0.1d, simFn.call(-5d, 4d), 0.0001d);
	}

	@Test
	public void testScoreStaysBetweenZeroAndOne() {
		DoubleSimilarityFunction simFn = new DoubleSimilarityFunction();
		double[] values = {-118.24d, -73.98d, -5d, -1d, -0.5d, 0d, 0.5d, 4d, 73.98d, 118.24d};
		for (double first : values) {
			for (double second : values) {
				double score = simFn.call(first, second);
				assertTrue(score >= 0 && score <= 1, "score of " + first + " and " + second + " is " + score);
			}
		}
	}

}
