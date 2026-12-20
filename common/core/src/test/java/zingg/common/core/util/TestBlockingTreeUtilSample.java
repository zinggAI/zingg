package zingg.common.core.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import zingg.common.client.ZFrame;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.util.ListMap;
import zingg.common.core.block.Block;
import zingg.common.core.block.Canopy;
import zingg.common.core.block.Tree;
import zingg.common.core.hash.HashFunction;

/**
 * Checks which rows and block size the blocking tree is learnt from. Only
 * interfaces are mocked (no class mocks), so this also runs on JDK 21.
 */
public class TestBlockingTreeUtilSample {

	/** Thrown by getBlock so the test stops before the real tree learning. */
	static class Stop extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

	/** Records what getBlock is given, then stops. */
	static class RecordingBlockingTreeUtil extends BlockingTreeUtil<Object, Object, Object, Object, Object> {
		ZFrame<Object, Object, Object> sample;
		long blockSize;

		@Override
		public Block<Object, Object, Object, Object> getBlock(ZFrame<Object, Object, Object> sample,
				ZFrame<Object, Object, Object> positives,
				ListMap<Object, HashFunction<Object, Object, Object, Object>> hashFunctions, long blockSize,
				IArguments arguments) {
			this.sample = sample;
			this.blockSize = blockSize;
			throw new Stop();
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

	RecordingBlockingTreeUtil util;
	ZFrame<Object, Object, Object> testData;
	ZFrame<Object, Object, Object> sample;
	ZFrame<Object, Object, Object> positives;
	IArguments args;

	@BeforeEach
	@SuppressWarnings("unchecked")
	public void setUp() {
		util = new RecordingBlockingTreeUtil();
		testData = mock(ZFrame.class);
		sample = mock(ZFrame.class);
		positives = mock(ZFrame.class);
		args = mock(IArguments.class);
		when(args.getBlockSize()).thenReturn(100L);
		when(testData.cache()).thenReturn(testData);
		when(sample.cache()).thenReturn(sample);
	}

	@Test
	public void testLargeEnoughSampleIsUsedAsBefore() throws Throwable {
		when(testData.sample(false, 0.5)).thenReturn(sample);
		when(sample.count()).thenReturn(20_000L);

		assertThrows(Stop.class, () -> util.createBlockingTree(testData, positives, 0.5, -1, args, new ListMap<>()));

		assertSame(sample, util.sample);
		assertEquals(20, util.blockSize); // 0.001 * 20000
		verify(testData, never()).cache();
	}

	@Test
	public void testTooSmallSampleFallsBackToAllRows() throws Throwable {
		when(testData.sample(false, 0.5)).thenReturn(sample);
		when(sample.count()).thenReturn(5L);
		when(testData.count()).thenReturn(63L);

		assertThrows(Stop.class, () -> util.createBlockingTree(testData, positives, 0.5, -1, args, new ListMap<>()));

		assertSame(testData, util.sample);
		assertEquals(Heuristics.MIN_SIZE, util.blockSize);
	}

	@Test
	public void testSampleOfExactlyBlockSizeFallsBack() throws Throwable {
		when(testData.sample(false, 0.5)).thenReturn(sample);
		when(sample.count()).thenReturn(Heuristics.MIN_SIZE);
		when(testData.count()).thenReturn(63L);

		assertThrows(Stop.class, () -> util.createBlockingTree(testData, positives, 0.5, -1, args, new ListMap<>()));

		assertSame(testData, util.sample);
	}

	@Test
	public void testExplicitBlockSizeIsKeptOnFallback() throws Throwable {
		when(testData.sample(false, 0.5)).thenReturn(sample);
		when(sample.count()).thenReturn(30L);
		when(testData.count()).thenReturn(63L);

		assertThrows(Stop.class, () -> util.createBlockingTree(testData, positives, 0.5, 40, args, new ListMap<>()));

		assertSame(testData, util.sample);
		assertEquals(40, util.blockSize);
	}

	@Test
	public void testNoFallbackWhenAlreadyUsingAllRows() throws Throwable {
		// TrainingDataFinder passes an already sampled frame with fraction 1
		when(testData.sample(false, 1.0)).thenReturn(sample);
		when(sample.count()).thenReturn(5L);

		assertThrows(Stop.class, () -> util.createBlockingTree(testData, positives, 1, -1, args, new ListMap<>()));

		assertSame(sample, util.sample);
		verify(testData, never()).cache();
	}

	@Test
	@SuppressWarnings("unchecked")
	public void testTrainerSamplingIsUnchanged() throws Throwable {
		// the trainer's path samples twice (0.5 then 0.5); kept so models do not change
		ZFrame<Object, Object, Object> sampleOfSample = mock(ZFrame.class);
		when(testData.sample(false, 0.5)).thenReturn(sample);
		when(sample.sample(false, 0.5)).thenReturn(sampleOfSample);
		when(sampleOfSample.cache()).thenReturn(sampleOfSample);
		when(sampleOfSample.count()).thenReturn(20_000L);

		assertThrows(Stop.class,
				() -> util.createBlockingTreeFromSample(testData, positives, 0.5, -1, args, new ListMap<>()));

		verify(testData, times(1)).sample(false, 0.5);
		verify(sample, times(1)).sample(false, 0.5);
		assertSame(sampleOfSample, util.sample);
	}
}
