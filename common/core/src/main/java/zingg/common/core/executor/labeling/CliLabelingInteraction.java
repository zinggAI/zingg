
package zingg.common.core.executor.labeling;

import zingg.common.client.ILabelDataViewHelper;
import zingg.common.client.ZFrame;
import zingg.common.client.ZinggClientException;

public class CliLabelingInteraction<S, D, R, C>
        implements LabelingInteraction<D, R, C> {

    private final ILabelDataViewHelper<S, D, R, C> labelDataViewHelper;
    private final CliInputReader inputReader;

    public CliLabelingInteraction(
            ILabelDataViewHelper<S, D, R, C> labelDataViewHelper,
            CliInputReader inputReader) {

        this.labelDataViewHelper = labelDataViewHelper;
        this.inputReader = inputReader;
    }

    @Override
    public LabelingDecision getDecision(
            ZFrame<D, R, C> records,
            String preMessage,
            String postMessage) throws ZinggClientException {

        labelDataViewHelper.displayRecords(
            records,
            preMessage,
            postMessage
        );

        return inputReader.readDecision();
    }
}
