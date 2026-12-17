package zingg.common.core.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import zingg.common.client.ZFrame;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.util.ListMap;
import zingg.common.core.block.Block;
import zingg.common.core.block.Canopy;
import zingg.common.core.block.Tree;
import zingg.common.core.hash.HashFunction;

public class TestBlockingTreeUtilSample {

	/**
	 * Records the arguments createBlockingTree is called with. A plain subclass
	 * (not a Mockito spy of the class) so the test also runs on JDK 21, where the
	 * inline mock maker bundled with Mockito 5.2.0 cannot instrument classes.
	 */
	static class RecordingBlockingTreeUtil extends BlockingTreeUtil<Object, Object, Object, Object, Object> {
		int calls;
		ZFrame<Object, Object, Object> testData;
		double sampleFraction;

		@Override
		public Tree<Canopy<Object>> createBlockingTree(ZFrame<Object, Object, Object> testData,
				ZFrame<Object, Object, Object> positives, double sampleFraction, long blockSize,
				IArguments args, ListMap<Object, HashFunction<Object, Object, Object, Object>> hashFunctions) {
			calls++;
			this.testData = testData;
			this.sampleFraction = sampleFraction;
			return null;
		}

		@Override
		public Block<Object, Object, Object, Object> getBlock(ZFrame<Object, Object, Object> sample,
				ZFrame<Object, Object, Object> positives,
				ListMap<Object, HashFunction<Object, Object, Object, Object>> hashFunctions, long blockSize,
				IArguments arguments) {
			throw new UnsupportedOperationException();
		}

		@Override
		public ZFrame<Object, Object, Object> getTreeDF(byte[] tree) {
			throw new UnsupportedOperationException();
		}

		@Override
		public ZFrame<Object, Object, Object> getBlockHashes(ZFrame<Object, Object, Object> testData,
				Tree<Canopy<Object>> tree) {
			throw new UnsupportedOperationException();
		}
	}

	@Test
	@SuppressWarnings("unchecked")
	public void testCreateBlockingTreeFromSampleSamplesOnce() throws Throwable {
		RecordingBlockingTreeUtil util = new RecordingBlockingTreeUtil();
		ZFrame<Object, Object, Object> testData = mock(ZFrame.class);
		ZFrame<Object, Object, Object> sample = mock(ZFrame.class);
		ZFrame<Object, Object, Object> positives = mock(ZFrame.class);
		IArguments args = mock(IArguments.class);
		when(testData.sample(false, 0.5)).thenReturn(sample);

		util.createBlockingTreeFromSample(testData, positives, 0.5, -1, args, new ListMap<>());

		verify(testData, times(1)).sample(false, 0.5);
		assertEquals(1, util.calls);
		assertSame(sample, util.testData);
		// the sample must be used whole, not sampled again by 0.5
		assertEquals(1.0, util.sampleFraction);
	}
}
