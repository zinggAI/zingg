package zingg.common.core.documenter.data;

import java.util.ArrayList;
import java.util.List;

import zingg.common.client.util.ColValues;
import zingg.common.core.documenter.model.DocumenterPairRecord;

/**
 * In-memory training pairs for the documenter tests. They replace the
 * marked and unmarked parquet files under models/100/trainingData.
 *
 * Each record is one row of documenter/test.csv; z_zid is the row number (from 0).
 * The pairs and labels come from the old marked and unmarked parquet files.
 */
public class DocumenterPairData {

    private static final String SOURCE = "test";
    private static final double PREDICTION = -1.0;
    private static final double SCORE = 0.0;

    /** the first 16 pairs (32 rows) are marked; the last 3 pairs are not marked yet */
    private static final int MARKED_ROWS = 32;

    /** 16 labelled pairs: 6 match pairs and 10 non-match pairs. */
    public static List<DocumenterPairRecord> getMarkedRecords() {
        return new ArrayList<DocumenterPairRecord>(getAllPairs().subList(0, MARKED_ROWS));
    }

    /** the 19 pairs of the old marked parquet: 8 match pairs and 11 non-match pairs */
    private static List<DocumenterPairRecord> getAllPairs() {
        List<DocumenterPairRecord> sample = new ArrayList<DocumenterPairRecord>();
        sample.add(record("1638895363175:0", 1L, 0, "rec-1021-dup-0", " thomas", " georgze", "1", " mcmanus place", " ", " north turarmurra", "3130", " sa", "19630225", "5460534"));
        sample.add(record("1638895363175:0", 9L, 0, "rec-1024-org", " takeisha", " freeborn", "6", " suttor street", " the groves street", " wentworth falls", "4615", " vic", "19620206", "8111362"));
        sample.add(record("1638895363175:1", 10L, 0, "rec-1025-org", " emiily", " britten", "8", " kitchener street", " hilltop hostel rowethorpe", " lake heights", "2463", " qld", "19491021", "9588775"));
        sample.add(record("1638895363175:1", 35L, 0, "rec-1034-org", " erin", " maynard", "14", " wilshire street", " warialda", " little river", "2777", " vic", "19970430", "7429462"));
        sample.add(record("1638895363175:10", 20L, 0, "rec-1029-dup-2", " annalise", " stephenson", "81", " rose scott circuit", " cordoba manor", " ashfoeld", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:10", 43L, 0, "rec-1036-org", " amber", " held", "24", " lampard circuit", " emerald garden", " golden bay", "2447", " vic", "19510806", "3710651"));
        sample.add(record("1638895363175:11", 29L, 0, "rec-1032-org", " brooklyn", " naar-cafentas", "210", " duffy street", " tourist park", " berwick", "2481", " nsw", "19840802", "3624304"));
        sample.add(record("1638895363175:11", 49L, 0, "rec-104-org", " benjamin", " carbone", "18", " wattle street", " arthella", " orange", "3550", " vic", "19050820", "3677127"));
        sample.add(record("1638895363175:15", 25L, 0, "rec-103-org", " briony", " koerbin", "146", " violet grover place", " wybelanah", " mill park", "2446", " nsw", "19210210", "3808808"));
        sample.add(record("1638895363175:15", 49L, 0, "rec-104-org", " benjamin", " carbone", "18", " wattle street", " arthella", " orange", "3550", " vic", "19050820", "3677127"));
        sample.add(record("1638895363175:19", 56L, 1, "rec-1042-dup-0", " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:19", 57L, 1, "rec-1042-dup-1", " kiandra", " cowle", "2", " gatliff place", " rustenubr g sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:2", 11L, 1, "rec-1026-dup-0", " xani", " green", " ", " phill ip avenue", " ", " armidale", "5108", " nsw", "19390410", "9201057"));
        sample.add(record("1638895363175:2", 12L, 1, "rec-1026-dup-1", " xani", " green", "2", " phillip avenue", " abbey green", " armidale", "5108", " nsw", "19390410", "9201857"));
        sample.add(record("1638895363175:23", 22L, 0, "rec-1029-dup-4", " kylee", " stephenson", "81", " cordoba manor", " rose scott circuit", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:23", 57L, 0, "rec-1042-dup-1", " kiandra", " cowle", "2", " gatliff place", " rustenubr g sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:27", 18L, 1, "rec-1029-dup-0", " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:27", 21L, 1, "rec-1029-dup-3", " kykee", " turale", "81", " rose scott circuit", " ", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:3", 51L, 1, "rec-1040-dup-1", " matilda", " mestrv", "5", " house circuit", " retirement village", " taringa", "3802", " qld", "19801119", "2563135"));
        sample.add(record("1638895363175:3", 53L, 1, "rec-1040-org", " matilda", " mestrov", "5", " house circuit", " retirement village", " taringa", "3820", " qld", "19801119", "2563135"));
        sample.add(record("1638895363175:31", 60L, 1, "rec-1044-dup-0", " nicole", " shadbolt", "46", " schlich s treet", " simpson army barracks", " toowoomba", "3000", " wa", "19030926", "8190756"));
        sample.add(record("1638895363175:31", 64L, 1, "rec-1044-org", " nicole", " carbone", "46", " schlich street", " simpson army barracks", " toowoomba", "3000", " wa", "19030926", "8190756"));
        sample.add(record("1638895363175:35", 25L, 0, "rec-103-org", " briony", " koerbin", "146", " violet grover place", " wybelanah", " mill park", "2446", " nsw", "19210210", "3808808"));
        sample.add(record("1638895363175:35", 29L, 0, "rec-1032-org", " brooklyn", " naar-cafentas", "210", " duffy street", " tourist park", " berwick", "2481", " nsw", "19840802", "3624304"));
        sample.add(record("1638895363175:39", 17L, 0, "rec-1028-org", " ", " eglinton", "24", " currie crescent", " woorinyan", " riverwood", "3749", " qld", "19180205", "9341716"));
        sample.add(record("1638895363175:39", 41L, 0, "rec-1036-dup-0", " ", " held", "24", " lampard circuit", " emerald garden", " golden bay", "2447", " vic", "19510806", "3710651"));
        sample.add(record("1638895363175:4", 9L, 0, "rec-1024-org", " takeisha", " freeborn", "6", " suttor street", " the groves street", " wentworth falls", "4615", " vic", "19620206", "8111362"));
        sample.add(record("1638895363175:4", 55L, 0, "rec-1041-org", " tyler", " froud", "8", " burramurra avenue", " kmart p plaza", " san remo", "3670", " sa", "19800916", "7812219"));
        sample.add(record("1638895363175:43", 56L, 1, "rec-1042-dup-0", " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:43", 58L, 1, "rec-1042-org", " kiandra", " cowle", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:47", 21L, 0, "rec-1029-dup-3", " kykee", " turale", "81", " rose scott circuit", " ", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:47", 56L, 0, "rec-1042-dup-0", " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:51", 18L, 0, "rec-1029-dup-0", " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:51", 56L, 0, "rec-1042-dup-0", " kiandra", " ", "2", " gatliff place", " rustenburg sth", " girgarre", "3995", " qld", "19801125", "3328205"));
        sample.add(record("1638895363175:6", 11L, 1, "rec-1026-dup-0", " xani", " green", " ", " phill ip avenue", " ", " armidale", "5108", " nsw", "19390410", "9201057"));
        sample.add(record("1638895363175:6", 13L, 1, "rec-1026-org", " xani", " green", "2", " phillip avenue", " abbey green", " armidale", "5108", " nsw", "19390410", "9201057"));
        sample.add(record("1638895363175:7", 18L, 1, "rec-1029-dup-0", " kylee", " stepehndon", "81", " rose scott circuit", " cordobak anor", " ashfield", "4226", " vic", "19461101", "4783085"));
        sample.add(record("1638895363175:7", 22L, 1, "rec-1029-dup-4", " kylee", " stephenson", "81", " cordoba manor", " rose scott circuit", " ashfield", "4226", " vic", "19461101", "4783085"));
        return sample;
    }

    /**
     * All 19 pairs with z_isMatch set to unknown, as in the unmarked parquet.
     * The left_anti join removes the 16 marked pairs; the last 3 pairs stay.
     */
    public static List<DocumenterPairRecord> getUnmarkedRecords() {
        List<DocumenterPairRecord> sample = new ArrayList<DocumenterPairRecord>();
        for (DocumenterPairRecord r : getAllPairs()) {
            sample.add(new DocumenterPairRecord(r.z_cluster, r.z_zid, r.z_prediction, r.z_score,
                    ColValues.MATCH_TYPE_UNKNOWN, r.z_zsource, r.recId, r.fname, r.lname, r.stNo,
                    r.add1, r.add2, r.city, r.areacode, r.state, r.dob, r.ssn));
        }
        return sample;
    }

    /** the field values are one row of documenter/test.csv, in the same column order */
    private static DocumenterPairRecord record(String cluster, Long zid, Integer isMatch,
            String recId, String fname, String lname, String stNo, String add1, String add2,
            String city, String areacode, String state, String dob, String ssn) {
        return new DocumenterPairRecord(cluster, zid, PREDICTION, SCORE, isMatch, SOURCE,
                recId, fname, lname, stNo, add1, add2, city, areacode, state, dob, ssn);
    }
}
