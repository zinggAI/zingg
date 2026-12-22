package zingg.common.core.documenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import zingg.common.client.FieldDefinition;
import zingg.common.client.ZFrame;
import zingg.common.client.util.ColName;
import zingg.common.client.util.DFObjectUtil;
import zingg.common.client.arguments.model.Arguments;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.ZinggClientException;
import zingg.common.core.context.Context;
import zingg.common.core.documenter.data.DocumenterPairData;
import zingg.common.core.documenter.model.DocumenterPairRecord;
import zingg.common.core.executor.Documenter;

/**
 * Tests the Documenter executor end to end: running {@link Documenter#execute()}
 * against a prepared model fixture should produce both the model and data documents.
 *
 * Doc locations come from the engine's model helper, and each engine decides how to
 * check and clean them (local files for Spark and Snowflake, folders of part files for
 * enterprise Spark), so nothing here assumes the docs are local files.
 *
 * The labelled pairs come from Java objects (DocumenterPairData), not from parquet files.
 * Each engine makes its ModelDocumenter return getMarkedRecordsDF() and getUnmarkedRecordsDF().
 */
public abstract class TestDocumenterExecutorBase<S, D, R, C, T> {

    public static final Log LOG = LogFactory.getLog(TestDocumenterExecutorBase.class);

    protected Context<S, D, R, C, T> context;
    protected DFObjectUtil<S, D, R, C> dfObjectUtil;
    protected IArguments docArguments = new Arguments();

    public TestDocumenterExecutorBase() {
    }

    public void initialize(DFObjectUtil<S, D, R, C> dfObjectUtil, Context<S, D, R, C, T> context) throws ZinggClientException {
        this.dfObjectUtil = dfObjectUtil;
        this.context = context;
    }

    /** the marked pairs, made in memory */
    protected ZFrame<D, R, C> getMarkedRecordsDF() throws Exception {
        return dfObjectUtil.getDFFromObjectList(DocumenterPairData.getMarkedRecords(), DocumenterPairRecord.class);
    }

    /** the unmarked pairs, made in memory; like ZinggBase.getUnmarkedRecords(), without the marked clusters */
    protected ZFrame<D, R, C> getUnmarkedRecordsDF() throws Exception {
        ZFrame<D, R, C> unmarked = dfObjectUtil.getDFFromObjectList(DocumenterPairData.getUnmarkedRecords(), DocumenterPairRecord.class);
        return unmarked.join(getMarkedRecordsDF(), ColName.CLUSTER_COLUMN, false, "left_anti");
    }

    /**
     * each engine (Spark, etc.) supplies its own initialised executor, whose ModelDocumenter
     * returns getMarkedRecordsDF() and getUnmarkedRecordsDF().
     * ZinggClientException extends Throwable, so "throws Exception" does not cover it.
     */
    protected abstract Documenter<S, D, R, C, T> getDocumenter() throws Exception, ZinggClientException;

    /** true if the engine has a document at this location */
    protected abstract boolean documentExists(String location) throws Exception;

    /** removes the document at this location, if there is one */
    protected abstract void deleteDocument(String location) throws Exception;

    /** returns the content of the document at this location */
    protected abstract String readDocument(String location) throws Exception;

    /** the engine can return a subclass that changes how the test data is supplied */
    protected DocumenterTestArguments getTestArguments() {
        return new DocumenterTestArguments();
    }

    @BeforeEach
    public void setUp() throws ZinggClientException {
        docArguments = getTestArguments().get(getClass());
    }

    /** the number of unmarked rows whose cluster is not in the marked pairs, so they stay after the left_anti join */
    protected long getExpectedUnmarkedCount() {
        Set<String> markedClusters = new HashSet<String>();
        for (DocumenterPairRecord r : DocumenterPairData.getMarkedRecords()) {
            markedClusters.add(r.z_cluster);
        }
        long count = 0;
        for (DocumenterPairRecord r : DocumenterPairData.getUnmarkedRecords()) {
            if (!markedClusters.contains(r.z_cluster)) {
                count++;
            }
        }
        return count;
    }

    @Test
    public void testMarkedAndUnmarkedRecordCounts() throws Exception {
        assertEquals(DocumenterPairData.getMarkedRecords().size(), getMarkedRecordsDF().count(),
                "wrong number of marked records");
        assertEquals(getExpectedUnmarkedCount(), getUnmarkedRecordsDF().count(),
                "wrong number of unmarked records");
    }

    @Test
    public void testExecuteGeneratesModelAndDataDocuments() throws Throwable {
        Documenter<S, D, R, C, T> documenter = getDocumenter();

        String modelDocLocation = documenter.getModelHelper().getZinggModelDocFile(docArguments);
        String dataDocLocation = documenter.getModelHelper().getZinggDataDocFile(docArguments);

        // start clean so a stale doc from a previous run cannot make the test lie
        deleteDocument(modelDocLocation);
        deleteDocument(dataDocLocation);

        try {
            documenter.execute();

            assertTrue(documentExists(modelDocLocation), "model document was not generated");
            assertTrue(documentExists(dataDocLocation), "data document was not generated");

            // the docs must describe the fields, not just exist
            String modelDoc = readDocument(modelDocLocation);
            String dataDoc = readDocument(dataDocLocation);
            // the data document lists every field of the input data
            for (FieldDefinition fd : docArguments.getFieldDefinition()) {
                assertTrue(dataDoc.contains(fd.getFieldName()), "data document is missing field " + fd.getFieldName());
            }
            // the model document shows the columns of the labelled pairs, in upper case
            ZFrame<D, R, C> markedRecords = getMarkedRecordsDF();
            for (String column : markedRecords.columns()) {
                // engines such as Snowflake return column names in upper case
                if (!column.toLowerCase().startsWith(ColName.COL_PREFIX)) {
                    assertTrue(modelDoc.contains(column.toUpperCase()), "model document is missing field " + column);
                }
            }
        } finally {
            // do not leave generated docs behind in the source tree
            deleteDocument(modelDocLocation);
            deleteDocument(dataDocLocation);
        }
    }
}
