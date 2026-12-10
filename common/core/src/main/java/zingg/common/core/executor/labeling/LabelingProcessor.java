
package zingg.common.core.executor.labeling;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import zingg.common.client.ITrainingDataModel;
import zingg.common.client.ILabelDataViewHelper;
import zingg.common.client.ZFrame;
import zingg.common.client.ZinggClientException;

public class LabelingProcessor<S, D, R, C> {

    private static final Log LOG = LogFactory.getLog(LabelingProcessor.class);

    private static final int INCREMENT = 1;

    private final ITrainingDataModel<S, D, R, C> trainingDataModel;
    private final ILabelDataViewHelper<S, D, R, C> labelDataViewHelper;
    private final LabelingInteraction<D, R, C> interaction;

    public LabelingProcessor(
            ITrainingDataModel<S, D, R, C> trainingDataModel,
            ILabelDataViewHelper<S, D, R, C> labelDataViewHelper,
            LabelingInteraction<D, R, C> interaction) {

        this.trainingDataModel = trainingDataModel;
        this.labelDataViewHelper = labelDataViewHelper;
        this.interaction = interaction;
    }

    public ZFrame<D, R, C> process(
        ZFrame<D, R, C> lines,
        String[] displayColumns) throws ZinggClientException {

        if (lines == null || lines.count() == 0) {
            return null;
        }

        printMarkedRecordsStat();

        lines = lines.cache();

        ZFrame<D, R, C> clusterIdFrame =
                labelDataViewHelper.getClusterIdsFrame(lines);

        List<R> clusterIds =
                labelDataViewHelper.getClusterIds(clusterIdFrame);

        ZFrame<D, R, C> updatedRecords = null;

        try {
            int totalPairs = clusterIds.size();

            for (int index = 0; index < totalPairs; index++) {

                ZFrame<D, R, C> currentPair =
                        labelDataViewHelper.getCurrentPair(
                                lines, index, clusterIds, clusterIdFrame);

                double score = labelDataViewHelper.getScore(currentPair);
                double prediction =
                        labelDataViewHelper.getPrediction(currentPair);

                String preMessage =
                        labelDataViewHelper.getMsg1(index, totalPairs);

                String postMessage =
                        labelDataViewHelper.getMsg2(prediction, score);

                LabelingDecision decision = interaction.getDecision(
                        currentPair.select(displayColumns),
                        preMessage,
                        postMessage);

                trainingDataModel.updateLabellerStat(
                    decision.getValue(), INCREMENT);

                printMarkedRecordsStat();

                if (decision == LabelingDecision.QUIT) {
                    LOG.info("User has quit in the middle. Updating the records.");
                    break;
                }

                updatedRecords = trainingDataModel.updateRecords(
                        decision.getValue(), currentPair, updatedRecords);
            }

            LOG.warn("Processing finished.");
            return updatedRecords;

        } catch (Exception e) {
            LOG.warn("Labelling error has occurred " + e.getMessage());
            throw new ZinggClientException(
                    "An error has occurred while Labelling.", e);
        }
    }

    private void printMarkedRecordsStat() {
        labelDataViewHelper.printMarkedRecordsStat(
                trainingDataModel.getPositivePairsCount(),
                trainingDataModel.getNegativePairsCount(),
                trainingDataModel.getNotSurePairsCount(),
                trainingDataModel.getTotalCount());
    }
}
