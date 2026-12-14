package zingg.spark.core.documenter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataType;

import org.junit.jupiter.api.extension.ExtendWith;

import zingg.common.client.ClientOptions;
import zingg.common.client.ZFrame;
import zingg.common.client.ZinggClientException;
import zingg.common.client.util.IWithSession;
import zingg.common.client.util.WithSession;
import zingg.common.core.documenter.ModelDocumenter;
import zingg.common.core.documenter.TestDocumenterExecutorBase;
import zingg.common.core.executor.Documenter;
import zingg.spark.client.util.SparkDFObjectUtil;
import zingg.spark.core.TestSparkBaseLite;
import zingg.spark.core.context.ZinggSparkContext;
import zingg.spark.core.executor.SparkDocumenter;

@ExtendWith(TestSparkBaseLite.class)
public class TestSparkDocumenterExecutor
        extends TestDocumenterExecutorBase<SparkSession, Dataset<Row>, Row, Column, DataType> {

    public static final Log LOG = LogFactory.getLog(TestSparkDocumenterExecutor.class);

    private final SparkSession sparkSession;
    private final ZinggSparkContext zinggSparkContext;

    public TestSparkDocumenterExecutor(SparkSession sparkSession) throws ZinggClientException {
        this.sparkSession = sparkSession;
        this.zinggSparkContext = new ZinggSparkContext();
        zinggSparkContext.init(sparkSession);
        IWithSession<SparkSession> iWithSession = new WithSession<SparkSession>();
        iWithSession.setSession(sparkSession);
        initialize(new SparkDFObjectUtil(iWithSession), zinggSparkContext);
    }

    @Override
    protected Documenter<SparkSession, Dataset<Row>, Row, Column, DataType> getDocumenter()
            throws Exception, ZinggClientException {
        ZFrame<Dataset<Row>, Row, Column> markedDF = getMarkedRecordsDF();
        ZFrame<Dataset<Row>, Row, Column> unmarkedDF = getUnmarkedRecordsDF();

        // the model documenter gets the in-memory pairs, so no parquet file is read
        SparkDocumenter documenter = new SparkDocumenter(zinggSparkContext) {
            private static final long serialVersionUID = 1L;

            @Override
            public ModelDocumenter<SparkSession, Dataset<Row>, Row, Column, DataType> getModelDocumenter() {
                return new SparkModelDocumenter(getContext(), getArgs(), getClientOptions()) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public ZFrame<Dataset<Row>, Row, Column> getMarkedRecords() {
                        return markedDF;
                    }

                    @Override
                    public ZFrame<Dataset<Row>, Row, Column> getUnmarkedRecords() {
                        return unmarkedDF;
                    }
                };
            }
        };
        documenter.init(docArguments, sparkSession, new ClientOptions());
        return documenter;
    }

    /** Spark writes the docs as local html files */
    @Override
    protected boolean documentExists(String location) {
        return Files.exists(Paths.get(location));
    }

    @Override
    protected void deleteDocument(String location) throws IOException {
        Files.deleteIfExists(Paths.get(location));
    }

    @Override
    protected String readDocument(String location) throws IOException {
        return Files.readString(Paths.get(location));
    }
}
