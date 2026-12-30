package zingg.spark.core.executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import zingg.common.client.ClientOptions;
import zingg.common.client.ZinggClientException;
import zingg.common.client.arguments.ArgumentServiceImpl;
import zingg.common.client.arguments.model.Arguments;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.pipe.Pipe;
import zingg.common.client.util.ColName;
import zingg.spark.core.TestSparkBaseHeavy;
import zingg.spark.core.context.ZinggSparkContext;

/**
 * Trains and matches shops with latitudes and longitudes on both sides of zero.
 * Every shop is in the data twice, with ids like 12-a and 12-b, and the same shop name is used in many cities.
 */
@ExtendWith(TestSparkBaseHeavy.class)
public class TestSparkNegativeNumbers {

	private static final String CONFIG_FILE = "zingg/spark/core/executor/negativenumbers/config.json";
	private static final double MAX_LONGITUDE_GAP = 90;

	private final SparkSession sparkSession;

	@TempDir
	Path zinggDir;

	public TestSparkNegativeNumbers(SparkSession sparkSession) {
		this.sparkSession = sparkSession;
	}

	@Test
	public void testFarApartShopsDoNotMatch() throws Exception, ZinggClientException {
		ZinggSparkContext context = new ZinggSparkContext();
		context.init(sparkSession);
		IArguments args = getArguments();

		SparkTrainer trainer = new SparkTrainer(context);
		trainer.init(args, sparkSession, new ClientOptions());
		trainer.execute();

		SparkMatcher matcher = new SparkMatcher(context);
		matcher.init(args, sparkSession, new ClientOptions());
		matcher.execute();

		Dataset<Row> output = matcher.getOutput().df();
		List<Row> rows = output.select(ColName.CLUSTER_COLUMN, "id", "longitude").collectAsList();
		Map<String, Set<Object>> clustersByShop = new HashMap<>();
		Map<Object, List<Row>> rowsByCluster = new HashMap<>();
		for (Row row : rows) {
			String shop = row.getString(1).split("-")[0];
			clustersByShop.computeIfAbsent(shop, k -> new HashSet<>()).add(row.get(0));
			rowsByCluster.computeIfAbsent(row.get(0), k -> new ArrayList<>()).add(row);
		}

		assertEquals(35, clustersByShop.size());
		clustersByShop.forEach((shop, clusters) ->
			assertEquals(1, clusters.size(), "both copies of shop " + shop + " should be in one cluster"));
		for (List<Row> cluster : rowsByCluster.values()) {
			DoubleSummaryStatistics longitude = cluster.stream().mapToDouble(r -> r.getDouble(2)).summaryStatistics();
			assertTrue(longitude.getMax() - longitude.getMin() < MAX_LONGITUDE_GAP,
				"shops on different sides of the world are in one cluster " + cluster);
		}
	}

	private IArguments getArguments() throws Exception, ZinggClientException {
		IArguments args = new ArgumentServiceImpl<Arguments>(Arguments.class).loadArguments(getPath(CONFIG_FILE));
		for (Pipe<?, ?, ?> pipe : args.getTrainingSamples()) {
			pipe.setProp("path", getPath(pipe.get("path")));
		}
		for (Pipe<?, ?, ?> pipe : args.getData()) {
			pipe.setProp("path", getPath(pipe.get("path")));
		}
		args.setZinggDir(zinggDir.toString());
		return args;
	}

	private String getPath(String resource) {
		return getClass().getClassLoader().getResource(resource).getFile();
	}

}
