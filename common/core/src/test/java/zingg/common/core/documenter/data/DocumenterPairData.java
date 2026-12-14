package zingg.common.core.documenter.data;

import java.util.ArrayList;
import java.util.List;

import zingg.common.client.util.ColValues;
import zingg.common.core.documenter.model.DocumenterPairRecord;

/**
 * In-memory training pairs for the documenter tests. They replace the
 * marked and unmarked parquet files under models/100/trainingData.
 *
 * The rows and values are copied from those parquet files. The parquet has no
 * recId and no areacode column, so these fields of DocumenterTestArguments are null.
 */
public class DocumenterPairData {

    private static final String SOURCE = "test";
    private static final double PREDICTION = -1.0;
    private static final double SCORE = 0.0;

    /** 19 labelled pairs: 8 match pairs and 11 non-match pairs. */
    public static List<DocumenterPairRecord> getMarkedRecords() {
        List<DocumenterPairRecord> sample = new ArrayList<DocumenterPairRecord>();
        sample.add(record("1638895363175:0", 1L, 0, " thomas", " georgze", "1", " mcmanus place", " ", " north turarmurra", "3130", " sa", "19630225"));
        sample.add(record("1638895363175:0", 9L, 0, " takeisha", " freeborn", "6", " suttor street", " the groves street", " wentworth falls", "4615", " vic", "19620206"));
        sample.add(record("1638895363175:1", 10L, 0, " emiily", " britten", "8", " kitchener street", " hilltop hostel rowethorpe", " lake heights", "2463", " qld", "19491021"));
        sample.add(record("1638895363175:1", 35L, 0, " erin", " maynard", "14", " wilshire street", " warialda", " little river", "2777", " vic", "19970430"));
        sample.add(record("1638895363175:10", 20L, 0, " annalise", " stephenson", "81", " rose scott circuit", " cordoba manor", " ashfoeld", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:10", 43L, 0, " amber", " held", "24", " lampard circuit", " emerald garden", " golden bay", "2447", " vic", "19510806"));
        sample.add(record("1638895363175:11", 29L, 0, " brooklyn", " naar-cafentas", "210", " duffy street", " tourist park", " berwick", "2481", " nsw", "19840802"));
        sample.add(record("1638895363175:11", 49L, 0, " benjamin", " carbone", "18", " wattle street", " arthella", " orange", "3550", " vic", "19050820"));
        sample.add(record("1638895363175:15", 25L, 0, " briony", " koerbin", "146", " violet grover place", " wybelanah", " mill park", "2446", " nsw", "19210210"));
        sample.add(record("1638895363175:15", 49L, 0, " benjamin", " carbone", "18", " wattle street", " arthella", " orange", "3550", " vic", "19050820"));
        sample.add(record("1638895363175:19", 56L, 1, " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:19", 57L, 1, " kiandra", " cowle", "2", " gatliff place", " rustenubr g sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:2", 11L, 1, " xani", " green", " ", " phill ip avenue", " ", " armidale", "5108", " nsw", "19390410"));
        sample.add(record("1638895363175:2", 12L, 1, " xani", " green", "2", " phillip avenue", " abbey green", " armidale", "5108", " nsw", "19390410"));
        sample.add(record("1638895363175:23", 22L, 0, " kylee", " stephenson", "81", " cordoba manor", " rose scott circuit", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:23", 57L, 0, " kiandra", " cowle", "2", " gatliff place", " rustenubr g sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:27", 18L, 1, " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:27", 21L, 1, " kykee", " turale", "81", " rose scott circuit", " ", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:3", 51L, 1, " matilda", " mestrv", "5", " house circuit", " retirement village", " taringa", "3802", " qld", "19801119"));
        sample.add(record("1638895363175:3", 53L, 1, " matilda", " mestrov", "5", " house circuit", " retirement village", " taringa", "3820", " qld", "19801119"));
        sample.add(record("1638895363175:31", 60L, 1, " nicole", " shadbolt", "46", " schlich s treet", " simpson army barracks", " toowoomba", "3000", " wa", "19030926"));
        sample.add(record("1638895363175:31", 64L, 1, " nicole", " carbone", "46", " schlich street", " simpson army barracks", " toowoomba", "3000", " wa", "19030926"));
        sample.add(record("1638895363175:35", 25L, 0, " briony", " koerbin", "146", " violet grover place", " wybelanah", " mill park", "2446", " nsw", "19210210"));
        sample.add(record("1638895363175:35", 29L, 0, " brooklyn", " naar-cafentas", "210", " duffy street", " tourist park", " berwick", "2481", " nsw", "19840802"));
        sample.add(record("1638895363175:39", 17L, 0, " ", " eglinton", "24", " currie crescent", " woorinyan", " riverwood", "3749", " qld", "19180205"));
        sample.add(record("1638895363175:39", 41L, 0, " ", " held", "24", " lampard circuit", " emerald garden", " golden bay", "2447", " vic", "19510806"));
        sample.add(record("1638895363175:4", 9L, 0, " takeisha", " freeborn", "6", " suttor street", " the groves street", " wentworth falls", "4615", " vic", "19620206"));
        sample.add(record("1638895363175:4", 55L, 0, " tyler", " froud", "8", " burramurra avenue", " kmart p plaza", " san remo", "3670", " sa", "19800916"));
        sample.add(record("1638895363175:43", 56L, 1, " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:43", 58L, 1, " kiandra", " cowle", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:47", 21L, 0, " kykee", " turale", "81", " rose scott circuit", " ", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:47", 56L, 0, " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:51", 18L, 0, " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:51", 56L, 0, " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125"));
        sample.add(record("1638895363175:6", 11L, 1, " xani", " green", " ", " phill ip avenue", " ", " armidale", "5108", " nsw", "19390410"));
        sample.add(record("1638895363175:6", 13L, 1, " xani", " green", "2", " phillip avenue", " abbey green", " armidale", "5108", " nsw", "19390410"));
        sample.add(record("1638895363175:7", 18L, 1, " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101"));
        sample.add(record("1638895363175:7", 22L, 1, " kylee", " stephenson", "81", " cordoba manor", " rose scott circuit", " ashfield", "4226", " vic", "19461101"));
        return sample;
    }

    /**
     * The unmarked parquet has the same 19 pairs as the marked parquet,
     * with z_isMatch set to unknown.
     */
    public static List<DocumenterPairRecord> getUnmarkedRecords() {
        List<DocumenterPairRecord> sample = new ArrayList<DocumenterPairRecord>();
        for (DocumenterPairRecord r : getMarkedRecords()) {
            sample.add(new DocumenterPairRecord(r.z_cluster, r.z_zid, r.z_prediction, r.z_score,
                    ColValues.MATCH_TYPE_UNKNOWN, r.z_zsource, r.recId, r.fname, r.lname, r.stNo,
                    r.add1, r.add2, r.city, r.areacode, r.state, r.dob, r.ssn));
        }
        return sample;
    }

    // recId and areacode are not in the parquet, so they are null.
    private static DocumenterPairRecord record(String cluster, Long zid, Integer isMatch,
            String fname, String lname, String stNo, String add1, String add2, String city,
            String state, String dob, String ssn) {
        return new DocumenterPairRecord(cluster, zid, PREDICTION, SCORE, isMatch, SOURCE,
                null, fname, lname, stNo, add1, add2, city, null, state, dob, ssn);
    }
}
