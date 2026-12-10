package zingg.common.core.executor;
import java.util.Scanner;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import zingg.common.client.ILabelDataViewHelper;
import zingg.common.client.ITrainingDataModel;
import zingg.common.client.ZFrame;
import zingg.common.client.ZinggClientException;
import zingg.common.client.cols.ZidAndFieldDefSelector;
import zingg.common.client.options.ZinggOptions;
import zingg.common.client.util.ColName;
import zingg.common.client.util.DFObjectUtil;
import zingg.common.core.preprocess.IPreprocessors;
import zingg.common.core.util.LabellerUtil;
import zingg.common.core.executor.labeling.CliInputReader;
import zingg.common.core.executor.labeling.CliLabelingInteraction;
import zingg.common.core.executor.labeling.LabelingInteraction;
import zingg.common.core.executor.labeling.LabelingProcessor;

public abstract class Labeller<S,D,R,C,T> extends ZinggBase<S,D,R,C,T> implements IPreprocessors<S,D,R,C,T> {

	public static final Integer QUIT_LABELING = 9;
	public static final Integer INCREMENT = 1;
	private static final long serialVersionUID = 1L;
	protected static String name = "zingg.common.core.executor.Labeller";
	public static final Log LOG = LogFactory.getLog(Labeller.class);
	protected ITrainingDataModel<S, D, R, C> trainingDataModel;
	protected ILabelDataViewHelper<S, D, R, C> labelDataViewHelper;
	private CliInputReader cliInputReader;
	public Labeller() {
		setZinggOption(ZinggOptions.LABEL);
	}

	public void execute() throws ZinggClientException {
		try {
			LabellerUtil<D, R, C> labellerUtil = new LabellerUtil<D, R, C>();
			LOG.info("Reading inputs for labelling phase ...");
			getTrainingDataModel().setMarkedRecordsStat(getMarkedRecords());
			ZFrame<D,R,C>  unmarkedRecords = getUnmarkedRecords();
			ZFrame<D, R, C> preprocessedUnmarkedRecords = preprocess(unmarkedRecords);
			ZFrame<D,R,C>  updatedLabelledRecords = processRecordsCli(preprocessedUnmarkedRecords);
			//only post processing if there are labelled records
			if(updatedLabelledRecords != null){
				ZFrame<D, R, C> postProcessedLabelledRecords = labellerUtil.postProcessLabel(updatedLabelledRecords, unmarkedRecords);
				getTrainingDataModel().writeLabelledOutput(postProcessedLabelledRecords,args);
			}
			LOG.info("Finished labelling phase");
		} catch (Exception e) {
			throw new ZinggClientException("Error in labelling phase ", e);
		}
	}

	
	public ZFrame<D,R,C> getUnmarkedRecords() {
		ZFrame<D,R,C> unmarkedRecords = null;
		ZFrame<D,R,C> markedRecords = null;
		try {
			unmarkedRecords = getPipeUtil().read(false, false, getModelHelper().getTrainingDataUnmarkedPipe(args));
			try {
				markedRecords = getPipeUtil().read(false, false, getModelHelper().getTrainingDataMarkedPipe(args));
			} catch (Exception e) {
				LOG.warn("No record has been marked yet");
			} catch (ZinggClientException zce) {
					LOG.warn("No record has been marked yet");
			}			
			if (markedRecords != null ) {
				unmarkedRecords = unmarkedRecords.join(markedRecords,ColName.CLUSTER_COLUMN, false,
						"left_anti");
				getTrainingDataModel().setMarkedRecordsStat(markedRecords);
			} 
		} catch (Exception e) {
			LOG.warn("No unmarked record for labelling");
		} catch (ZinggClientException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		return unmarkedRecords;
	}

	public ZFrame<D, R, C> processRecordsCli(ZFrame<D, R, C> lines)
        throws ZinggClientException {

    LOG.info("Processing Records for CLI Labelling");

    if (lines == null || lines.count() == 0) {
        LOG.info("It seems there are no unmarked records at this moment. "
                + "Please run findTrainingData job to build some pairs "
                + "to be labelled and then run this labeler.");
        return null;
    }

	// We need this selector because SnowFrame cannot reliably handle
	// row.getAs with column names when the row and DataFrame structures
	// are not aligned.
    ZidAndFieldDefSelector selector =
            new ZidAndFieldDefSelector(
                    args.getFieldDefinition(),
                    false,
                    args.getShowConcise());

    LabelingInteraction<D, R, C> interaction =
            new CliLabelingInteraction<>(
                    getLabelDataViewHelper(),
                    getCliInputReader());

    LabelingProcessor<S, D, R, C> processor =
            new LabelingProcessor<>(
                    getTrainingDataModel(),
                    getLabelDataViewHelper(),
                    interaction);

    return processor.process(lines, selector.getCols());
}

	protected String readCliToken() {
	return getCliInputReader().readToken();
	}

	protected int displayRecordsAndGetUserInput(ZFrame<D,R,C> records, String preMessage, String postMessage) throws ZinggClientException {
		getLabelDataViewHelper().displayRecords(records, preMessage, postMessage);
		int selection = readCliInput();
		return selection;
	}


	int readCliInput() {
    return getCliInputReader().readDecision().getValue();
	}

	private CliInputReader getCliInputReader() {
		if (cliInputReader == null) {
			cliInputReader = new CliInputReader(new Scanner(System.in));
		}
		return cliInputReader;
	}

	@Override
	public ITrainingDataModel<S, D, R, C> getTrainingDataModel() {	
		if (trainingDataModel==null) {
			this.trainingDataModel = new TrainingDataModel<S, D, R, C, T>(getContext(), getClientOptions());
		}
		return trainingDataModel;
    }

	public void setTrainingDataModel(ITrainingDataModel<S, D, R, C> trainingDataModel) {
		this.trainingDataModel = trainingDataModel;
	}

	
	public ILabelDataViewHelper<S, D, R, C> getLabelDataViewHelper() {
		if(labelDataViewHelper==null) {
			labelDataViewHelper = new LabelDataViewHelper<S,D,R,C,T>(getContext(), getClientOptions());
			labelDataViewHelper.initVerticalDisplayUtility(getDfObjectUtil());
		}
    	return labelDataViewHelper;
    }

	public void setLabelDataViewHelper(ILabelDataViewHelper<S, D, R, C> labelDataViewHelper) {
		this.labelDataViewHelper = labelDataViewHelper;
	}

	protected abstract DFObjectUtil<S, D, R, C> getDfObjectUtil();
}


