package zingg.common.core.documenter;

import java.util.ArrayList;
import java.util.List;

import zingg.common.client.FieldDefinition;
import zingg.common.client.IMatchType;
import zingg.common.client.MatchTypes;
import zingg.common.client.ZinggClientException;
import zingg.common.client.arguments.model.Arguments;
import zingg.common.client.arguments.model.IArguments;
import zingg.common.client.pipe.FilePipe;
import zingg.common.client.pipe.Pipe;

/**
 * Builds the arguments for the documenter tests in code.
 * Resources are looked up from the classpath root of the given test class, so each
 * engine module uses its own copy of the model fixture and test csv.
 * An engine that does not read csv files can extend this class and override getDataPipe.
 */
public class DocumenterTestArguments {

    private static final String MODEL_ID = "100";
    private static final String DATA_SCHEMA = "recId string, fname string, lname string, stNo string, add1 string, "
            + "add2 string, city string, state string, areacode string, dob string, ssn string";

    public IArguments get(Class<?> testClass) throws ZinggClientException {
        Arguments args = new Arguments();
        args.setModelId(MODEL_ID);
        args.setZinggDir(testClass.getClassLoader().getResource("models").getFile());
        args.setNumPartitions(4);
        args.setLabelDataSampleSize(0.5f);
        args.setFieldDefinition(getFieldDefinitions());
        args.setData(new Pipe[] { getDataPipe(testClass) });
        return args;
    }

    private static List<FieldDefinition> getFieldDefinitions() {
        List<FieldDefinition> fds = new ArrayList<FieldDefinition>();
        fds.add(field("recId", MatchTypes.DONT_USE));
        fds.add(field("fname", MatchTypes.FUZZY));
        fds.add(field("lname", MatchTypes.FUZZY));
        fds.add(field("stNo", MatchTypes.EXACT));
        fds.add(field("add1", MatchTypes.FUZZY));
        fds.add(field("add2", MatchTypes.FUZZY));
        fds.add(field("city", MatchTypes.FUZZY));
        fds.add(field("areacode", MatchTypes.EXACT));
        fds.add(field("state", MatchTypes.FUZZY));
        fds.add(field("dob", MatchTypes.FUZZY));
        fds.add(field("ssn", MatchTypes.FUZZY));
        return fds;
    }

    @SuppressWarnings("rawtypes")
    protected Pipe getDataPipe(Class<?> testClass) throws ZinggClientException {
        Pipe dataPipe = new Pipe();
        dataPipe.setName("test");
        dataPipe.setFormat("csv");
        dataPipe.setProp(FilePipe.PATH, testClass.getClassLoader().getResource("documenter/test.csv").getFile());
        dataPipe.setProp(FilePipe.DELIMITER, ",");
        dataPipe.setProp(FilePipe.HEADER, "false");
        dataPipe.setSchema(DATA_SCHEMA);
        return dataPipe;
    }

    private static FieldDefinition field(String name, IMatchType matchType) {
        FieldDefinition fd = new FieldDefinition();
        fd.setFieldName(name);
        fd.setFields(name);
        fd.setDataType("string");
        fd.setMatchTypeInternal(matchType);
        return fd;
    }
}
