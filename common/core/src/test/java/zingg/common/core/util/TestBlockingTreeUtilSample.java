package zingg.common.core.util;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import zingg.common.client.ZFrame;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.util.ListMap;
import zingg.common.core.hash.HashFunction;

public class TestBlockingTreeUtilSample {

	@Test
	@SuppressWarnings("unchecked")
	public void testCreateBlockingTreeFromSampleSamplesOnce() throws Throwable {
		BlockingTreeUtil<Object, Object, Object, Object, Object> util = mock(BlockingTreeUtil.class, CALLS_REAL_METHODS);
		ZFrame<Object, Object, Object> testData = mock(ZFrame.class);
		ZFrame<Object, Object, Object> sample = mock(ZFrame.class);
		ZFrame<Object, Object, Object> positives = mock(ZFrame.class);
		IArguments args = mock(IArguments.class);
		ListMap<Object, HashFunction<Object, Object, Object, Object>> hashFunctions = new ListMap<>();
		when(testData.sample(false, 0.5)).thenReturn(sample);
		doReturn(null).when(util).createBlockingTree(any(), any(), anyDouble(), anyLong(), any(), any());

		util.createBlockingTreeFromSample(testData, positives, 0.5, -1, args, hashFunctions);

		verify(testData, times(1)).sample(false, 0.5);
		// the sample must be used whole, not sampled again by 0.5
		verify(util).createBlockingTree(eq(sample), eq(positives), eq(1.0), eq(-1L), eq(args), eq(hashFunctions));
		verify(util, never()).createBlockingTree(any(), any(), eq(0.5), anyLong(), any(), any());
	}
}
