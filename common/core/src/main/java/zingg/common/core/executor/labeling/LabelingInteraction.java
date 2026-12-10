
package zingg.common.core.executor.labeling;

import zingg.common.client.ZFrame;
import zingg.common.client.ZinggClientException;

public interface LabelingInteraction<D, R, C> {

    LabelingDecision getDecision(
        ZFrame<D, R, C> records,
        String preMessage,
        String postMessage
    ) throws ZinggClientException;

}
